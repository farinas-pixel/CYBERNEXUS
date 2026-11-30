package com.cybernexus.ai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.BorderHighlight
import com.cybernexus.ai.ui.theme.CornerRadiusHero
import com.cybernexus.ai.ui.theme.CornerRadiusNavBar
import com.cybernexus.ai.ui.theme.CyberGlassMotion
import com.cybernexus.ai.ui.theme.CybernexusTheme
import com.cybernexus.ai.ui.theme.DualLayerBorderBrush
import com.cybernexus.ai.ui.theme.ElectricCyan
import com.cybernexus.ai.ui.theme.GlassFloatingNavBrush
import com.cybernexus.ai.ui.theme.GlassNavBarBottomMargin
import com.cybernexus.ai.ui.theme.GlassNavBarHeight
import com.cybernexus.ai.ui.theme.GlassNavBarHorizontalMargin
import com.cybernexus.ai.ui.theme.GlassNavBarShape
import com.cybernexus.ai.ui.theme.TextMutedTelemetry
import com.cybernexus.ai.ui.theme.TextPrimaryIcy
import com.cybernexus.ai.ui.theme.TouchTargetMin

data class GlassNavItem(
    val route: String,
    val label: String,
    val icon: @Composable (selected: Boolean) -> Unit,
    val contentDescription: String = label,
    val badgeText: String? = null
)

/**
 * Pure helper resolving the selected index safely within [items]. Returns 0 if no route matches.
 */
fun resolveGlassNavSelectedIndex(
    items: List<GlassNavItem>,
    selectedRoute: String
): Int {
    if (items.isEmpty()) return -1
    val idx = items.indexOfFirst { it.route == selectedRoute }
    return if (idx >= 0) idx else 0
}

/**
 * Floating 3D Glassmorphism Navigation Bar with layered ambient shadows,
 * specular top bevel highlight, animated active cyan/violet glow pill,
 * and WCAG-compliant >= 48dp touch targets.
 */
@Composable
fun GlassNavigationBar(
    items: List<GlassNavItem>,
    selectedRoute: String,
    onItemSelected: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan,
    secondaryAccentColor: Color = AiViolet
) {
    if (items.isEmpty()) return
    val selectedIndex = resolveGlassNavSelectedIndex(items, selectedRoute)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = GlassNavBarHorizontalMargin,
                end = GlassNavBarHorizontalMargin,
                bottom = GlassNavBarBottomMargin
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(GlassNavBarHeight)
                .glassAmbientShadow(
                    elevation = GlassElevation.Hero,
                    cornerRadius = CornerRadiusNavBar,
                    glowColor = accentColor
                )
                .clip(GlassNavBarShape)
                .background(GlassFloatingNavBrush)
                .border(1.dp, DualLayerBorderBrush, GlassNavBarShape)
                .cyberSpecularHighlight(
                    highlightColor = BorderHighlight,
                    cornerRadius = CornerRadiusNavBar
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex.coerceAtLeast(0),
                animationSpec = spring(
                    dampingRatio = CyberGlassMotion.PANEL_SPRING_DAMPING,
                    stiffness = CyberGlassMotion.PANEL_SPRING_STIFFNESS
                ),
                label = "glass_nav_pill_offset"
            )
            val pillShape = RoundedCornerShape(CornerRadiusHero)

            // Animated active glow pill sliding behind selected item
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .drawBehind {
                        val corner = CornerRadius(CornerRadiusHero.toPx(), CornerRadiusHero.toPx())
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxOf(size.width, size.height) * 0.7f
                            ),
                            cornerRadius = corner
                        )
                    }
                    .clip(pillShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.22f),
                                secondaryAccentColor.copy(alpha = 0.18f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.65f),
                                secondaryAccentColor.copy(alpha = 0.55f)
                            )
                        ),
                        shape = pillShape
                    )
                    .cyberSpecularHighlight(
                        highlightColor = BorderHighlight.copy(alpha = 0.45f),
                        cornerRadius = CornerRadiusHero
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val itemColor by animateColorAsState(
                        targetValue = if (isSelected) TextPrimaryIcy else TextMutedTelemetry,
                        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
                        label = "glass_nav_item_color"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) accentColor else TextMutedTelemetry,
                        animationSpec = tween(durationMillis = CyberGlassMotion.FAST_DURATION_MS),
                        label = "glass_nav_icon_tint"
                    )
                    val interactionSource = remember(item.route) { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = TouchTargetMin, minHeight = TouchTargetMin)
                            .clip(pillShape)
                            .semantics(mergeDescendants = true) {
                                this.role = Role.Tab
                                this.selected = isSelected
                                this.contentDescription = item.contentDescription
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onItemSelected(item) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            CompositionLocalProvider(LocalContentColor provides iconTint) {
                                item.icon(isSelected)
                            }
                            if (!item.badgeText.isNullOrBlank()) {
                                CyberMiniBadge(
                                    text = item.badgeText,
                                    color = accentColor,
                                    modifier = Modifier.offset(x = 10.dp, y = (-4).dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "GlassNavigationBar Preview", showBackground = true, backgroundColor = 0xFF050B16)
@Composable
fun GlassNavigationBarPreview() {
    CybernexusTheme {
        val sampleItems = listOf(
            GlassNavItem("dashboard", "Command", { Text("◈") }),
            GlassNavItem("link", "Links", { Text("⛓") }),
            GlassNavItem("assistant", "Nexus AI", { Text("✦") }, badgeText = "AI"),
            GlassNavItem("privacy", "Privacy", { Text("🛡") })
        )
        GlassNavigationBar(
            items = sampleItems,
            selectedRoute = "assistant",
            onItemSelected = {}
        )
    }
}
