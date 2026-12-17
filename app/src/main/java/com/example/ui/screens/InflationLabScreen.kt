package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EverydayItem
import com.example.model.LabState
import com.example.ui.components.LabComparisonChart
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.PurchasingPowerArcGauge
import com.example.ui.components.ReceiptPaperSurface
import com.example.ui.components.TactileElevatedCard
import com.example.ui.components.formatManYen
import com.example.ui.components.formatMultiplier
import com.example.ui.components.formatYen
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import com.example.viewmodel.InflationViewModel
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InflationLabScreen(
    labState: LabState,
    everydayItems: List<EverydayItem>,
    onInflationChange: (Float) -> Unit,
    onYearsChange: (Int) -> Unit,
    onPrincipalChange: (Int) -> Unit,
    onInvestReturnChange: (Float) -> Unit,
    onApplyPreset: (LabState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val cpiMultiplier = remember(labState.inflationRatePct, labState.years) {
        (1.0 + labState.inflationRatePct / 100.0).pow(labState.years.toDouble())
    }
    val principalYen = labState.principalManYen * 10_000L
    val realPrincipalYen = InflationViewModel.safeLong(principalYen / cpiMultiplier)
    val investNominalYen = InflationViewModel.safeLong(
        principalYen * (1.0 + labState.investmentReturnPct / 100.0).pow(labState.years.toDouble()),
    )
    val investRealYen = InflationViewModel.safeLong(investNominalYen / cpiMultiplier)
    val doublingYears = if (labState.inflationRatePct > 0.05f) {
        (72.0 / labState.inflationRatePct).roundToInt()
    } else {
        null
    }
    val remainingPct = ((100.0 / cpiMultiplier).roundToInt()).coerceIn(1, 100)
    val onigiriFutureYen = InflationViewModel.safeLong(150.0 * cpiMultiplier)
    val tenThousandRealYen = (10_000.0 / cpiMultiplier).roundToLong().coerceAtLeast(1L)

    val presets = remember {
        listOf(
            "日銀目標 2%" to (2.0f to 20),
            "物価高 4%" to (4.0f to 20),
            "高インフレ 8%" to (8.0f to 15),
            "激震 15%" to (15.0f to 10),
        )
    }

    if (layout.isMediumOrWider) {
        // Medium / Expanded: 2-Column Interactive Simulator Workbench (Sliders on left, live animated results on right)
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1160.dp)
                    .padding(horizontal = layout.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(layout.paneSpacing),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item { LabHeaderSection() }
                    item {
                        LabPresetsRow(
                            presets = presets,
                            labState = labState,
                            onApplyPreset = onApplyPreset,
                        )
                    }
                    item {
                        LabSummaryCallout(
                            labState = labState,
                            realPrincipalYen = realPrincipalYen,
                            remainingPct = remainingPct,
                            onigiriFutureYen = onigiriFutureYen,
                            investRealYen = investRealYen,
                        )
                    }
                    item {
                        LabSlidersCard(
                            labState = labState,
                            onInflationChange = onInflationChange,
                            onYearsChange = onYearsChange,
                            onPrincipalChange = onPrincipalChange,
                            onInvestReturnChange = onInvestReturnChange,
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        LabComparisonResultCard(
                            labState = labState,
                            realPrincipalYen = realPrincipalYen,
                            investNominalYen = investNominalYen,
                            investRealYen = investRealYen,
                            doublingYears = doublingYears,
                        )
                    }
                    item {
                        PurchasingPowerArcGauge(
                            tenThousandRealYen = tenThousandRealYen,
                            cpiMultiplier = cpiMultiplier,
                        )
                    }
                    item {
                        LabFuturePricesReceipt(
                            years = labState.years,
                            cpiMultiplier = cpiMultiplier,
                            everydayItems = everydayItems,
                        )
                    }
                }
            }
        }
    } else {
        // Compact: Crisp single-column simulator flow
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { LabHeaderSection() }
                item {
                    LabPresetsRow(
                        presets = presets,
                        labState = labState,
                        onApplyPreset = onApplyPreset,
                    )
                }
                item {
                    LabSummaryCallout(
                        labState = labState,
                        realPrincipalYen = realPrincipalYen,
                        remainingPct = remainingPct,
                        onigiriFutureYen = onigiriFutureYen,
                        investRealYen = investRealYen,
                    )
                }
                item {
                    LabSlidersCard(
                        labState = labState,
                        onInflationChange = onInflationChange,
                        onYearsChange = onYearsChange,
                        onPrincipalChange = onPrincipalChange,
                        onInvestReturnChange = onInvestReturnChange,
                    )
                }
                item {
                    LabComparisonResultCard(
                        labState = labState,
                        realPrincipalYen = realPrincipalYen,
                        investNominalYen = investNominalYen,
                        investRealYen = investRealYen,
                        doublingYears = doublingYears,
                    )
                }
                item {
                    PurchasingPowerArcGauge(
                        tenThousandRealYen = tenThousandRealYen,
                        cpiMultiplier = cpiMultiplier,
                    )
                }
                item {
                    LabFuturePricesReceipt(
                        years = labState.years,
                        cpiMultiplier = cpiMultiplier,
                        everydayItems = everydayItems,
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun LabHeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "インフレ体感ラボ",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "スライダーを動かして、複利のインフレが現金と身近な値段をどう変えるか実験しよう。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabPresetsRow(
    presets: List<Pair<String, Pair<Float, Int>>>,
    labState: LabState,
    onApplyPreset: (LabState) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        presets.forEach { (label, pair) ->
            val (rate, yrs) = pair
            FilterChip(
                selected = labState.inflationRatePct == rate && labState.years == yrs,
                onClick = { onApplyPreset(labState.copy(inflationRatePct = rate, years = yrs)) },
                label = { Text(label) },
                modifier = Modifier.testTag("lab_preset_$label"),
            )
        }
    }
}

@Composable
private fun LabSummaryCallout(
    labState: LabState,
    realPrincipalYen: Long,
    remainingPct: Int,
    onigiriFutureYen: Long,
    investRealYen: Long,
) {
    val summaryText = if (labState.inflationRatePct <= 0.05f) {
        "物価上昇が0%なら、${labState.principalManYen}万円の購買力は${labState.years}年後もほぼそのまま保たれます。"
    } else {
        val base = "年${String.format(Locale.JAPAN, "%.1f", labState.inflationRatePct)}%のインフレが${labState.years}年続くと、" +
            "現金${labState.principalManYen}万円で買えるモノは約${formatManYen(realPrincipalYen)}分（約${remainingPct}%）に減り、" +
            "おにぎり150円は${formatYen(onigiriFutureYen)}になります。"
        if (investRealYen > realPrincipalYen) {
            "$base 一方、年${String.format(Locale.JAPAN, "%.1f", labState.investmentReturnPct)}%で運用すると実質${formatManYen(investRealYen)}を守れます。"
        } else {
            base
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("lab_plain_summary_card"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Filled.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "ひとこと体感サマリー",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = summaryText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun LabSlidersCard(
    labState: LabState,
    onInflationChange: (Float) -> Unit,
    onYearsChange: (Int) -> Unit,
    onPrincipalChange: (Int) -> Unit,
    onInvestReturnChange: (Float) -> Unit,
) {
    TactileElevatedCard(contentPadding = 16.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LabSliderRow(
                label = "毎年のインフレ率",
                valueText = String.format(Locale.JAPAN, "年 %.1f%%", labState.inflationRatePct),
                value = labState.inflationRatePct,
                valueRange = 0f..15f,
                onValueChange = { onInflationChange((it * 2).roundToInt() / 2f) },
                tag = "lab_slider_inflation",
            )
            LabSliderRow(
                label = "経過年数",
                valueText = "${labState.years}年後",
                value = labState.years.toFloat(),
                valueRange = 1f..40f,
                onValueChange = { onYearsChange(it.roundToInt()) },
                tag = "lab_slider_years",
            )
            LabSliderRow(
                label = "いまの手元資金",
                valueText = "${labState.principalManYen}万円",
                value = labState.principalManYen.toFloat(),
                valueRange = 10f..1000f,
                onValueChange = { onPrincipalChange((it / 10f).roundToInt() * 10) },
                tag = "lab_slider_principal",
            )
            LabSliderRow(
                label = "比較する運用利回り（年率）",
                valueText = String.format(Locale.JAPAN, "年 %.1f%%", labState.investmentReturnPct),
                value = labState.investmentReturnPct,
                valueRange = 0f..10f,
                onValueChange = { onInvestReturnChange((it * 2).roundToInt() / 2f) },
                tag = "lab_slider_return",
            )
        }
    }
}

@Composable
private fun LabComparisonResultCard(
    labState: LabState,
    realPrincipalYen: Long,
    investNominalYen: Long,
    investRealYen: Long,
    doublingYears: Int?,
) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(contentPadding = 16.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.inflationContainer.copy(alpha = 0.65f))
                        .padding(12.dp),
                ) {
                    Text(
                        text = "現金のまま${labState.years}年後",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.onInflationContainer,
                    )
                    Text(
                        text = "実質 ${formatManYen(realPrincipalYen)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = DisplayNumericFamily),
                        color = semantic.inflationRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "額面は${labState.principalManYen}万円のまま",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.valueContainer.copy(alpha = 0.65f))
                        .padding(12.dp),
                ) {
                    Text(
                        text = "年${String.format(Locale.JAPAN, "%.1f", labState.investmentReturnPct)}%運用時",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.onValueContainer,
                    )
                    Text(
                        text = "実質 ${formatManYen(investRealYen)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = DisplayNumericFamily),
                        color = semantic.valueGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "名目 ${formatManYen(investNominalYen)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "72の法則（物価が2倍になる目安）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (doublingYears != null) "約 ${doublingYears}年" else "物価変動なし",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayNumericFamily),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            LabComparisonChart(
                principalManYen = labState.principalManYen,
                inflationRatePct = labState.inflationRatePct,
                investmentReturnPct = labState.investmentReturnPct,
                years = labState.years,
            )
        }
    }
}

@Composable
private fun LabFuturePricesReceipt(
    years: Int,
    cpiMultiplier: Double,
    everydayItems: List<EverydayItem>,
) {
    val semantic = LocalSemanticColors.current

    ReceiptPaperSurface {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${years}年後のスーパーレシート試算",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "物価 ${formatMultiplier(cpiMultiplier)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayNumericFamily),
                    color = semantic.inflationRed,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            everydayItems.forEachIndexed { idx, item ->
                val futurePrice = InflationViewModel.safeLong(item.basePriceYen * cpiMultiplier)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "現在 ${formatYen(item.basePriceYen)}（${item.unit}）",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = formatYen(futurePrice),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (cpiMultiplier > 1.05) semantic.inflationRed else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (idx < everydayItems.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun LabSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = DisplayNumericFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(tag),
        )
    }
}
