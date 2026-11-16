package com.cybernexus.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.navigation.NavDestination
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberTextButton
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var operatorHandle by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var masterPasskey by remember { mutableStateOf("") }
    var confirmPasskey by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf("Personal Shield") }

    val scrollState = rememberScrollState()

    val tiers = listOf(
        "Personal Shield" to "Comprehensive mobile defenses & privacy audit",
        "Opportunity X-Ray" to "Adds investment and job offer scam detection",
        "Enterprise Nexus" to "Fleet telemetry and advanced threat graphs"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Initialize Shield Account",
            subtitle = "New Operator Provisioning",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Emblem
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(CyberNavyCard, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🛡️", fontSize = 30.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Create Security Profile",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = TextPrimary
            )

            Text(
                text = "Deploy your personalized cyber-defense intelligence shield",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Glassmorphic Input Card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                CyberTextField(
                    value = operatorHandle,
                    onValueChange = { operatorHandle = it },
                    label = "Operator Handle",
                    placeholder = "e.g. CyberSentinel01"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Security Alert Email",
                    placeholder = "alerts@cybernexus.ai"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = masterPasskey,
                    onValueChange = { masterPasskey = it },
                    label = "Master Security Passkey",
                    placeholder = "••••••••••••",
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                CyberTextField(
                    value = confirmPasskey,
                    onValueChange = { confirmPasskey = it },
                    label = "Confirm Passkey",
                    placeholder = "••••••••••••",
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Select Defensive Profile",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                tiers.forEach { (tierName, tierDesc) ->
                    val isSelected = selectedTier == tierName
                    val shape = RoundedCornerShape(10.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(shape)
                            .background(if (isSelected) CyberNavyCard else Color(0x33131D31))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CyberCyan else GlassBorder,
                                shape = shape
                            )
                            .clickable { selectedTier = tierName }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        if (isSelected) CyberCyan else Color.Transparent,
                                        CircleShape
                                    )
                                    .border(1.5.dp, if (isSelected) CyberCyan else TextSecondary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = tierName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) CyberCyan else TextPrimary
                                )
                                Text(
                                    text = tierDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                CyberPrimaryButton(
                    text = "Generate Security Shield",
                    onClick = { navigator.navigateAndClear(NavDestination.Dashboard) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Boundary Notice
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Encrypted Vault Scope",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Encrypted user profile persistence and biometric key validation are scheduled for Phase 3. Registration inputs establish the defensive architecture parameters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Already an operator?",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                CyberTextButton(
                    text = "Sign In",
                    onClick = { navigator.navigate(NavDestination.Login) },
                    color = CyberCyan
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
