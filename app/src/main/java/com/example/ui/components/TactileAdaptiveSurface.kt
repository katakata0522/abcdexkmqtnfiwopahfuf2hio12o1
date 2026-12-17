package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.EverydayItem
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import com.example.viewmodel.InflationViewModel

enum class DeviceLayoutClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

@Immutable
data class AdaptiveLayoutSpec(
    val widthClass: DeviceLayoutClass = DeviceLayoutClass.COMPACT,
    val isLandscape: Boolean = false,
    val availableWidthDp: Dp = 390.dp,
    val availableHeightDp: Dp = 844.dp,
) {
    val isCompact: Boolean get() = widthClass == DeviceLayoutClass.COMPACT
    val isMediumOrWider: Boolean get() = widthClass != DeviceLayoutClass.COMPACT
    val isExpanded: Boolean get() = widthClass == DeviceLayoutClass.EXPANDED
    val horizontalPadding: Dp
        get() = when (widthClass) {
            DeviceLayoutClass.COMPACT -> 16.dp
            DeviceLayoutClass.MEDIUM -> 24.dp
            DeviceLayoutClass.EXPANDED -> 28.dp
        }
    val paneSpacing: Dp
        get() = when (widthClass) {
            DeviceLayoutClass.COMPACT -> 14.dp
            DeviceLayoutClass.MEDIUM -> 18.dp
            DeviceLayoutClass.EXPANDED -> 22.dp
        }
}

val LocalAdaptiveLayout = staticCompositionLocalOf { AdaptiveLayoutSpec() }

fun computeAdaptiveLayoutSpec(maxWidth: Dp, maxHeight: Dp): AdaptiveLayoutSpec {
    val widthClass = when {
        maxWidth >= 840.dp -> DeviceLayoutClass.EXPANDED
        maxWidth >= 600.dp -> DeviceLayoutClass.MEDIUM
        else -> DeviceLayoutClass.COMPACT
    }
    return AdaptiveLayoutSpec(
        widthClass = widthClass,
        isLandscape = maxWidth > maxHeight,
        availableWidthDp = maxWidth,
        availableHeightDp = maxHeight,
    )
}

@Composable
fun TactileAppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val baseBg = MaterialTheme.colorScheme.background
    val topGlow = if (isDark) Color(0xFF1F3356) else Color(0xFFFFFDF8)
    val warmWash = if (isDark) Color(0xFF132632) else Color(0xFFEBE4D4)
    val dotColor = if (isDark) Color.White.copy(alpha = 0.045f) else Color(0xFF16243E).copy(alpha = 0.045f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawWithCache {
                val topBrush = Brush.radialGradient(
                    colors = listOf(topGlow.copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.08f),
                    radius = size.maxDimension * 0.72f,
                )
                val warmBrush = Brush.radialGradient(
                    colors = listOf(warmWash.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.92f),
                    radius = size.maxDimension * 0.65f,
                )
                val canvasW = size.width
                val canvasH = size.height
                val spacing = 22.dp.toPx()
                val dotStrokeWidth = 2.dp.toPx()
                val dotPoints = buildList {
                    var y = spacing * 0.5f
                    while (y < canvasH) {
                        var x = spacing * 0.5f
                        while (x < canvasW) {
                            add(Offset(x, y))
                            x += spacing
                        }
                        y += spacing
                    }
                }
                onDrawBehind {
                    drawRect(brush = topBrush)
                    drawRect(brush = warmBrush)
                    drawPoints(
                        points = dotPoints,
                        pointMode = PointMode.Points,
                        color = dotColor,
                        strokeWidth = dotStrokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            },
    ) {
        content()
    }
}

@Composable
fun TactileElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    accentBorder: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val surface = MaterialTheme.colorScheme.surface
    val surfaceDeep = if (isDark) Color(0xFF131B2A) else Color(0xFFFBF9F5)
    val borderTop = accentBorder?.copy(alpha = 0.72f)
        ?: if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.95f)
    val borderBottom = accentBorder?.copy(alpha = 0.35f)
        ?: MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 4.dp else 3.dp,
                shape = shape,
                ambientColor = Color(0xFF16243E).copy(alpha = 0.14f),
                spotColor = Color(0xFF16243E).copy(alpha = 0.18f),
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(surface, surfaceDeep),
                ),
            )
            .border(
                width = if (accentBorder != null) 1.5.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(borderTop, borderBottom)),
                shape = shape,
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun ReceiptPaperSurface(
    modifier: Modifier = Modifier,
    verticalPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val paperTop = if (isDark) Color(0xFF1E2634) else Color(0xFFFFFDF7)
    val paperBottom = if (isDark) Color(0xFF19202D) else Color(0xFFF6F1E4)
    val edgeColor = if (isDark) Color(0xFF334057) else Color(0xFFDCD3BE)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawWithCache {
                val toothWidth = 10.dp.toPx()
                val toothHeight = 5.dp.toPx()
                val w = size.width
                val h = size.height

                val path = Path().apply {
                    moveTo(0f, toothHeight)
                    var x = 0f
                    while (x < w) {
                        val next = (x + toothWidth).coerceAtMost(w)
                        val mid = (x + next) * 0.5f
                        lineTo(mid, 0f)
                        lineTo(next, toothHeight)
                        x = next
                    }
                    lineTo(w, h - toothHeight)
                    x = w
                    while (x > 0f) {
                        val next = (x - toothWidth).coerceAtLeast(0f)
                        val mid = (x + next) * 0.5f
                        lineTo(mid, h)
                        lineTo(next, h - toothHeight)
                        x = next
                    }
                    close()
                }
                val paperBrush = Brush.verticalGradient(listOf(paperTop, paperBottom))
                val edgeStroke = Stroke(width = 1.dp.toPx())
                onDrawBehind {
                    drawPath(path = path, brush = paperBrush)
                    drawPath(path = path, color = edgeColor, style = edgeStroke)
                }
            }
            .padding(horizontal = 16.dp, vertical = verticalPadding),
        content = content,
    )
}

@Composable
fun ReceiptComparisonCard(
    year: Int,
    items: List<EverydayItem>,
    cpiMultiplier: Double,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    ReceiptPaperSurface(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = semantic.inflationRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "WAVE $year 物価レシート",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "物価 ${formatMultiplier(cpiMultiplier)}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DisplayNumericFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = semantic.inflationRed,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            items.take(4).forEachIndexed { idx, item ->
                val currentPrice = InflationViewModel.safeLong(item.basePriceYen * cpiMultiplier)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${formatYen(item.basePriceYen)} → ${formatYen(currentPrice)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (cpiMultiplier >= 1.15) semantic.inflationRed else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
                if (idx < 3 && idx < items.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}
