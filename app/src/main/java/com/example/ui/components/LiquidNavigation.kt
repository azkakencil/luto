package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassRimGradient
import com.example.ui.theme.GlassRimGradientDark
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabInkPrimary
import com.example.ui.theme.LabInkSecondary
import com.example.ui.theme.LocalIsDarkMode
import com.example.ui.theme.LocalReduceMotion

data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Authentic iOS 26 floating Liquid Glass capsule tab bar with a raised luminous
 * liquid-lens active indicator and spring physics. Respects WindowInsets.navigationBars.
 */
@Composable
fun FloatingGlassBottomBar(
    items: List<NavTabItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val reduceMotion = LocalReduceMotion.current
    val isDark = LocalIsDarkMode.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val isUltraCompact = maxWidth < 340.dp
        val barHorizontalPad = if (isUltraCompact) 4.dp else 6.dp
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(min = 66.dp),
            shape = CircleShape,
            alpha = if (isDark) 0.78f else 0.74f,
            elevation = 10.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = barHorizontalPad, vertical = 5.dp)
            ) {
                val tabWidth = maxWidth / items.size.coerceAtLeast(1)
                val targetOffset = tabWidth * selectedIndex
                val indicatorOffsetState = animateDpAsState(
                    targetValue = targetOffset,
                    animationSpec = if (reduceMotion) {
                        spring(stiffness = Spring.StiffnessHigh)
                    } else {
                        spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
                    },
                    label = "liquid_nav_indicator"
                )

                val lensBrush = if (isDark) {
                    Brush.verticalGradient(
                        listOf(Color(0x38FFFFFF), Color(0x18FFFFFF))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xF5FFFFFF), Color(0xCCE8F1FF))
                    )
                }
                val lensBorder = if (isDark) {
                    BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x4DFFFFFF), Color(0x14FFFFFF))))
                } else {
                    BorderStroke(1.dp, Brush.verticalGradient(listOf(Color.White, Color(0x55B8D4FF))))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    // Raised Liquid Glass Lens active capsule indicator (GPU-only translationX, zero recomposition)
                    Box(
                        modifier = Modifier
                            .graphicsLayer { translationX = indicatorOffsetState.value.toPx() }
                            .width(tabWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp, vertical = 1.dp)
                            .clip(CircleShape)
                            .background(brush = lensBrush, shape = CircleShape)
                            .border(border = lensBorder, shape = CircleShape)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEach { item ->
                            val isSelected = item.route == selectedRoute
                            val tint by animateColorAsState(
                                targetValue = when {
                                    isSelected && isDark -> LabBlueDark
                                    isSelected -> LabBlue
                                    isDark -> Color(0xFF9EA9BF)
                                    else -> LabInkPrimary.copy(alpha = 0.72f)
                                },
                                label = "nav_tint"
                            )
                            val iconScaleState = animateFloatAsState(
                                targetValue = if (isSelected && !reduceMotion) 1.08f else 1f,
                                animationSpec = spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMedium),
                                label = "nav_icon_scale"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 56.dp)
                                    .clip(CircleShape)
                                    .testTag(item.testTag)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true, color = tint),
                                        role = Role.Tab,
                                        onClick = { onSelect(item.route) }
                                    )
                                    .padding(horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(if (isUltraCompact) 20.dp else 22.dp)
                                        .graphicsLayer {
                                            val s = iconScaleState.value
                                            scaleX = s
                                            scaleY = s
                                        }
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdaptiveGlassNavRail(
    items: List<NavTabItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current
    val selectedTint = if (isDark) LabBlueDark else LabBlue
    val unselectedTint = if (isDark) Color(0xFF9EA9BF) else LabInkSecondary
    NavigationRail(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = if (isDark) GlassRimGradientDark else GlassRimGradient
                ),
                shape = CircleShape
            ),
        containerColor = if (isDark) Color(0xD814171F) else Color.White.copy(alpha = 0.72f)
    ) {
        Spacer(Modifier.height(24.dp))
        items.forEach { item ->
            val selected = item.route == selectedRoute
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = selectedTint,
                    selectedTextColor = if (isDark) Color(0xFFF5F7FC) else LabInkPrimary,
                    indicatorColor = if (isDark) Color(0x28FFFFFF) else Color(0xFFEAF2FF),
                    unselectedIconColor = unselectedTint,
                    unselectedTextColor = unselectedTint
                ),
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}
