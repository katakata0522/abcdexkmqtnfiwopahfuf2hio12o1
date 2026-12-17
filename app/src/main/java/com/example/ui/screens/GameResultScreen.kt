package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DeckRunEngine
import com.example.model.AchievementId
import com.example.model.DeckRunPhase
import com.example.model.DeckRunState
import com.example.model.EverydayItem
import com.example.model.InflationAppUiState
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.PurchasingPowerArcGauge
import com.example.ui.components.RankCelebrationHeroCard
import com.example.ui.components.ReceiptPaperSurface
import com.example.ui.components.TactileElevatedCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatMultiplier
import com.example.ui.components.formatYen
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import com.example.viewmodel.InflationViewModel
import kotlin.math.roundToLong

@Composable
fun GameResultScreen(
    state: InflationAppUiState,
    onReplaySame: () -> Unit,
    onChooseAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onChooseAnother() }

    val semantic = LocalSemanticColors.current
    val layout = LocalAdaptiveLayout.current
    val run = state.deckRun ?: return
    var resultTab by remember { mutableIntStateOf(0) } // Compact: 0 = コンボ記録・デッキ, 1 = 物価レポート

    val isVictory = run.runPhase == DeckRunPhase.VICTORY
    val rank = DeckRunEngine.computeDeckRunRank(run)

    val (rankTitle, rankColor, rankFeedback) = when (rank) {
        "S" -> Triple(
            "インフレ・ブレイカー極",
            semantic.valueGreen,
            "圧倒的なコンボ倍率で物価の波を完全粉砕！インフレを完全に味方につけました！",
        )
        "A" -> Triple(
            "敏腕コンボ・ストラテジスト",
            MaterialTheme.colorScheme.primary,
            "お守りと経済シナジーが見事に噛み合い、大ボスを堂々撃破しました！",
        )
        "B" -> Triple(
            "全Wave制覇クリア",
            semantic.goldAccent,
            "見事クリア！タンス預金をもっと圧縮して高倍率コンボを狙うとSランクに届きます。",
        )
        else -> Triple(
            "WAVE ${run.currentWave} で物価に圧倒された…",
            semantic.inflationRed,
            "現金カードが手札を圧迫していたかも？ショップで現金を圧縮し、役（コンボ）を揃えよう！",
        )
    }

    val stageLabel = if (isVictory) {
        "STAGE ${run.scenario.stageNumber} CLEAR ・ ${run.scenario.title}"
    } else {
        "STAGE ${run.scenario.stageNumber} ・ WAVE ${run.currentWave}/${run.totalWaves} 敗退"
    }

    val finalCpi = run.waveConfig.cpiMultiplier
    val tenThousandReal = (10_000.0 / finalCpi).roundToLong().coerceAtLeast(1L)

    if (layout.isMediumOrWider) {
        // Medium / Expanded: 2-Column Grand Finale Showcase
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1140.dp)
                    .padding(horizontal = layout.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(layout.paneSpacing),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        RankCelebrationHeroCard(
                            stageLabel = stageLabel,
                            rank = rank,
                            rankTitle = rankTitle,
                            rankColor = rankColor,
                            rankFeedback = rankFeedback,
                            gameScore = run.totalRunScore,
                            tacticalReads = run.totalCombosTriggered,
                            xpGained = state.lastRunXpGained,
                            level = state.playerProfile.level,
                            levelTitle = state.playerProfile.rankTitle,
                            character = run.character,
                            celebrate = isVictory,
                        )
                    }
                    if (state.newlyUnlockedBadgesInRun.isNotEmpty()) {
                        item { ResultBadgesCard(badges = state.newlyUnlockedBadgesInRun) }
                    }
                    item {
                        ResultActionButtons(
                            onReplaySame = onReplaySame,
                            onChooseAnother = onChooseAnother,
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1.08f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item { RunComboHighlightsCard(run = run) }
                    item { FinalDeckAndRelicsCard(run = run) }
                    item {
                        PurchasingPowerArcGauge(
                            tenThousandRealYen = tenThousandReal,
                            cpiMultiplier = finalCpi,
                        )
                    }
                    item {
                        ResultBeforeAfterPricesCard(
                            items = state.everydayItems,
                            cpiMultiplier = finalCpi,
                        )
                    }
                }
            }
        }
    } else {
        // Compact: Crisp single-column with 2-tab focus switcher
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
                item {
                    RankCelebrationHeroCard(
                        stageLabel = stageLabel,
                        rank = rank,
                        rankTitle = rankTitle,
                        rankColor = rankColor,
                        rankFeedback = rankFeedback,
                        gameScore = run.totalRunScore,
                        tacticalReads = run.totalCombosTriggered,
                        xpGained = state.lastRunXpGained,
                        level = state.playerProfile.level,
                        levelTitle = state.playerProfile.rankTitle,
                        character = run.character,
                        celebrate = isVictory,
                    )
                }

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = resultTab == 0,
                            onClick = { resultTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("result_tab_diagnosis"),
                        ) {
                            Text("コンボ記録・デッキ", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = resultTab == 1,
                            onClick = { resultTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("result_tab_data"),
                        ) {
                            Text("物価レシート比較", maxLines = 1)
                        }
                    }
                }

                if (resultTab == 0) {
                    item { RunComboHighlightsCard(run = run) }
                    if (state.newlyUnlockedBadgesInRun.isNotEmpty()) {
                        item { ResultBadgesCard(badges = state.newlyUnlockedBadgesInRun) }
                    }
                    item { FinalDeckAndRelicsCard(run = run) }
                } else {
                    item {
                        PurchasingPowerArcGauge(
                            tenThousandRealYen = tenThousandReal,
                            cpiMultiplier = finalCpi,
                        )
                    }
                    item {
                        ResultBeforeAfterPricesCard(
                            items = state.everydayItems,
                            cpiMultiplier = finalCpi,
                        )
                    }
                }

                item {
                    ResultActionButtons(
                        onReplaySame = onReplaySame,
                        onChooseAnother = onChooseAnother,
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun RunComboHighlightsCard(run: DeckRunState) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(
        accentBorder = semantic.goldAccent.copy(alpha = 0.55f),
        contentPadding = 16.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = semantic.goldAccent,
                )
                Text(
                    text = "このランのハイライト",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "最大単発コンボ",
                    value = "${run.bestSingleHandK}k",
                    sub = run.bestComboName,
                    color = semantic.goldAccent,
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "発動コンボ数",
                    value = "${run.totalCombosTriggered}回",
                    sub = "現金圧縮 ${run.cashCardsShredded}枚",
                    color = semantic.valueGreen,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "到達Wave",
                    value = "WAVE ${run.currentWave}/${run.totalWaves}",
                    sub = "最終物価 ${formatMultiplier(run.waveConfig.cpiMultiplier)}",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "永続ベース給与",
                    value = "+${run.permanentSalaryBonusK}k",
                    sub = "スキル成長の積み上げ",
                    color = semantic.valueGreen,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FinalDeckAndRelicsCard(run: DeckRunState) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(contentPadding = 16.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Style,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "最終デッキ（${run.deck.size}枚）＆お守り（${run.relics.size}個）",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (run.relics.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    run.relics.forEach { relic ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(semantic.goldContainer.copy(alpha = 0.45f))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = semantic.goldAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(relic.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(relic.shortEffect, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }

            // Show top 6 highest-power cards in final deck
            val topCards = remember(run.deck, run.waveConfig.cpiMultiplier, run.permanentSalaryBonusK) {
                run.deck.sortedByDescending {
                    it.effectivePowerK(run.waveConfig.cpiMultiplier, run.permanentSalaryBonusK)
                }.take(6)
            }
            topCards.forEach { card ->
                val accent = categoryAccentColor(card.def.category)
                val eff = card.effectivePowerK(run.waveConfig.cpiMultiplier, run.permanentSalaryBonusK)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = categoryIcon(card.def.category),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = card.def.name,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "+${eff}k",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = DisplayNumericFamily),
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultBadgesCard(badges: List<AchievementId>) {
    val semantic = LocalSemanticColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(semantic.goldContainer)
            .border(1.5.dp, semantic.goldAccent, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "新規獲得バッジ",
                tint = semantic.goldAccent,
            )
            Text(
                text = "新しい実績バッジを解除しました！",
                style = MaterialTheme.typography.titleSmall,
                color = semantic.onGoldContainer,
            )
        }
        badges.forEach { badge ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = badge.title,
                    tint = semantic.goldAccent,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = badge.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultBeforeAfterPricesCard(
    items: List<EverydayItem>,
    cpiMultiplier: Double,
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
                    text = "最終Wave 物価ビフォー・アフター",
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
            items.take(5).forEach { item ->
                val inflated = InflationViewModel.safeLong(item.basePriceYen * cpiMultiplier)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${formatYen(item.basePriceYen)} → ${formatYen(inflated)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayNumericFamily),
                        color = semantic.inflationRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultActionButtons(
    onReplaySame: () -> Unit,
    onChooseAnother: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onReplaySame,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("result_replay_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(
                imageVector = Icons.Filled.Replay,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("もう1周！最強コンボを更新する")
        }
        OutlinedButton(
            onClick = onChooseAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("result_choose_scenario_button"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("ステージ選択へ戻る")
        }
    }
}

@Composable
private fun ResultMetricTile(
    label: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = DisplayNumericFamily),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
