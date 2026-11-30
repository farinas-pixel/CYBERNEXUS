package com.cybernexus.ai.data.assistant.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Platform abstraction decoupling Android SpeechRecognizer IPC from business logic.
 */
interface SpeechClient {
    val isReady: Boolean
    fun listen(
        locale: Locale,
        onRms: (Float) -> Unit,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit
    )
    fun stop()
    fun cancel()
    fun cleanup()
}

/**
 * Concrete implementation wrapping the Android framework SpeechRecognizer.
 */
class SystemSpeechClient(private val context: Context) : SpeechClient {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    override val isReady: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    override fun listen(
        locale: Locale,
        onRms: (Float) -> Unit,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit
    ) {
        mainHandler.post {
            try {
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {}
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) { onRms(rmsdB) }
                        override fun onBufferReceived(buffer: ByteArray?) {} // Raw audio never stored
                        override fun onEndOfSpeech() {}
                        override fun onError(error: Int) {
                            onError(mapRecognitionErrorCode(error))
                        }
                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            onFinal(matches?.firstOrNull().orEmpty())
                        }
                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            onPartial(matches?.firstOrNull().orEmpty())
                        }
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                recognizer?.startListening(intent)
            } catch (e: Exception) {
                onError(AssistantSpeechError.ClientError)
            }
        }
    }

    override fun stop() {
        mainHandler.post {
            try { recognizer?.stopListening() } catch (_: Exception) {}
        }
    }

    override fun cancel() {
        mainHandler.post {
            try { recognizer?.cancel() } catch (_: Exception) {}
        }
    }

    override fun cleanup() {
        mainHandler.post {
            try {
                recognizer?.destroy()
                recognizer = null
            } catch (_: Exception) {}
        }
    }

    private fun mapRecognitionErrorCode(error: Int): AssistantSpeechError {
        return when (error) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> AssistantSpeechError.MicrophonePermissionDenied
            SpeechRecognizer.ERROR_AUDIO, SpeechRecognizer.ERROR_CLIENT -> AssistantSpeechError.ClientError
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_SERVER -> AssistantSpeechError.NetworkError
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> AssistantSpeechError.Timeout
            SpeechRecognizer.ERROR_NO_MATCH -> AssistantSpeechError.NoSpeechDetected
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> AssistantSpeechError.Busy
            else -> AssistantSpeechError.Other("Speech error code: $error", error)
        }
    }
}

/**
 * CYBERNEXUS speech recognition service coordinating state, decibel levels, and safe lifecycle.
 */
class AndroidSpeechRecognizerService(
    private val client: SpeechClient
) : SpeechRecognitionService {

    companion object {
        private const val TAG = "SpeechService"
    }

    private val _isListening = MutableStateFlow(false)
    override val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    override val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _finalTranscript = MutableStateFlow<String?>(null)
    override val finalTranscript: StateFlow<String?> = _finalTranscript.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    override val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _lastError = MutableStateFlow<AssistantSpeechError?>(null)
    override val lastError: StateFlow<AssistantSpeechError?> = _lastError.asStateFlow()

    override val isAvailable: Boolean
        get() = client.isReady

    override suspend fun startListening(
        onResult: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit
    ): AssistantResult<Unit> {
        if (!isAvailable) {
            val err = AssistantSpeechError.SpeechServiceUnavailable
            _lastError.value = err
            onError(err)
            return AssistantResult.Failure("Speech service unavailable on device", speechError = err)
        }

        if (_isListening.value) {
            NexusLogger.w(TAG, "Duplicate startListening ignored: already capturing speech.")
            return AssistantResult.Failure("Speech recognition session already active", speechError = AssistantSpeechError.Busy)
        }

        _isListening.value = true
        _partialTranscript.value = ""
        _finalTranscript.value = null
        _rmsLevel.value = 0f
        _lastError.value = null

        client.listen(
            locale = Locale.getDefault(),
            onRms = { _rmsLevel.value = it },
            onPartial = { _partialTranscript.value = it },
            onFinal = { text ->
                _isListening.value = false
                _finalTranscript.value = text
                _rmsLevel.value = 0f
                onResult(text)
            },
            onError = { err ->
                _isListening.value = false
                _rmsLevel.value = 0f
                _lastError.value = err
                onError(err)
            }
        )

        return AssistantResult.Success(Unit)
    }

    override fun stopListening() {
        if (_isListening.value) {
            client.stop()
            _isListening.value = false
            _rmsLevel.value = 0f
        }
    }

    override fun cancel() {
        client.cancel()
        _isListening.value = false
        _rmsLevel.value = 0f
        _partialTranscript.value = ""
    }

    override fun destroy() {
        cancel()
        client.cleanup()
    }
}
