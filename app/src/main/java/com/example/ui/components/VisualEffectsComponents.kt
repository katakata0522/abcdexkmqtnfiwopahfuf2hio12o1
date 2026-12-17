package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CharacterId
import com.example.model.InflationHeatLevel
import com.example.model.PlayerCharacter
import com.example.model.ScenarioId
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
fun characterPortraitRes(id: CharacterId): Int = when (id) {
    CharacterId.YOUNG_WORKER -> R.drawable.img_char_design_aoi_v2_1797466131732
    CharacterId.FAMILY_PLANNER -> R.drawable.img_char_design_haruki_1797466097450
    CharacterId.FREELANCE_CREATOR -> R.drawable.img_char_design_ren_1797466100393
}

@Composable
fun CharacterPortraitAvatar(
    characterId: CharacterId,
    contentDescription: String,
    size: Dp,
    accentColor: Color,
    isHighlighted: Boolean = false,
    isCircle: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val shape = if (isCircle) CircleShape else RoundedCornerShape(18.dp)
    val borderWidth = if (isHighlighted) 2.5.dp else 1.8.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF0D1729))
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = if (isHighlighted) {
                        listOf(accentColor, Color(0xFFF2B84B))
                    } else {
                        listOf(accentColor.copy(alpha = 0.85f), accentColor.copy(alpha = 0.35f))
                    },
                ),
                shape = shape,
            ),
    ) {
        Image(
            painter = painterResource(id = characterPortraitRes(characterId)),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun StageAtmosphereBanner(
    scenarioId: ScenarioId,
    modifier: Modifier = Modifier,
) {
    val (bgStart, bgEnd, curveColor, glowColor) = when (scenarioId) {
        ScenarioId.MILD_TARGET -> QuadColor(
            Color(0xFF0E2C33),
            Color(0xFF174A4E),
            Color(0xFF5AD4B5),
            Color(0xFF39C6A0),
        )
        ScenarioId.MODERN_WAVE -> QuadColor(
            Color(0xFF132446),
            Color(0xFF1E3E78),
            Color(0xFF7CB2FF),
            Color(0xFF4A90FF),
        )
        ScenarioId.STAGFLATION_70S -> QuadColor(
            Color(0xFF312214),
            Color(0xFF583819),
            Color(0xFFF2B84B),
            Color(0xFFE58C2E),
        )
        ScenarioId.HYPER_SHOCK -> QuadColor(
            Color(0xFF3B1218),
            Color(0xFF6E1D27),
            Color(0xFFFF7A68),
            Color(0xFFFF4D38),
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp),
    ) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.horizontalGradient(listOf(bgStart, bgEnd)),
        )

        // Atmospheric radial glow on right side
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.25f),
                radius = w * 0.38f,
            ),
            radius = w * 0.38f,
            center = Offset(w * 0.85f, h * 0.25f),
        )

        // Subtle chart grid
        val lineCol = Color.White.copy(alpha = 0.08f)
        drawLine(lineCol, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), 1.dp.toPx())
        drawLine(lineCol, Offset(0f, h * 0.70f), Offset(w, h * 0.70f), 1.dp.toPx())

        // Distinct signature inflation silhouette per scenario
        val curvePoints = when (scenarioId) {
            ScenarioId.MILD_TARGET -> listOf(0.80f, 0.74f, 0.68f, 0.60f, 0.52f, 0.44f, 0.36f)
            ScenarioId.MODERN_WAVE -> listOf(0.82f, 0.76f, 0.56f, 0.62f, 0.42f, 0.34f, 0.24f)
            ScenarioId.STAGFLATION_70S -> listOf(0.76f, 0.48f, 0.66f, 0.34f, 0.54f, 0.26f, 0.20f)
            ScenarioId.HYPER_SHOCK -> listOf(0.86f, 0.80f, 0.72f, 0.56f, 0.36f, 0.16f, 0.08f)
        }

        val stepX = w / (curvePoints.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()
        curvePoints.forEachIndexed { idx, yFrac ->
            val x = idx * stepX
            val y = h * yFrac
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (idx - 1) * stepX
                val prevY = h * curvePoints[idx - 1]
                val cx = (prevX + x) * 0.5f
                linePath.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(curveColor.copy(alpha = 0.28f), Color.Transparent),
            ),
        )
        drawPath(
            path = linePath,
            color = curveColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

private data class QuadColor(
    val a: Color,
    val b: Color,
    val c: Color,
    val d: Color,
)

@Composable
fun HeatAuraCanvas(
    heatLevel: InflationHeatLevel,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val auraColor = when (heatLevel) {
        InflationHeatLevel.CALM -> semantic.valueGreen
        InflationHeatLevel.WARM -> semantic.goldAccent
        InflationHeatLevel.HOT -> Color(0xFFE86A2C)
        InflationHeatLevel.CRITICAL -> semantic.inflationRed
    }
    val infinite = rememberInfiniteTransition(label = "heat_aura")
    val pulse by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (heatLevel == InflationHeatLevel.CRITICAL) 1200 else 2800,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heat_pulse",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    auraColor.copy(alpha = 0.26f * pulse),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.9f, size.height * 0.15f),
                radius = size.width * 0.65f,
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.9f, size.height * 0.15f),
        )
    }
}

