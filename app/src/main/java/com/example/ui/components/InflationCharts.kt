package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.max
import kotlin.math.pow

@Composable
fun LabComparisonChart(
    principalManYen: Int,
    inflationRatePct: Float,
    investmentReturnPct: Float,
    years: Int,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val cashRealColor = semantic.inflationRed
    val investRealColor = semantic.valueGreen
    val chartDesc = stringResource(R.string.cd_chart_summary)
    val baselineDash = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f)) }

    val (points, maxVal) = remember(principalManYen, inflationRatePct, investmentReturnPct, years) {
        val list = (0..years).map { yr ->
            val cpiMult = (1.0 + inflationRatePct / 100.0).pow(yr.toDouble())
            val cashReal = principalManYen / cpiMult
            val investNominal = principalManYen * (1.0 + investmentReturnPct / 100.0).pow(yr.toDouble())
            val investReal = investNominal / cpiMult
            cashReal to investReal
        }
        val peak = list.maxOf { max(it.first, it.second) }.coerceAtLeast(principalManYen.toDouble())
        list to peak
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChartLegendItem(color = investRealColor, label = "運用(実質価値)")
            ChartLegendItem(color = cashRealColor, label = "現金のみ(実質価値)")
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .semantics { contentDescription = chartDesc },
        ) {
            val padX = 8.dp.toPx()
            val padY = 10.dp.toPx()
            val plotW = (size.width - padX * 2).coerceAtLeast(1f)
            val plotH = (size.height - padY * 2).coerceAtLeast(1f)
            val baseLineBottom = padY + plotH

            for (i in 0..3) {
                val y = padY + plotH * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            val baseRatio = (principalManYen.toDouble() / maxVal).toFloat().coerceIn(0f, 1f)
            val baseY = padY + plotH * (1f - baseRatio)
            drawLine(
                color = gridColor.copy(alpha = 0.9f),
                start = Offset(padX, baseY),
                end = Offset(size.width - padX, baseY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = baselineDash,
            )

            fun xFor(idx: Int): Float = padX + plotW * (idx.toFloat() / years.coerceAtLeast(1))
            fun yFor(v: Double): Float {
                val ratio = (v / maxVal).toFloat().coerceIn(0f, 1f)
                return padY + plotH * (1f - ratio)
            }

            val cashPath = Path()
            val investPath = Path()
            val investArea = Path()
            points.forEachIndexed { idx, (cashVal, invVal) ->
                val x = xFor(idx)
                val cy = yFor(cashVal)
                val iy = yFor(invVal)
                if (idx == 0) {
                    cashPath.moveTo(x, cy)
                    investPath.moveTo(x, iy)
                    investArea.moveTo(x, baseLineBottom)
                    investArea.lineTo(x, iy)
                } else {
                    cashPath.lineTo(x, cy)
                    investPath.lineTo(x, iy)
                    investArea.lineTo(x, iy)
                }
            }
            investArea.lineTo(xFor(years), baseLineBottom)
            investArea.close()

            drawPath(
                path = investArea,
                brush = Brush.verticalGradient(
                    colors = listOf(investRealColor.copy(alpha = 0.2f), investRealColor.copy(alpha = 0.02f)),
                    startY = padY,
                    endY = baseLineBottom,
                ),
            )
            drawPath(
                path = cashPath,
                color = cashRealColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                path = investPath,
                color = investRealColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            val lastPair = points.last()
            drawCircle(cashRealColor, 4.dp.toPx(), Offset(xFor(years), yFor(lastPair.first)))
            drawCircle(investRealColor, 5.dp.toPx(), Offset(xFor(years), yFor(lastPair.second)))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "現在（${principalManYen}万円）",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${years}年後",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
