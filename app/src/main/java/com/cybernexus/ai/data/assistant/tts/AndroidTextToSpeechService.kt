package com.cybernexus.ai.data.assistant.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Platform abstraction decoupling Android TextToSpeech engine and AudioManager.
 */
interface TtsClient {
    fun init(onReady: () -> Unit, onError: (AssistantTtsError) -> Unit)
    fun speak(
        text: String,
        utteranceId: String,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (AssistantTtsError) -> Unit
    )
    fun stop()
    fun release()
    fun setOnAudioFocusLossListener(listener: (focusChange: Int) -> Unit) {}
}

/**
 * System implementation utilizing Android TextToSpeech framework and transient audio focus.
 */
class SystemTtsClient(private val context: Context) : TtsClient {
    companion object {
        private const val TAG = "SystemTtsClient"
    }

    private var tts: TextToSpeech? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var onAudioFocusLossListener: ((Int) -> Unit)? = null

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                NexusLogger.w(TAG, "Audio focus lost (focusChange: $focusChange). Halting speech output immediately.")
                stop()
                onAudioFocusLossListener?.invoke(focusChange)
            }
        }
    }

    override fun setOnAudioFocusLossListener(listener: (focusChange: Int) -> Unit) {
        this.onAudioFocusLossListener = listener
    }

    override fun init(onReady: () -> Unit, onError: (AssistantTtsError) -> Unit) {
        audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = Locale.getDefault()
                val langResult = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (langResult == TextToSpeech.LANG_MISSING_DATA) {
                    onError(AssistantTtsError.LanguageMissingData)
                } else if (langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Fallback to English US if default locale voice is absent
                    val fallbackResult = tts?.setLanguage(Locale.US)
                    if (fallbackResult == TextToSpeech.LANG_MISSING_DATA || fallbackResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        onError(AssistantTtsError.LanguageNotSupported)
                    } else {
                        onReady()
                    }
                } else {
                    onReady()
                }
            } else {
                onError(AssistantTtsError.InitializationFailed)
            }
        }
    }

    override fun speak(
        text: String,
        utteranceId: String,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (AssistantTtsError) -> Unit
    ) {
        acquireAudioFocus()

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                onStart()
            }

            override fun onDone(id: String?) {
                abandonAudioFocus()
                onDone()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                abandonAudioFocus()
                onError(AssistantTtsError.SynthesisError("TTS utterance synthesis error", -1))
            }

            override fun onError(id: String?, errorCode: Int) {
                abandonAudioFocus()
                onError(AssistantTtsError.SynthesisError("TTS utterance error code: $errorCode", errorCode))
            }
        })

        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            abandonAudioFocus()
            onError(AssistantTtsError.SynthesisError("Speech dispatch failure", result))
        }
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        abandonAudioFocus()
    }

    override fun release() {
        stop()
        try {
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {}
        onAudioFocusLossListener = null
    }

    private fun acquireAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener(audioFocusChangeListener)
                .build()
            focusRequest = request
            audioManager?.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            audioManager?.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager?.abandonAudioFocus(audioFocusChangeListener)
        }
    }
}

/**
 * CYBERNEXUS Text-to-Speech service managing synthesis state, interruption, and resources.
 */
class AndroidTextToSpeechService(
    private val client: TtsClient
) : TextToSpeechService {

    companion object {
        private const val TAG = "TtsService"
    }

    private val _isReady = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    override val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _lastError = MutableStateFlow<AssistantTtsError?>(null)
    override val lastError: StateFlow<AssistantTtsError?> = _lastError.asStateFlow()

    @Volatile
    private var activeUtteranceSessionId: Long = 0L

    init {
        client.setOnAudioFocusLossListener { focusChange ->
            handleAudioFocusLoss(focusChange)
        }

        client.init(
            onReady = {
                _isReady.value = true
                _lastError.value = null
                NexusLogger.i(TAG, "On-device Text-to-Speech engine initialized and ready.")
            },
            onError = { error ->
                _isReady.value = false
                _lastError.value = error
                NexusLogger.w(TAG, "Text-to-Speech engine init error: $error")
            }
        )
    }

    /**
     * Handles audio focus loss events (permanent, transient, or duck).
     * Stops active speech immediately, invalidates the active utterance session,
     * and resets the speaking state. Idempotent across multiple invocations.
     */
    fun handleAudioFocusLoss(focusChange: Int = AudioManager.AUDIOFOCUS_LOSS) {
        NexusLogger.w(TAG, "Audio focus loss triggered (code: $focusChange). Halting speech output.")
        activeUtteranceSessionId++
        if (_isSpeaking.value) {
            client.stop()
            _isSpeaking.value = false
        } else {
            client.stop()
        }
    }

    override suspend fun speak(
        text: String,
        utteranceId: String,
        onDone: () -> Unit
    ): AssistantResult<Unit> = speak(text, utteranceId, onDone, null)

    override suspend fun speak(
        text: String,
        utteranceId: String,
        onDone: () -> Unit,
        onError: ((AssistantTtsError) -> Unit)?
    ): AssistantResult<Unit> {
        if (!_isReady.value) {
            val err = AssistantTtsError.InitializationFailed
            _lastError.value = err
            return AssistantResult.Failure("TTS engine not ready", ttsError = err)
        }

        if (text.isBlank()) {
            onDone()
            return AssistantResult.Success(Unit)
        }

        val sessionId = ++activeUtteranceSessionId
        _isSpeaking.value = true
        _lastError.value = null

        client.speak(
            text = text,
            utteranceId = utteranceId,
            onStart = {
                if (activeUtteranceSessionId == sessionId) {
                    _isSpeaking.value = true
                } else {
                    NexusLogger.d(TAG, "Discarded stale onStart for superseded utterance session $sessionId")
                }
            },
            onDone = {
                if (activeUtteranceSessionId == sessionId) {
                    _isSpeaking.value = false
                    onDone()
                } else {
                    NexusLogger.d(TAG, "Discarded stale onDone for superseded utterance session $sessionId")
                }
            },
            onError = { err ->
                if (activeUtteranceSessionId == sessionId) {
                    _isSpeaking.value = false
                    _lastError.value = err
                    onError?.invoke(err)
                } else {
                    NexusLogger.d(TAG, "Discarded stale onError for superseded utterance session $sessionId")
                }
            }
        )

        return AssistantResult.Success(Unit)
    }

    override fun stop() {
        activeUtteranceSessionId++
        if (_isSpeaking.value) {
            client.stop()
            _isSpeaking.value = false
        }
    }

    override fun shutdown() {
        activeUtteranceSessionId++
        stop()
        client.release()
        _isReady.value = false
        _isSpeaking.value = false
    }
}