@Composable
fun PurchasingPowerArcGauge(
    tenThousandRealYen: Long,
    cpiMultiplier: Double,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val targetFraction = (tenThousandRealYen.toFloat() / 10_000f).coerceIn(0.03f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 180f),
        label = "pp_gauge_sweep",
    )
    val gaugeColor = when {
        targetFraction >= 0.8f -> semantic.valueGreen
        targetFraction >= 0.55f -> semantic.goldAccent
        else -> semantic.inflationRed
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "1万円札のいまの実質パワー",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(
                modifier = Modifier
                    .size(width = 216.dp, height = 122.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 16.dp.toPx()
                    val pad = strokePx / 2f + 4.dp.toPx()
                    val arcWidth = size.width - pad * 2f
                    val arcHeight = arcWidth
                    val topLeft = Offset(pad, pad)
                    val arcSize = Size(arcWidth, arcHeight)

                    // Track arc
                    drawArc(
                        color = Color(0xFFE2E8F2),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    // Active arc
                    val sweep = 180f * animatedFraction
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(semantic.inflationRed, semantic.goldAccent, semantic.valueGreen),
                        ),
                        startAngle = 180f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )

                    // Luminous dial tip
                    val angleRad = (180.0 + sweep) * PI / 180.0
                    val radius = arcWidth / 2f
                    val cx = topLeft.x + radius + (radius * cos(angleRad)).toFloat()
                    val cy = topLeft.y + radius + (radius * sin(angleRad)).toFloat()
                    drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(color = gaugeColor, radius = 4.dp.toPx(), center = Offset(cx, cy))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 2.dp),
                ) {
                    Text(
                        text = formatYen(tenThousandRealYen),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = gaugeColor,
                    )
                    Text(
                        text = "物価 ${formatMultiplier(cpiMultiplier)}（残り ${(targetFraction * 100).toInt()}%）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun RankCelebrationHeroCard(
    stageLabel: String,
    rank: String,
    rankTitle: String,
    rankColor: Color,
    rankFeedback: String,
    gameScore: Int,
    tacticalReads: Int,
    xpGained: Int,
    level: Int,
    levelTitle: String,
    character: PlayerCharacter?,
    celebrate: Boolean,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.35f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "rank_stamp_scale",
    )
    val animatedScore by animateIntAsState(
        targetValue = if (revealed) gameScore else 0,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "result_score_countup",
    )
    val infinite = rememberInfiniteTransition(label = "rank_confetti")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_phase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF101D35), semantic.heroBannerBg, Color(0xFF1A2D4F)),
                ),
            ),
    ) {
        // Celebration sunburst & floating sparkles
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = 110.dp.toPx()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(rankColor.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 160.dp.toPx(),
                ),
                radius = 160.dp.toPx(),
                center = Offset(cx, cy),
            )

            if (celebrate) {
                val confettiColors = listOf(
                    Color(0xFFF2B84B),
                    Color(0xFF5AD4B5),
                    Color(0xFF8AB8FF),
                    Color(0xFFFF8F7A),
                )
                for (i in 0 until 16) {
                    val xFrac = ((i * 37 + 13) % 94 + 3) / 100f
                    val speed = 0.6f + (i % 3) * 0.25f
                    val yFrac = ((i * 0.17f + drift * speed) % 1f)
                    val sway = sin((drift * 2f * PI + i).toDouble()).toFloat() * 8.dp.toPx()
                    val r = (2.5f + (i % 3)).dp.toPx()
                    drawCircle(
                        color = confettiColors[i % confettiColors.size].copy(alpha = 0.65f),
                        radius = r,
                        center = Offset(size.width * xFrac + sway, size.height * yFrac),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stageLabel,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFB8C9E6),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (character != null) {
                    CharacterPortraitAvatar(
                        characterId = character.id,
                        contentDescription = character.name,
                        size = 64.dp,
                        accentColor = rankColor,
                        isHighlighted = celebrate,
                        isCircle = true,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .scale(badgeScale)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(rankColor, rankColor.copy(alpha = 0.78f)),
                            ),
                        )
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(Color(0xFFF2B84B), Color.White)),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = rank,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                }
            }

            Text(
                text = rankTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = rankFeedback,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE0E8F6),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroStatBox("SCORE", formatScore(animatedScore), Color(0xFFF2B84B), Modifier.weight(1f))
                HeroStatBox("コンボ発動", "${tacticalReads}回", Color(0xFF9EC0FF), Modifier.weight(1f))
                HeroStatBox("獲得XP", "+${xpGained} XP", Color(0xFF5AD4B5), Modifier.weight(1f))
            }

            Text(
                text = "現在 Lv.$level「$levelTitle」",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFDCE5F5),
            )
        }
    }
}

@Composable
private fun HeroStatBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF213457).copy(alpha = 0.85f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFB3C3DE),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = DisplayNumericFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = valueColor,
            maxLines = 1,
        )
    }
}
