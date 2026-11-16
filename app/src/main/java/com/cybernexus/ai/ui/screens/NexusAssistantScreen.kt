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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.cybernexus.ai.ui.components.CyberTextField
import com.cybernexus.ai.ui.components.CyberTopBar
import com.cybernexus.ai.ui.theme.CyberCyan
import com.cybernexus.ai.ui.theme.CyberElectricBlue
import com.cybernexus.ai.ui.theme.CyberGradientBackground
import com.cybernexus.ai.ui.theme.CyberNavyCard
import com.cybernexus.ai.ui.theme.CyberNavyDeep
import com.cybernexus.ai.ui.theme.CyberViolet
import com.cybernexus.ai.ui.theme.GlassBorder
import com.cybernexus.ai.ui.theme.TextPrimary
import com.cybernexus.ai.ui.theme.TextSecondary

data class ChatMessage(val sender: String, val text: String, val isAssistant: Boolean)

@Composable
fun NexusAssistantScreen(
    navigator: NexusNavigator,
    modifier: Modifier = Modifier
) {
    var queryText by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                sender = "Nexus AI",
                text = "Greetings, Operator. I am your CYBERNEXUS Defensive Intelligence Advisor. How can I assist in fortifying your mobile environment today?",
                isAssistant = true
            )
        )
    }

    val samplePrompts = listOf(
        "How do I secure home Wi-Fi against DNS hijacking?",
        "What are the indicators of a SIM swap attack?",
        "Explain passkey vs hardware 2FA security benefits"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberGradientBackground)
    ) {
        CyberTopBar(
            title = "Nexus AI Assistant",
            subtitle = "Conversational Cybersecurity Intelligence",
            onBackClick = { navigator.popBackStack() }
        )

        // Banner
        CyberGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            backgroundColor = CyberNavyCard.copy(alpha = 0.5f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CyberMiniBadge(text = "Phase 2 UI Foundation", color = CyberViolet)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Gemini Nano & Cloud Roadmap (Phase 8)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }

        // Chat Transcript
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message = message)
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Suggested Inquiries:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(samplePrompts) { prompt ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberNavyCard)
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            messages.add(ChatMessage(sender = "Operator", text = prompt, isAssistant = false))
                            messages.add(
                                ChatMessage(
                                    sender = "Nexus AI",
                                    text = "[Phase 2 Interface] Defensive query received: '$prompt'. Live reasoning engine connects in Phase 8.",
                                    isAssistant = true
                                )
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "💬 $prompt",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Input bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberNavyDeep)
                .border(1.dp, GlassBorder)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    label = "",
                    placeholder = "Ask Nexus defensive intelligence...",
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (queryText.isNotBlank()) CyberCyan else CyberNavyCard)
                        .clickable(enabled = queryText.isNotBlank()) {
                            messages.add(ChatMessage(sender = "Operator", text = queryText, isAssistant = false))
                            messages.add(
                                ChatMessage(
                                    sender = "Nexus AI",
                                    text = "[Phase 2 UI] Advisory prompt staged: '$queryText'. Autonomous intelligence response activation is scheduled for Phase 8.",
                                    isAssistant = true
                                )
                            )
                            queryText = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "➤",
                        color = if (queryText.isNotBlank()) CyberNavyDeep else TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isAssistant = message.isAssistant
    val alignment = if (isAssistant) Alignment.Start else Alignment.End
    val bubbleColor = if (isAssistant) CyberNavyCard else Color(0x332563EB)
    val borderColor = if (isAssistant) GlassBorder else CyberElectricBlue.copy(alpha = 0.4f)
    val shape = if (isAssistant) {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = message.sender,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isAssistant) CyberCyan else CyberElectricBlue,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bubbleColor)
                .border(1.dp, borderColor, shape)
                .padding(14.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}
