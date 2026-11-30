package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.cybernexus.ai.ui.components.GlassDialog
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
import com.cybernexus.ai.ui.theme.CyberGlass
import com.cybernexus.ai.ui.theme.CyberInfo
import com.cybernexus.ai.ui.theme.CyberSuccess
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ScreenPaddingHorizontal
import com.cybernexus.ai.ui.theme.SectionSpacing
import com.cybernexus.ai.ui.theme.Spacing12
import com.cybernexus.ai.ui.theme.Spacing16
import com.cybernexus.ai.ui.theme.SpacingHero
import com.cybernexus.ai.ui.theme.SpacingSm
import com.cybernexus.ai.ui.theme.SpacingXl
import com.cybernexus.ai.ui.theme.SpacingXs
import com.cybernexus.ai.ui.viewmodel.AuthUiState
import com.cybernexus.ai.ui.viewmodel.AuthViewModel
import com.cybernexus.ai.ui.viewmodel.PasswordResetUiState

@Composable
fun LoginScreen(
    navigator: NexusNavigator,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var passkey by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmailInput by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val loginState = authViewModel.loginState
    val resetState = authViewModel.resetState
    val glass = CyberGlass

    Column(
        modifier = modifier
            .fillMaxSize()
            .cyberMicroGrid(gridSize = 16.dp, backgroundColor = glass.canvasBackdrop)
    ) {
        GlassTopBar(
            title = "Security Sign In",
            subtitle = "Shield Authentication Portal",
            onBackClick = { navigator.popBackStack() },
            statusBadge = {
                GlassChip(
                    label = "APP CHECK",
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
                    .size(76.dp)
                    .glassAmbientShadow(
                        elevation = GlassElevation.Elevated,
                        cornerRadius = 38.dp,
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
                        cornerRadius = 38.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🔐", fontSize = 32.sp)
            }

            Spacer(modifier = Modifier.height(Spacing16))

            Text(
                text = "Authenticate Operator",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = glass.textPrimary
            )

            Text(
                text = "Sign in to access your Nexus Command Centre",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
                modifier = Modifier.padding(top = SpacingXs)
            )

            Spacer(modifier = Modifier.height(SectionSpacing))

            // Error Banner
            if (loginState is AuthUiState.Error) {
                GlassErrorState(
                    title = "Authentication Failed",
                    message = loginState.message,
                    onDismiss = { authViewModel.clearLoginError() }
                )
                Spacer(modifier = Modifier.height(Spacing16))
            }

            // 3D Glassmorphic Input Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = GlassElevation.Elevated,
                cornerRadius = CornerRadiusLarge,
                hasMicroBrackets = true
            ) {
                GlassInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        authViewModel.clearLoginError()
                    },
                    label = "Operator Email",
                    placeholder = "operator@cybernexus.ai",
                    isError = loginState is AuthUiState.Error,
                    showClearButton = true,
                    onClear = {
                        email = ""
                        authViewModel.clearLoginError()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(Spacing16))

                GlassInputField(
                    value = passkey,
                    onValueChange = {
                        passkey = it
                        authViewModel.clearLoginError()
                    },
                    label = "Security Passkey",
                    placeholder = "••••••••••••",
                    isPassword = true,
                    isError = loginState is AuthUiState.Error,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            authViewModel.login(email, passkey) {
                                navigator.navigateAndClear(NavDestination.Dashboard)
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.height(Spacing16))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassChip(
                        label = "Firebase Session Active",
                        selected = true,
                        leadingDot = true,
                        accentColor = glass.cyanAccent
                    )

                    CyberTextButton(
                        text = "Reset Passkey",
                        onClick = {
                            resetEmailInput = email
                            authViewModel.clearResetState()
                            showResetDialog = true
                        },
                        color = CyberInfo
                    )
                }

                Spacer(modifier = Modifier.height(SpacingHero))

                if (loginState is AuthUiState.Loading) {
                    GlassLoadingState(
                        message = "Verifying Operator Credentials...",
                        subtitle = "Firebase Auth + Play Integrity",
                        modifier = Modifier.fillMaxWidth(),
                        indicatorSize = 36.dp
                    )
                } else {
                    GlassButton(
                        text = "Authorize & Access",
                        onClick = {
                            authViewModel.login(email, passkey) {
                                navigator.navigateAndClear(NavDestination.Dashboard)
                            }
                        },
                        variant = GlassButtonVariant.Primary,
                        showLaserSweep = true
                    )

                    Spacer(modifier = Modifier.height(Spacing12))

                    // Guest Demo Mode Entry (In-Memory Exploration, No Cloud Credentials)
                    GlassButton(
                        text = "EXPLORE NEXUS DEMO",
                        onClick = {
                            authViewModel.enterGuestMode {
                                navigator.navigateAndClear(NavDestination.Dashboard)
                            }
                        },
                        variant = GlassButtonVariant.Secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing16))

            // Firebase Live Auth Status Notice
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                style = GlassPanelStyle.Recessed,
                cornerRadius = CornerRadiusMedium,
                accentColor = CyberSuccess
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassChip(
                        label = "Firebase Auth Active",
                        selected = true,
                        leadingDot = true,
                        accentColor = CyberSuccess
                    )
                    Spacer(modifier = Modifier.width(SpacingSm))
                    Text(
                        text = "Encrypted Verification",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(SpacingSm))
                Text(
                    text = "Sign in queries Firebase Authentication directly using App Check Play Integrity attestation. Zero plaintext passwords are kept on device.",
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
                    text = "New operator?",
                    color = glass.textMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                CyberTextButton(
                    text = "Initialize Shield Account",
                    onClick = {
                        authViewModel.clearLoginError()
                        navigator.navigate(NavDestination.Register)
                    },
                    color = glass.cyanAccent
                )
            }

            Spacer(modifier = Modifier.height(SpacingXl))
        }
    }

    // Modal Password Reset GlassDialog
    GlassDialog(
        visible = showResetDialog,
        onDismissRequest = {
            showResetDialog = false
            authViewModel.clearResetState()
        },
        title = "Password Reset Request",
        subtitle = "Firebase Encrypted Recovery",
        accentColor = glass.cyanAccent,
        dismissButton = {
            GlassButton(
                text = "Cancel",
                onClick = {
                    showResetDialog = false
                    authViewModel.clearResetState()
                },
                variant = GlassButtonVariant.Ghost,
                modifier = Modifier.width(108.dp)
            )
        },
        confirmButton = {
            GlassButton(
                text = "Send Link",
                onClick = { authViewModel.sendPasswordReset(resetEmailInput) },
                variant = GlassButtonVariant.Primary,
                isLoading = resetState is PasswordResetUiState.Loading,
                enabled = resetState !is PasswordResetUiState.Loading,
                modifier = Modifier.width(140.dp)
            )
        }
    ) {
        Text(
            text = "Enter your operator email to receive a secure Firebase password reset link.",
            style = MaterialTheme.typography.bodySmall,
            color = glass.textMuted
        )

        Spacer(modifier = Modifier.height(Spacing12))

        GlassInputField(
            value = resetEmailInput,
            onValueChange = {
                resetEmailInput = it
                authViewModel.clearResetState()
            },
            label = "Account Email",
            placeholder = "operator@cybernexus.ai",
            isError = resetState is PasswordResetUiState.Error,
            showClearButton = true,
            onClear = {
                resetEmailInput = ""
                authViewModel.clearResetState()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (resetState !is PasswordResetUiState.Loading) {
                        authViewModel.sendPasswordReset(resetEmailInput)
                    }
                }
            )
        )

        if (resetState is PasswordResetUiState.Error) {
            Spacer(modifier = Modifier.height(Spacing12))
            GlassErrorState(
                title = "Reset Unavailable",
                message = resetState.message,
                onDismiss = { authViewModel.clearResetState() }
            )
        }

        if (resetState is PasswordResetUiState.Success) {
            Spacer(modifier = Modifier.height(Spacing12))
            GlassPanel(
                style = GlassPanelStyle.Recessed,
                cornerRadius = CornerRadiusMedium,
                accentColor = CyberSuccess
            ) {
                GlassChip(
                    label = "RECOVERY LINK SENT",
                    selected = true,
                    leadingDot = true,
                    accentColor = CyberSuccess
                )
                Spacer(modifier = Modifier.height(SpacingSm))
                Text(
                    text = resetState.message,
                    color = glass.textPrimary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
