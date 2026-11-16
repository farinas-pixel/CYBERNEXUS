package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberSecondaryButton
import com.cybernexus.ai.ui.components.CyberStatusChip
import com.cybernexus.ai.ui.components.CyberTextButton
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberInfo
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var identity by remember { mutableStateOf("") }
    var passkey by remember { mutableStateOf("") }
    var rememberToken by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Security Sign In",
            subtitle = "Shield Authentication Portal",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Emblem
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(CyberNavyCard, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🔐", fontSize = 32.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Authenticate Operator",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = TextPrimary
            )

            Text(
                text = "Sign in to access your Nexus Command Centre",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Glassmorphic Input Card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                CyberTextField(
                    value = identity,
                    onValueChange = { identity = it },
                    label = "Operator Handle or Email",
                    placeholder = "operator@cybernexus.ai"
                )

                Spacer(modifier = Modifier.height(16.dp))

                CyberTextField(
                    value = passkey,
                    onValueChange = { passkey = it },
                    label = "Security Passkey",
                    placeholder = "••••••••••••",
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        CyberStatusChip(
                            text = if (rememberToken) "Token Saved" else "Session Only",
                            isOperational = rememberToken,
                            activeColor = CyberCyan
                        )
                    }

                    CyberTextButton(
                        text = "Reset Passkey",
                        onClick = { /* Phase 3 auth recovery */ },
                        color = CyberInfo
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                CyberPrimaryButton(
                    text = "Authorize & Access",
                    onClick = { navigator.navigateAndClear(NavDestination.Dashboard) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Boundary & Roadmap Notice
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Authentication Roadmap",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Production Firebase Authentication & Encrypted Credential Vault are scheduled for Phase 3. This screen establishes the complete user interface and navigation flow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "New operator?",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                CyberTextButton(
                    text = "Initialize Shield Account",
                    onClick = { navigator.navigate(NavDestination.Register) },
                    color = CyberCyan
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
