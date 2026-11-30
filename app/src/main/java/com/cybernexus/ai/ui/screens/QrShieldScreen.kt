package com.cybernexus.ai.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cybernexus.ai.domain.link.model.AiSupplementaryAssessment
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrFinding
import com.cybernexus.ai.domain.qr.model.QrFindingSeverity
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberCrystalGlassCard
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberSecondaryButton
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.theme.BaseVoid
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary
import com.cybernexus.ai.ui.viewmodel.QrInputMode
import com.cybernexus.ai.ui.viewmodel.QrShieldUiState
import com.cybernexus.ai.ui.viewmodel.QrShieldViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/**
 * Production UI for QR Shield.
 * Provides live CameraX scanning, gallery image import, and manual payload entry.
 * Displays multi-vector threat detection, recursive Link Intelligence, strictly-local privacy quarantine,
 * and zero auto-execution safe handling controls.
 */
@Composable
fun QrShieldScreen(
    navigator: NexusNavigator,
    viewModel: QrShieldViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val presetScrollState = rememberScrollState()

    val uiState = viewModel?.uiState ?: QrShieldUiState.Idle
    val rawInput = viewModel?.rawInput ?: ""
    val isAnalyzing = viewModel?.isAnalyzing ?: false
    val activeInputMode = viewModel?.activeInputMode ?: QrInputMode.MANUAL
    val isCameraActive = viewModel?.isCameraActive ?: false

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            viewModel?.setInputMode(QrInputMode.CAMERA)
        } else {
            Toast.makeText(context, "Camera permission is required for live QR scanning", Toast.LENGTH_SHORT).show()
            viewModel?.setInputMode(QrInputMode.MANUAL)
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel?.onGalleryImageSelected(context, uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = BaseVoid)
    ) {
        CyberTopBar(
            title = "QR Shield",
            subtitle = "Quishing & Embedded Payload Defense",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header card
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x227C3AED), CircleShape)
                            .border(1.dp, CyberViolet.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Visual Barcode Inspector",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Zero-execution defense against deceptive QR codes & malicious URIs",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 4 Core", color = CyberViolet)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input Mode Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeTabButton(
                    label = "Manual Input",
                    icon = "✏️",
                    isSelected = activeInputMode == QrInputMode.MANUAL,
                    onClick = { viewModel?.setInputMode(QrInputMode.MANUAL) },
                    modifier = Modifier.weight(1f)
                )

                ModeTabButton(
                    label = "Live Camera",
                    icon = "📷",
                    isSelected = activeInputMode == QrInputMode.CAMERA,
                    onClick = {
                        if (hasCameraPermission) {
                            viewModel?.setInputMode(QrInputMode.CAMERA)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                ModeTabButton(
                    label = "Gallery Import",
                    icon = "🖼️",
                    isSelected = activeInputMode == QrInputMode.GALLERY,
                    onClick = {
                        viewModel?.setInputMode(QrInputMode.GALLERY)
                        galleryPickerLauncher.launch("image/*")
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Camera Viewfinder (Visible when Camera Mode is Active)
            if (activeInputMode == QrInputMode.CAMERA) {
                if (hasCameraPermission) {
                    CameraScannerViewport(
                        isActive = isCameraActive,
                        onBarcodeDetected = { barcode ->
                            viewModel?.onBarcodeDetected(barcode)
                        },
                        onToggleActive = { active ->
                            viewModel?.toggleCamera(active)
                        }
                    )
                } else {
                    CameraPermissionDeniedCard(
                        onRequestPermission = {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Presets
            CyberCrystalGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Text(
                    text = "Defensive Attack Vectors & Samples",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(presetScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetChip(label = "🎣 Quishing URL") {
                        viewModel?.onInputChanged("https://bank-verify.sbi-alert.com/login?token=urgent")
                        viewModel?.analyzePayload("https://bank-verify.sbi-alert.com/login?token=urgent")
                    }
                    PresetChip(label = "💸 Fake UPI Refund") {
                        viewModel?.onInputChanged("upi://pay?pa=scammer@fakebank&pn=CashbackPortal&am=2000.00&tn=Claim%20Prize%20Reward")
                        viewModel?.analyzePayload("upi://pay?pa=scammer@fakebank&pn=CashbackPortal&am=2000.00&tn=Claim%20Prize%20Reward")
                    }
                    PresetChip(label = "📞 *21* Call Forward") {
                        viewModel?.onInputChanged("tel:*21*9876543210#")
                        viewModel?.analyzePayload("tel:*21*9876543210#")
                    }
                    PresetChip(label = "📶 Rogue Open Wi-Fi") {
                        viewModel?.onInputChanged("WIFI:S:Free_Airport_WiFi;T:nopass;;")
                        viewModel?.analyzePayload("WIFI:S:Free_Airport_WiFi;T:nopass;;")
                    }
                    PresetChip(label = "📦 Malicious Intent") {
                        viewModel?.onInputChanged("intent:#Intent;action=android.intent.action.INSTALL_PACKAGE;package=com.evil.malware;end")
                        viewModel?.analyzePayload("intent:#Intent;action=android.intent.action.INSTALL_PACKAGE;package=com.evil.malware;end")
                    }
                    PresetChip(label = "🔒 Base64 Obfuscated") {
                        viewModel?.onInputChanged("aHR0cHM6Ly9tYWx3YXJlLWRvd25sb2FkLmV2aWwvY21kLnNo")
                        viewModel?.analyzePayload("aHR0cHM6Ly9tYWx3YXJlLWRvd25sb2FkLmV2aWwvY21kLnNo")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Manual String Input Card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "QR Payload Content",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyberTextField(
                    value = rawInput,
                    onValueChange = { viewModel?.onInputChanged(it) },
                    label = "Decoded QR String or Intent URI",
                    placeholder = "WIFI:S:Net;T:WPA;P:pass;; or upi://pay?... or https://...",
                    singleLine = false,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    CyberPrimaryButton(
                        text = if (isAnalyzing) "Inspecting Vectors..." else "Inspect QR Payload",
                        onClick = { viewModel?.analyzePayload() },
                        enabled = rawInput.isNotBlank() && !isAnalyzing,
                        modifier = Modifier.weight(1f)
                    )

                    if (rawInput.isNotBlank()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        CyberSecondaryButton(
                            text = "Clear",
                            onClick = { viewModel?.clear() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // State-driven rendering
            when (uiState) {
                is QrShieldUiState.Idle -> {
                    QrInspectionCapabilitiesCard()
                }

                is QrShieldUiState.Analyzing -> {
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberNavyCard.copy(alpha = 0.85f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = CyberCyan,
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Inspecting QR Payload",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = uiState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                }

                is QrShieldUiState.Error -> {
                    CyberGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = CyberError.copy(alpha = 0.15f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚠️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Inspection Error",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberError
                                )
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                is QrShieldUiState.Success -> {
                    QrAnalysisResultSection(
                        result = uiState.result,
                        onCopyPayload = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("QR Payload", uiState.result.parsedPayload.rawPayload))
                            Toast.makeText(context, "Payload safely copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ModeTabButton(
    label: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) CyberElectricBlue.copy(alpha = 0.25f) else Color(0x11FFFFFF)
    val borderColor = if (isSelected) CyberCyan else GlassBorder

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) CyberCyan else TextSecondary
                )
            )
        }
    }
}

@Composable
private fun CameraScannerViewport(
    isActive: Boolean,
    onBarcodeDetected: (String) -> Unit,
    onToggleActive: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CyberNavyCard
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(if (isActive) CyberSuccess else CyberWarning, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isActive) "Live Camera Active" else "Scanner Paused",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }

                CyberSecondaryButton(
                    text = if (isActive) "Pause" else "Resume",
                    onClick = { onToggleActive(!isActive) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .border(1.5.dp, CyberCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isActive) {
                    DisposableEffect(lifecycleOwner, isActive) {
                        onDispose {
                            try {
                                val cameraProvider = ProcessCameraProvider.getInstance(context).get()
                                cameraProvider.unbindAll()
                            } catch (_: Exception) {}
                        }
                    }

                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            val cameraExecutor = Executors.newSingleThreadExecutor()

                            previewView.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
                                override fun onViewAttachedToWindow(v: android.view.View) {}
                                override fun onViewDetachedFromWindow(v: android.view.View) {
                                    cameraExecutor.shutdown()
                                }
                            })

                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    val imageAnalysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()

                                    val barcodeScanner = BarcodeScanning.getClient()
                                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )
                                            barcodeScanner.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    val rawValue = barcodes.firstOrNull()?.rawValue
                                                    if (!rawValue.isNullOrBlank()) {
                                                        onBarcodeDetected(rawValue)
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }

                                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        imageAnalysis
                                    )
                                } catch (_: Exception) {}
                            }, ContextCompat.getMainExecutor(ctx))

                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Camera scanner paused.\nClick Resume to restart scanning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Targeting Reticle Overlay
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .border(2.dp, CyberCyan, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Align QR Code",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberCyan.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionDeniedCard(
    onRequestPermission: () -> Unit
) {
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CyberWarning.copy(alpha = 0.15f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(text = "📷", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Camera Permission Required",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Grant camera access to enable real-time on-device QR scanning. No camera imagery is ever stored or transmitted.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            CyberPrimaryButton(
                text = "Grant Camera Permission",
                onClick = onRequestPermission
            )
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x223B82F6))
            .border(1.dp, CyberElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = CyberCyan
        )
    }
}

@Composable
private fun QrInspectionCapabilitiesCard() {
    val vectors = listOf(
        "Quishing & Homoglyphs" to "Detects deceptive login traps, IP hosts & punycode redirects",
        "Reverse UPI Payment Fraud" to "Blocks reverse scams promising refunds/lottery to debit funds",
        "Call Forwarding & USSD" to "Unmasks dangerous *21* / ##21# sequences that compromise 2FA lines",
        "Privileged Android Intents" to "Neutralizes system package manager exploits and settings hijacking",
        "Rogue Wi-Fi Configurations" to "Identifies open honeypot hotspots and broken WEP security",
        "Base64 & Script Concealment" to "De-obfuscates embedded payloads and multi-tier command injection",
        "Strict Privacy Quarantine" to "Air-gaps Wi-Fi credentials, private contacts & financial data locally"
    )

    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CyberMiniBadge(text = "12 Threat Categories", color = CyberViolet)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "QR Barcode Threat Protections",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        vectors.forEach { (title, desc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(text = "🛡️", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QrAnalysisResultSection(
    result: QrAnalysisResult,
    onCopyPayload: () -> Unit
) {
    val assessment = result.riskAssessment
    val tierColor = when (assessment.level) {
        QrRiskLevel.LOW -> CyberSuccess
        QrRiskLevel.GUARDED -> CyberCyan
        QrRiskLevel.MEDIUM -> CyberWarning
        QrRiskLevel.HIGH -> Color(0xFFF97316) // Orange
        QrRiskLevel.CRITICAL -> CyberError
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Zero Execution Warning Banner for High/Critical
        if (assessment.level == QrRiskLevel.CRITICAL || assessment.level == QrRiskLevel.HIGH) {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberError.copy(alpha = 0.2f),
                borderBrush = SolidColor(CyberError)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🛑", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "EXECUTION BLOCKED BY QR SHIELD",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberError
                        )
                        Text(
                            text = "Dangerous or deceptive payload detected. Blind dispatch to browser or dialer is prohibited.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Primary Score Card
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "RISK SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${assessment.score}",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 42.sp
                            ),
                            color = tierColor
                        )
                        Text(
                            text = " / 100",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    CyberMiniBadge(
                        text = assessment.level.displayName.uppercase(),
                        color = tierColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CyberMiniBadge(
                        text = result.parsedPayload.payloadType.displayName,
                        color = CyberElectricBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Score progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0x33FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(assessment.score / 100f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(tierColor)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = assessment.summary,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Recommendation: ${assessment.recommendedAction}",
                style = MaterialTheme.typography.bodySmall,
                color = tierColor
            )

            if (assessment.isIncomplete) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "⚠️ Incomplete Analysis: ${assessment.incompleteReason ?: "Unverified links present"}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberWarning
                )
            }
        }

        // Parsed Payload Details Card
        ParsedPayloadDetailsCard(parsed = result.parsedPayload)

        // Extracted URLs & Link Intelligence Results
        if (result.urlAnalyses.isNotEmpty()) {
            LinkIntelligenceResultsCard(urlAnalyses = result.urlAnalyses)
        }

        // Threat Findings Card
        if (assessment.findings.isNotEmpty()) {
            FindingsBreakdownCard(findings = assessment.findings)
        }

        // Positive Security Indicators
        if (assessment.positiveIndicators.isNotEmpty()) {
            PositiveIndicatorsCard(indicators = assessment.positiveIndicators)
        }

        // Supplementary AI Assessment Card
        result.aiAssessment?.let { ai ->
            AiSupplementaryCard(ai = ai)
        }

        // Safe User Actions Card (Zero auto-execution)
        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Safe Defensive Actions",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "To protect device integrity, payloads are never executed directly. You may copy the payload text for inspection.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            CyberSecondaryButton(
                text = "📋 Safe Copy Payload to Clipboard",
                onClick = onCopyPayload,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ParsedPayloadDetailsCard(parsed: ParsedQrPayload) {
    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Normalized Payload Data",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            CyberMiniBadge(
                text = parsed.payloadType.name,
                color = CyberCyan
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        when (parsed.payloadType) {
            QrPayloadType.WIFI -> {
                val wifi = parsed.wifiDetails
                DetailRow("SSID", wifi?.ssid ?: "N/A")
                DetailRow("Security Cipher", wifi?.encryptionType ?: "N/A")
                DetailRow("Hidden Network", if (wifi?.isHidden == true) "Yes" else "No")
                DetailRow("Password", if (wifi?.password.isNullOrBlank()) "None (Open Network)" else "•••••••• (Protected)")
            }
            QrPayloadType.UPI_PAYMENT -> {
                val upi = parsed.upiDetails
                DetailRow("Payee VPA", upi?.payeeVpa ?: "N/A")
                DetailRow("Payee Name", upi?.payeeName ?: "N/A")
                DetailRow("Amount", "${upi?.amount ?: 0.0} ${upi?.currency ?: "INR"}")
                DetailRow("Merchant Code", upi?.merchantCode ?: "N/A")
                DetailRow("Note / Lure", upi?.transactionNote ?: "N/A")
            }
            QrPayloadType.CRYPTO -> {
                val crypto = parsed.cryptoDetails
                DetailRow("Blockchain", crypto?.cryptocurrency ?: "N/A")
                DetailRow("Address", crypto?.address ?: "N/A")
                DetailRow("Amount", crypto?.amount ?: "Open Amount")
                DetailRow("Label", crypto?.label ?: "N/A")
            }
            QrPayloadType.CONTACT -> {
                val contact = parsed.contactDetails
                DetailRow("Name", contact?.name ?: "N/A")
                DetailRow("Organization", contact?.organization ?: "N/A")
                DetailRow("Phone", contact?.phoneNumber ?: "N/A")
                DetailRow("Email", contact?.email ?: "N/A")
                DetailRow("Embedded URLs", if (contact?.urls.isNullOrEmpty()) "None" else contact.urls.joinToString(", "))
            }
            QrPayloadType.TELEPHONY -> {
                val tel = parsed.telephonyDetails
                DetailRow("Dialer Target", tel?.phoneNumber ?: "N/A")
                DetailRow("USSD / DTMF Injection", if (tel?.isUssdOrDtmf == true) "YES (Dangerous)" else "No")
                DetailRow("Call Forwarding Exploit", if (tel?.isCallForwardingExploit == true) "YES (*21* Hijack)" else "No")
            }
            QrPayloadType.SMS -> {
                val sms = parsed.smsDetails
                DetailRow("Recipient", sms?.recipient ?: "N/A")
                DetailRow("Message Body", sms?.body ?: "N/A")
                DetailRow("Premium Shortcode", if (sms?.isPremiumShortcode == true) "YES" else "No")
            }
            QrPayloadType.ANDROID_INTENT -> {
                val intent = parsed.intentDetails
                DetailRow("Action", intent?.action ?: "N/A")
                DetailRow("Target Package", intent?.packageTarget ?: "N/A")
                DetailRow("Target Component", intent?.component ?: "N/A")
                DetailRow("Privileged Target", if (intent?.isPrivilegedTarget == true) "CRITICAL (System Target)" else "Standard")
            }
            QrPayloadType.BASE64_OBFUSCATED -> {
                val obf = parsed.obfuscatedDetails
                DetailRow("Encoding", obf?.encodingType ?: "Base64")
                DetailRow("Decoded Preview", obf?.decodedPreview ?: "N/A")
                DetailRow("Embedded Payload", if (obf?.containsEmbeddedPayload == true) "YES (Scripts/URLs)" else "None")
            }
            else -> {
                DetailRow("Content", parsed.normalizedContent)
            }
        }
    }
}

@Composable
private fun LinkIntelligenceResultsCard(urlAnalyses: List<LinkAnalysisResult>) {
    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CyberMiniBadge(text = "${urlAnalyses.size} URLs", color = CyberElectricBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Recursive Link Intelligence",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        urlAnalyses.forEach { link ->
            val linkScore = link.riskAssessment.score
            val linkTierColor = when {
                linkScore >= 80 -> CyberError
                linkScore >= 60 -> Color(0xFFF97316)
                linkScore >= 40 -> CyberWarning
                else -> CyberSuccess
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x15FFFFFF))
                    .border(1.dp, linkTierColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = link.targetUrl,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = CyberCyan,
                        maxLines = 1
                    )
                    Text(
                        text = "$linkScore/100",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = linkTierColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = link.riskAssessment.summary,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun FindingsBreakdownCard(findings: List<QrFinding>) {
    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CyberMiniBadge(text = "${findings.size} Signals", color = CyberWarning)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Identified Threat Vectors",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        findings.forEach { finding ->
            val sevColor = when (finding.severity) {
                QrFindingSeverity.CRITICAL -> CyberError
                QrFindingSeverity.HIGH -> Color(0xFFF97316)
                QrFindingSeverity.MEDIUM -> CyberWarning
                QrFindingSeverity.LOW -> CyberCyan
                QrFindingSeverity.INFO -> TextSecondary
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = finding.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    CyberMiniBadge(text = finding.severity.name, color = sevColor)
                }
                Text(
                    text = finding.explanation,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
                if (finding.evidence.isNotBlank()) {
                    Text(
                        text = "Evidence: ${finding.evidence}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = CyberCyan.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PositiveIndicatorsCard(indicators: List<String>) {
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CyberSuccess.copy(alpha = 0.1f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CyberMiniBadge(text = "Benign Markers", color = CyberSuccess)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Verified Positive Indicators",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        indicators.forEach { indicator ->
            Row(
                modifier = Modifier.padding(vertical = 2.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(text = "✓", color = CyberSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = indicator,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AiSupplementaryCard(ai: AiSupplementaryAssessment) {
    CyberGlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = CyberViolet.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(CyberViolet, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Supplementary AI Synthesis",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            CyberMiniBadge(text = ai.provider, color = CyberViolet)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ai.content ?: "Supplementary synthesis generated by ${ai.provider}.",
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Status: ${ai.status}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )
            val confidenceDisplay = ai.confidenceScore?.let { (it * 100).toInt() } ?: 0
            Text(
                text = "Latency: ${ai.latencyMs}ms | Conf: $confidenceDisplay%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = TextPrimary,
            maxLines = 2
        )
    }
}
