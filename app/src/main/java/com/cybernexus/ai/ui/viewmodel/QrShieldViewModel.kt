package com.cybernexus.ai.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * UI State representation for the QR Shield Screen.
 */
sealed interface QrShieldUiState {
    data object Idle : QrShieldUiState
    data class Analyzing(val statusMessage: String) : QrShieldUiState
    data class Success(val result: QrAnalysisResult) : QrShieldUiState
    data class Error(val message: String) : QrShieldUiState
}

/**
 * Available input modes on the QR Shield Screen.
 */
enum class QrInputMode(val label: String) {
    MANUAL("Manual Input"),
    CAMERA("Live Camera"),
    GALLERY("Import Image")
}

/**
 * ViewModel governing QR Shield interactions, camera and gallery barcode decoding,
 * duplicate scan debounce, zero-execution security guards, and execution telemetry.
 */
class QrShieldViewModel(
    private val analyzeQrPayloadUseCase: AnalyzeQrPayloadUseCase,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    var rawInput by mutableStateOf("")
        private set

    var activeInputMode by mutableStateOf(QrInputMode.MANUAL)
        private set

    var uiState: QrShieldUiState by mutableStateOf(QrShieldUiState.Idle)
        private set

    var lastScannedPayload by mutableStateOf<String?>(null)
        private set

    var isCameraActive by mutableStateOf(false)
        private set

    val isAnalyzing: Boolean
        get() = uiState is QrShieldUiState.Analyzing

    fun onInputChanged(newInput: String) {
        rawInput = newInput
        if (uiState is QrShieldUiState.Error) {
            uiState = QrShieldUiState.Idle
        }
    }

    fun setInputMode(mode: QrInputMode) {
        activeInputMode = mode
        if (mode == QrInputMode.CAMERA) {
            isCameraActive = true
        } else {
            isCameraActive = false
        }
    }

    fun toggleCamera(active: Boolean) {
        isCameraActive = active
    }

    fun clear() {
        rawInput = ""
        lastScannedPayload = null
        uiState = QrShieldUiState.Idle
    }

    /**
     * Executes end-to-end QR payload inspection with zero execution.
     */
    fun analyzePayload(targetPayload: String = rawInput) {
        val target = targetPayload.trim()
        if (target.isBlank() || isAnalyzing) {
            return
        }

        rawInput = target
        uiState = QrShieldUiState.Analyzing("Parsing payload structure & scheme...")

        scope.launch {
            try {
                uiState = QrShieldUiState.Analyzing("Inspecting embedded URLs, intent targets & threat vectors...")
                val result = analyzeQrPayloadUseCase(
                    payload = target,
                    processingPreference = ProcessingPreference.HYBRID_AUTO
                )
                lastScannedPayload = target
                uiState = QrShieldUiState.Success(result)
            } catch (e: IllegalArgumentException) {
                uiState = QrShieldUiState.Error(e.message ?: "Invalid QR payload.")
            } catch (e: Exception) {
                uiState = QrShieldUiState.Error("Inspection failed: ${e.message ?: "Unknown error"}")
            }
        }
    }

    /**
     * Handles real-time barcode detection from CameraX feed.
     * Enforces debouncing to avoid re-triggering analysis on identical payloads in successive frames.
     */
    fun onBarcodeDetected(detectedString: String) {
        val trimmed = detectedString.trim()
        if (trimmed.isBlank() || trimmed == lastScannedPayload) {
            return
        }
        lastScannedPayload = trimmed
        rawInput = trimmed
        isCameraActive = false
        analyzePayload(trimmed)
    }

    /**
     * Imports an image from the gallery and decodes QR barcodes on-device.
     * Uses ML Kit with ZXing fallback. Never uploads images to cloud AI.
     * Safely applies inSampleSize downsampling to prevent OutOfMemoryError on high-res camera captures.
     */
    fun onGalleryImageSelected(context: Context, imageUri: Uri) {
        uiState = QrShieldUiState.Analyzing("Decoding QR barcode from image...")

        scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    // Pre-compute image bounds to prevent OOM
                    val boundsOptions = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    context.contentResolver.openInputStream(imageUri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOptions)
                    }

                    val maxDimension = 2048
                    var sampleSize = 1
                    val w = boundsOptions.outWidth
                    val h = boundsOptions.outHeight
                    if (w > maxDimension || h > maxDimension) {
                        val halfW = w / 2
                        val halfH = h / 2
                        while ((halfW / sampleSize) >= maxDimension && (halfH / sampleSize) >= maxDimension) {
                            sampleSize *= 2
                        }
                    }

                    val decodeOptions = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }

                    context.contentResolver.openInputStream(imageUri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOptions)
                    }
                } catch (_: Throwable) {
                    null
                }
            }

            if (bitmap == null) {
                uiState = QrShieldUiState.Error("Unable to load selected image. Please try a standard image file.")
                return@launch
            }

            decodeQrFromBitmap(bitmap)
        }
    }

    private fun decodeQrFromBitmap(bitmap: Bitmap) {
        try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val scanner = BarcodeScanning.getClient()

            scanner.process(inputImage)
                .addOnSuccessListener { barcodes ->
                    val detectedPayload = barcodes.firstOrNull()?.rawValue
                    if (!detectedPayload.isNullOrBlank()) {
                        rawInput = detectedPayload
                        analyzePayload(detectedPayload)
                    } else {
                        // Fallback to offline ZXing decoder
                        val zxingPayload = decodeWithZxing(bitmap)
                        if (!zxingPayload.isNullOrBlank()) {
                            rawInput = zxingPayload
                            analyzePayload(zxingPayload)
                        } else {
                            uiState = QrShieldUiState.Error("No QR code detected in the selected image. Please try another image.")
                        }
                    }
                }
                .addOnFailureListener {
                    // Fallback to ZXing on ML Kit failure
                    val zxingPayload = decodeWithZxing(bitmap)
                    if (!zxingPayload.isNullOrBlank()) {
                        rawInput = zxingPayload
                        analyzePayload(zxingPayload)
                    } else {
                        uiState = QrShieldUiState.Error("Failed to decode QR code from image: ${it.message ?: "Unrecognized format"}")
                    }
                }
        } catch (_: Throwable) {
            val zxingPayload = decodeWithZxing(bitmap)
            if (!zxingPayload.isNullOrBlank()) {
                rawInput = zxingPayload
                analyzePayload(zxingPayload)
            } else {
                uiState = QrShieldUiState.Error("Image decoding error. Payload could not be extracted.")
            }
        }
    }

    private fun decodeWithZxing(bitmap: Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val reader = MultiFormatReader()
            val result = reader.decode(binaryBitmap)
            result.text
        } catch (_: Throwable) {
            null
        }
    }
}
