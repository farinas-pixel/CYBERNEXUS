package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberTextButton
import com.cybernexus.ai.ui.components.GlassButton
import com.cybernexus.ai.ui.components.GlassButtonVariant
import com.cybernexus.ai.ui.components.GlassCard
import com.cybernexus.ai.ui.components.GlassChip
import com.cybernexus.ai.ui.components.GlassElevation
import com.cybernexus.ai.ui.components.GlassErrorState
import com.cybernexus.ai.ui.components.GlassInputField
import com.cybernexus.ai.ui.components.GlassLoadingState
import com.cybernexus.ai.ui.components.GlassPanel
import com.cybernexus.ai.ui.components.GlassPanelStyle
import com.cybernexus.ai.ui.components.GlassTopBar
import com.cybernexus.ai.ui.components.cyberMicroGrid
import com.cybernexus.ai.ui.components.cyberSpecularHighlight
import com.cybernexus.ai.ui.components.glassAmbientShadow
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusLarge
import com.cybernexus.ai.ui.theme.CornerRadiusMedium
import com.cybernexus.ai.ui.theme.CrystalGlassBorderBrush
import com.cybernexus.ai.ui.theme.CyberGlass
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.CyberWarning
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ScreenPaddingHorizontal
import com.cybernexus.ai.ui.theme.SectionSpacing
import com.cybernexus.ai.ui.theme.Spacing10
import com.cybernexus.ai.ui.theme.Spacing12
import com.cybernexus.ai.ui.theme.Spacing16
import com.cybernexus.ai.ui.theme.SpacingHero
import com.cybernexus.ai.ui.theme.SpacingMd
import com.cybernexus.ai.ui.theme.SpacingSm
import com.cybernexus.ai.ui.theme.SpacingXl
import com.cybernexus.ai.ui.theme.SpacingXs
import com.cybernexus.ai.ui.viewmodel.AuthUiState
import com.cybernexus.ai.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    navigator: NexusNavigator,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    var operatorHandle by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var masterPasskey by remember { mutableStateOf("") }
    var confirmPasskey by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf("Personal Shield") }

    val scrollState = rememberScrollState()
    val registerState = authViewModel.registerState
    val glass = CyberGlass

    val tiers = listOf(
        "Personal Shield" to "Comprehensive mobile defenses & privacy audit",
        "Opportunity X-Ray" to "Adds investment and job offer scam detection",
        "Enterprise Nexus" to "Fleet telemetry and advanced threat graphs"
    )

    val isPasskeyTooShort = masterPasskey.isNotEmpty() && masterPasskey.trim().length < 6
    val isPasskeyMismatch = confirmPasskey.isNotEmpty() && confirmPasskey.trim() != masterPasskey.trim()

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = glass.canvasBackdrop)
    ) {
        GlassTopBar(
            title = "Initialize Shield Account",
            subtitle = "New Operator Provisioning",
            onBackClick = { navigator.popBackStack() },
            statusBadge = {
                GlassChip(
                    label = "ZERO-TRUST",
                    selected = true,
                    leadingDot = true,
                    accentColor = glass.cyanAccent
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = ScreenPaddingHorizontal, vertical = SectionSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(SpacingSm))

            // 3D Glass Medallion Emblem
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .glassAmbientShadow(
                        elevation = GlassElevation.Elevated,
                        cornerRadius = 36.dp,
                        glowColor = glass.cyanAccent
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                glass.cyanAccent.copy(alpha = 0.24f),
                                glass.violetAccent.copy(alpha = 0.14f),
                                glass.subsurfaceWell
                            )
                        )
                    )
                    .border(1.25.dp, DualLayerBorderBrush, CircleShape)
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight,
                        cornerRadius = 36.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🛡️", fontSize = 30.sp)
            }

            Spacer(modifier = Modifier.height(SpacingMd))

            Text(
                text = "Create Security Profile",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = glass.textPrimary
            )

            Text(
                text = "Deploy your personalized cyber-defense intelligence shield",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
                modifier = Modifier.padding(top = SpacingXs)
            )

            Spacer(modifier = Modifier.height(Spacing16))

            // Optional Guest Demo Restriction Notice (Submit stays enabled so AuthViewModel enforces Guest block)
            if (authViewModel.isGuestMode) {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    style = GlassPanelStyle.Recessed,
                    cornerRadius = CornerRadiusMedium,
                    accentColor = CyberWarning
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassChip(
                            label = "DEMO MODE",
                            selected = true,
                            leadingDot = true,
                            accentColor = CyberWarning
                        )
                        Spacer(modifier = Modifier.width(SpacingSm))
                        Text(
                            text = "Exit Guest Demo to provision a live account",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Spacing16))
            }

            // Error Banner
            if (registerState is AuthUiState.Error) {
                GlassErrorState(
                    title = "Provisioning Failed",
                    message = registerState.message,
                    onDismiss = { authViewModel.clearRegisterError() }
                )
                Spacer(modifier = Modifier.height(Spacing16))
            }

            // 3D Glassmorphic Registration Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = CornerRadiusLarge,
                hasMicroBrackets = true
            ) {
                GlassInputField(
                    value = operatorHandle,
                    onValueChange = {
                        operatorHandle = it
                        authViewModel.clearRegisterError()
                    },
                    label = "Operator Handle",
                    placeholder = "e.g. CyberSentinel01",
                    showClearButton = true,
                    onClear = {
                        operatorHandle = ""
                        authViewModel.clearRegisterError()
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(SpacingMd))

                GlassInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        authViewModel.clearRegisterError()
                    },
                    label = "Security Alert Email",
                    placeholder = "alerts@cybernexus.ai",
                    showClearButton = true,
                    onClear = {
                        email = ""
                        authViewModel.clearRegisterError()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(SpacingMd))

                GlassInputField(
                    value = masterPasskey,
                    onValueChange = {
                        masterPasskey = it
                        authViewModel.clearRegisterError()
                    },
                    label = "Master Security Passkey (Min. 6 chars)",
                    placeholder = "••••••••••••",
                    isPassword = true,
                    isError = isPasskeyTooShort,
                    errorText = if (isPasskeyTooShort) "Minimum 6 characters required" else null,
                    supportingText = "Encrypted via Firebase Auth",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(SpacingMd))

                GlassInputField(
                    value = confirmPasskey,
                    onValueChange = {
                        confirmPasskey = it
                        authViewModel.clearRegisterError()
                    },
                    label = "Confirm Passkey",
                    placeholder = "••••••••••••",
                    isPassword = true,
                    isError = isPasskeyMismatch,
                    errorText = if (isPasskeyMismatch) "Passkeys do not match" else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            authViewModel.register(email, masterPasskey, confirmPasskey, operatorHandle) {
                                navigator.navigateAndClear(NavDestination.Dashboard)
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.height(SectionSpacing))

                Text(
                    text = "Select Defensive Profile",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary
                )

                Spacer(modifier = Modifier.height(SpacingSm))

                Column(verticalArrangement = Arrangement.spacedBy(SpacingSm)) {
                    tiers.forEach { (tierName, tierDesc) ->
                        val isSelected = selectedTier == tierName

                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = if (isSelected) GlassElevation.Elevated else GlassElevation.Subtle,
                            cornerRadius = CornerRadiusMedium,
                            borderBrush = if (isSelected) DualLayerBorderBrush else CrystalGlassBorderBrush,
                            containerColor = if (isSelected) glass.surfaceElevatedColor else glass.surfaceRecessedColor,
                            contentPadding = PaddingValues(horizontal = Spacing12, vertical = Spacing10),
                            hasMicroBrackets = isSelected,
                            bracketColor = glass.cyanAccent,
                            onClick = { selectedTier = tierName }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) glass.cyanAccent else Color.Transparent)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) glass.cyanAccent else glass.textMuted,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(Spacing10))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tierName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isSelected) glass.cyanAccent else glass.textPrimary
                                    )
                                    Text(
                                        text = tierDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.textMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(SpacingSm))
                                GlassChip(
                                    label = if (isSelected) "ACTIVE" else "TIER",
                                    selected = isSelected,
                                    leadingDot = isSelected,
                                    accentColor = glass.cyanAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingHero))

                if (registerState is AuthUiState.Loading) {
                    GlassLoadingState(
                        message = "Generating Security Shield...",
                        subtitle = "Provisioning Firebase & Firestore Profile",
                        modifier = Modifier.fillMaxWidth(),
                        indicatorSize = 36.dp
                    )
                } else {
                    GlassButton(
                        text = "Generate Security Shield",
                        onClick = {
                            authViewModel.register(email, masterPasskey, confirmPasskey, operatorHandle) {
                                navigator.navigateAndClear(NavDestination.Dashboard)
                            }
                        },
                        variant = GlassButtonVariant.Primary,
                        showLaserSweep = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing16))

            // Firestore User Profile Integration Notice
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = CornerRadiusMedium,
                accentColor = CyberSuccess
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassChip(
                        label = "Firestore Vault Connected",
                        selected = true,
                        leadingDot = true,
                        accentColor = CyberSuccess
                    )
                    Spacer(modifier = Modifier.width(SpacingSm))
                    Text(
                        text = "Zero-Knowledge Profile",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(SpacingSm))
                Text(
                    text = "Upon creation, user documents are indexed under users/{uid} with server timestamps. Passkeys are handled exclusively through cryptographic hashes; zero plaintext secrets are stored in Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textMuted
                )
            }

            Spacer(modifier = Modifier.height(SpacingHero))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already an operator?",
                    color = glass.textMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                CyberTextButton(
                    text = "Sign In",
                    onClick = {
                        authViewModel.clearRegisterError()
                        navigator.navigate(NavDestination.Login)
                    },
                    color = glass.cyanAccent
                )
            }

            Spacer(modifier = Modifier.height(SpacingXl))
        }
    }
}
