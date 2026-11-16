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
import com.cybernexus.ai.navigation.NexusNavigator
import com.cybernexus.ai.ui.components.CyberGlassCard
import com.cybernexus.ai.ui.components.CyberMiniBadge
import com.cybernexus.ai.ui.components.CyberPrimaryButton
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

@Composable
fun ActivityHistoryScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All Events") }
    val scrollState = rememberScrollState()

    val filters = listOf("All Events", "Audits", "Defensive Alerts", "System State")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Activity & Security Alerts",
            subtitle = "Encrypted Local Audit Log",
            onBackClick = { navigator.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Header card
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0x2200E5FF), CircleShape)
                            .border(1.dp, CyberCyan.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "📋", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Security Audit Timeline",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Chronological record of defensive inspections and platform events",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CyberMiniBadge(text = "Phase 12 Core", color = CyberCyan)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filterName ->
                    val isSelected = selectedFilter == filterName
                    val shape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (isSelected) CyberNavyCard else Color(0x33131D31))
                            .border(1.dp, if (isSelected) CyberCyan else GlassBorder, shape)
                            .clickable { selectedFilter = filterName }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filterName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = if (isSelected) CyberCyan else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Baseline Event Card (Authentic Phase 1 Initialization Event)
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Encrypted Audit Log Foundation",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberNavyCard)
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Platform Initialization",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CyberCyan
                            )
                            CyberMiniBadge(text = "SYSTEM", color = CyberCyan)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Phase 1 and Phase 2 foundational architectures initialized successfully. Local logging pipeline ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CyberPrimaryButton(
                    text = "Export Encrypted Audit Log",
                    onClick = { /* Phase 12 Encrypted export */ }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scope Banner
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Encrypted Local Storage Notice",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Encrypted Room/SQLCipher local database storage, notification listeners, and incident archival will integrate in Phase 12 (Activity and History). Zero simulated or fabricated threat histories are generated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
