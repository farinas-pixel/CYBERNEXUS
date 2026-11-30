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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.data.audit.repository.AuditVaultRepositoryImpl
import com.cybernexus.ai.domain.audit.model.AuditCategory
import com.cybernexus.ai.domain.audit.model.SecurityTimelineEvent
import com.cybernexus.ai.domain.audit.model.VaultStatus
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
import com.cybernexus.ai.ui.viewmodel.ActivityHistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityHistoryScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier,
    viewModel: ActivityHistoryViewModel? = null
) {
    val context = LocalContext.current
    val activeViewModel = viewModel ?: remember {
        val repo = AuditVaultRepositoryImpl(context.applicationContext)
        ActivityHistoryViewModel(repo)
    }

    val selectedFilter by activeViewModel.selectedFilter.collectAsState()
    val timelineEvents by activeViewModel.timelineEvents.collectAsState()
    val vaultStatus by activeViewModel.vaultStatus.collectAsState()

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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Header card
            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color(0x2200E5FF), CircleShape)
                                .border(1.dp, CyberCyan.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🛡️", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Security Audit Timeline",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Encrypted Room/SQLCipher local audit vault (STRICTLY_LOCAL)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        CyberMiniBadge(text = "AES-256", color = CyberCyan)
                    }
                }
            }

            // Vault Health Banner (if Keystore unavailable, corrupted, or recovered)
            item {
                when (val status = vaultStatus) {
                    is VaultStatus.Active -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x2200E5FF))
                                .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🔒", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Vault Encrypted • ${status.dbName} (${status.eventCount} records)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                    is VaultStatus.KeystoreUnavailable -> {
                        CyberGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0x33FFB300)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "⚠️", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Hardware Keystore Unavailable",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFFB300)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Audit persistence disabled to maintain cryptographic integrity. Session alerts maintained in RAM only.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    is VaultStatus.KeyInvalidated, is VaultStatus.Corrupted -> {
                        val reason = if (status is VaultStatus.KeyInvalidated) status.reason else (status as VaultStatus.Corrupted).reason
                        CyberGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0x33FF1744)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🚨", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Vault Access Invalidation",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFF1744)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$reason. Prior vault file is preserved untouched on disk.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                CyberPrimaryButton(
                                    text = "Recover Vault (Non-Destructive)",
                                    onClick = { activeViewModel.triggerRecovery() }
                                )
                            }
                        }
                    }
                    is VaultStatus.Recovered -> {
                        CyberGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0x3300E676)
                        ) {
                            Column {
                                Text(
                                    text = "Vault Successfully Recovered",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF00E676)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Active DB: ${status.newDbName}. Prior archive preserved: ${status.archivedDbName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Filter Chips
            item {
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
                                .clickable { activeViewModel.setFilter(filterName) }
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
            }

            // Empty state if no events
            if (timelineEvents.isEmpty()) {
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🛡️", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Events in '$selectedFilter'",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Defensive inspections and platform events will be cryptographically logged here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                // Event Cards
                items(timelineEvents, key = { it.eventId }) { event ->
                    TimelineEventCard(event = event)
                }
            }

            // Scope & Privacy Banner
            item {
                CyberGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CyberMiniBadge(text = "STRICTLY_LOCAL", color = CyberViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zero-Cloud Inviolable Invariant",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Audit logs are encrypted using SQLCipher AES-256 with AndroidKeyStore protection. Stored exclusively in app-private noBackupFilesDir. Zero telemetry or logs are transmitted to external servers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun TimelineEventCard(
    event: SecurityTimelineEvent,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val formattedDate = remember(event.timestamp) { dateFormat.format(Date(event.timestamp)) }

    val badgeColor = when (event.severity.uppercase()) {
        "CRITICAL" -> Color(0xFFFF1744)
        "WARNING" -> Color(0xFFFF9100)
        else -> CyberCyan
    }

    CyberGlassCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                CyberMiniBadge(text = event.category.name, color = badgeColor)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = event.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (!event.targetResource.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Resource: ${event.targetResource}",
                    style = MaterialTheme.typography.labelSmall.copy(color = CyberCyan.copy(alpha = 0.8f))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondary
                )
                Text(
                    text = "Action: ${event.actionTaken} • 🔒 Local",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = badgeColor
                )
            }
        }
    }
}
