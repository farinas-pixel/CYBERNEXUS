package com.cybernexus.ai.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==========================================
// CYBERNEXUS AI — Premium Cyber Design Palette
// ==========================================

// Core Brand Tones
val CyberNavyDeep = Color(0xFF070B14)         // Root Background Dark Navy
val CyberNavySurface = Color(0xFF0F172A)      // Elevated Slate Navy
val CyberNavyCard = Color(0xFF131D31)         // Glass Card Base Navy
val CyberNavyBorder = Color(0xFF1E293B)       // Subtle Border Navy

// Vibrant Neon Accents
val CyberElectricBlue = Color(0xFF2563EB)     // Electric Blue Primary
val CyberCyan = Color(0xFF00E5FF)             // Vibrant Cyan Accent
val CyberViolet = Color(0xFF7C3AED)           // Deep AI Violet
val CyberPurple = Color(0xFFA855F7)           // Radiant Lilac Accent

// Glassmorphism Surface Alphas
val GlassBackground = Color(0xCC0B1220)       // 80% Dark Navy Frost
val GlassCard = Color(0xB3131D31)             // 70% Card Frost
val GlassCardElevated = Color(0xD9162238)     // 85% Elevated Card
val GlassBorder = Color(0x3338BDF8)           // 20% Cyan Border Rim
val GlassHighlight = Color(0x1AFFFFFF)        // 10% Top-edge light reflection

// Functional & Semantic Colors
val CyberSuccess = Color(0xFF10B981)          // Emerald Verified
val CyberWarning = Color(0xFFF59E0B)          // Amber Alert
val CyberError = Color(0xFFEF4444)            // Crimson Threat
val CyberInfo = Color(0xFF38BDF8)             // Info Sky Blue

// Text & Content Hierarchy
val TextPrimary = Color(0xFFF8FAFC)           // 98% Light White
val TextSecondary = Color(0xFF94A3B8)         // Slate 400 Muted
val TextTertiary = Color(0xFF64748B)          // Slate 500 Low Emphasis
val TextCyan = Color(0xFF38BDF8)              // Highlight Accent Text

// Gradients
val CyberGradientPrimary = Brush.linearGradient(
    colors = listOf(CyberElectricBlue, CyberCyan)
)

val CyberGradientViolet = Brush.linearGradient(
    colors = listOf(CyberViolet, CyberPurple)
)

val CyberGradientShield = Brush.linearGradient(
    colors = listOf(CyberElectricBlue, CyberViolet, CyberCyan)
)

val CyberGradientCardBorder = Brush.linearGradient(
    colors = listOf(
        Color(0x6600E5FF),
        Color(0x222563EB),
        Color(0x447C3AED)
    )
)

val CyberGradientBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF050811),
        Color(0xFF070B14),
        Color(0xFF0B1222)
    )
)
