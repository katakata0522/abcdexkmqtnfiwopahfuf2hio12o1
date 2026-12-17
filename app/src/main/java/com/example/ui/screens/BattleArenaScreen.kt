package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeckRunEngine
import com.example.model.CharacterId
import com.example.model.DeckRunState
import com.example.model.EconomicRelic
import com.example.model.EverydayItem
import com.example.ui.components.ComboCheatSheetPanel
import com.example.ui.components.DeckInspectorDialog
import com.example.ui.components.HeatAuraCanvas
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.ReceiptComparisonCard
import com.example.ui.components.ReceiptPaperSurface
import com.example.ui.components.RelicDetailDialog
import com.example.ui.components.RelicRibbonRow
import com.example.ui.components.TactileDeckCard
import com.example.ui.components.formatMultiplier
import com.example.ui.components.formatYen
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import com.example.viewmodel.InflationViewModel
import kotlin.math.roundToInt

@Composable
fun BattleArenaScreen(
    run: DeckRunState,
    everydayItems: List<EverydayItem>,
    onToggleCard: (Int) -> Unit,
    onPlaySelected: () -> Unit,
    onSkipCascade: () -> Unit,
    onDiscardSelected: () -> Unit,
    onRestartScenario: () -> Unit,
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val haptic = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }
    var showComboDialog by remember { mutableStateOf(false) }
    var showDeckDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var inspectingRelic by remember { mutableStateOf<EconomicRelic?>(null) }

    val requestExit = {
        if (run.currentWave > 1 || run.accumulatedScoreK > 0) {
            showExitConfirm = true
        } else {
            onExitToLobby()
        }
    }
    BackHandler(onBack = requestExit)

    val activeStep = if (run.isAnimatingPlay && run.activeCascadeIndex in run.activeCascadeSteps.indices) {
        run.activeCascadeSteps[run.activeCascadeIndex]
    } else {
        null
    }

    val triggeredIds = remember(run.previewEval) {
        run.previewEval?.triggeredCombos?.map { it.id }?.toSet() ?: emptySet()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 1. Pinned Slim Battle Top HUD
        BattleTopHud(
            run = run,
            showComboButton = !layout.isExpanded,
            onBackClick = requestExit,
            onOpenCombos = { showComboDialog = true },
            onOpenDeck = { showDeckDialog = true },
            onOpenHelp = { showHelpDialog = true },
        )

        val mainBattlePane: @Composable (Modifier) -> Unit = { paneMod ->
            Column(modifier = paneMod) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = layout.horizontalPadding,
                            vertical = if (layout.isCompact) 6.dp else 10.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 8.dp else 10.dp),
                ) {
                    // 2. Boss & Quota Receipt Board
                    BossQuotaReceiptBoard(run = run, isCompact = layout.isCompact)

                    // 3. Centerpiece: Live Multiplier & Cascade Fireworks Stage
                    ComboFireworksStage(
                        run = run,
                        activeStep = activeStep,
                        onSkipCascade = onSkipCascade,
                    )

                    // 4. Relic Ribbon (4 Slots)
                    RelicRibbonRow(
                        relics = run.relics,
                        activeRelicId = activeStep?.sourceRelicId,
                        onInspectRelic = { inspectingRelic = it },
                    )

                    // 5. Tactile Hand Tray
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "手札（1〜${DeckRunEngine.MAX_PLAY_CARDS}枚タップで選択）",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "山札 ${run.drawPile.size}枚 / 捨札 ${run.discardPile.size}枚",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        val cardWidth = if (layout.isMediumOrWider) 128.dp else 116.dp
                        val cardHeight = if (layout.isMediumOrWider) 174.dp else 160.dp

                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("battle_hand_row"),
                            contentPadding = PaddingValues(top = 14.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(run.hand, key = { it.instanceId }) { card ->
                                val orderIdx = run.selectedInstanceIds.indexOf(card.instanceId)
                                val selectionOrder = if (orderIdx >= 0) orderIdx + 1 else null
                                TactileDeckCard(
                                    card = card,
                                    cpiMultiplier = run.waveConfig.cpiMultiplier,
                                    permanentSalaryBonusK = run.permanentSalaryBonusK,
                                    selectionOrder = selectionOrder,
                                    isFiringNow = activeStep?.sourceCardInstanceId == card.instanceId,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleCard(card.instanceId)
                                    },
                                    cardWidth = cardWidth,
                                    cardHeight = cardHeight,
                                )
                            }
                        }
                    }
                }

                // 6. Pinned Bottom Battle Action Dock
                BattleActionDock(
                    run = run,
                    onDiscard = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDiscardSelected()
                    },
                    onPlay = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPlaySelected()
                    },
                    onSkipCascade = onSkipCascade,
                )
            }
        }

        if (layout.isExpanded) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1260.dp),
                ) {
                    mainBattlePane(
                        Modifier
                            .weight(1.32f)
                            .fillMaxHeight(),
                    )
                    VerticalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.76f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            ComboCheatSheetPanel(triggeredComboIds = triggeredIds)
                        }
                        item {
                            ReceiptComparisonCard(
                                year = run.currentWave,
                                items = everydayItems,
                                cpiMultiplier = run.waveConfig.cpiMultiplier,
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                mainBattlePane(
                    Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                )
            }
        }
    }

    if (showComboDialog) {
        AlertDialog(
            onDismissRequest = { showComboDialog = false },
            title = { Text("経済シナジー役（コンボ早見表）") },
            text = {
                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ComboCheatSheetPanel(triggeredComboIds = triggeredIds)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showComboDialog = false },
                    modifier = Modifier.testTag("combo_guide_close_button"),
                ) { Text("閉じる") }
            },
        )
    }

    if (showDeckDialog) {
        DeckInspectorDialog(
            deck = run.deck,
            cpiMultiplier = run.waveConfig.cpiMultiplier,
            permanentSalaryBonusK = run.permanentSalaryBonusK,
            onDismiss = { showDeckDialog = false },
        )
    }

    if (showHelpDialog) {
        HowToPlayDialog(onDismiss = { showHelpDialog = false })
    }

    inspectingRelic?.let { relic ->
        RelicDetailDialog(relic = relic, onDismiss = { inspectingRelic = null })
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("挑戦を中断しますか？") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "現在 WAVE ${run.currentWave}/${run.totalWaves} です。最初からやり直すこともできます。",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(
                        onClick = {
                            showExitConfirm = false
                            onRestartScenario()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("restart_same_scenario_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WAVE 1 からやり直す")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitToLobby()
                    },
                    modifier = Modifier.testTag("confirm_exit_game_button"),
                ) { Text("ステージ選択へ") }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("バトルを続ける") }
            },
        )
    }
}

@Composable
private fun BattleTopHud(
    run: DeckRunState,
    showComboButton: Boolean,
    onBackClick: () -> Unit,
    onOpenCombos: () -> Unit,
    onOpenDeck: () -> Unit,
    onOpenHelp: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val isBoss = run.waveConfig.weather.isBoss

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = semantic.heroBannerBg,
        shadowElevation = 4.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            HeatAuraCanvas(
                heatLevel = run.cpiHeatLevel,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1260.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("game_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WAVE ${run.currentWave}/${run.totalWaves}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DisplayNumericFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isBoss) Color(0xFFFF8570) else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "物価 ${formatMultiplier(run.waveConfig.cpiMultiplier)} ・ ${run.character.name.substringBefore("（")}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                            color = Color(0xFFD5E1F5),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Coins pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF233557))
                            .border(1.dp, Color(0xFFF2B84B).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "コイン",
                            tint = Color(0xFFF2B84B),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${run.coins}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = DisplayNumericFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color(0xFFF2B84B),
                        )
                    }

                    if (showComboButton) {
                        IconButton(
                            onClick = onOpenCombos,
                            modifier = Modifier.testTag("battle_combos_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "コンボ役一覧",
                                tint = Color(0xFF5AD4B5),
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenDeck,
                        modifier = Modifier.testTag("battle_deck_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = "山札・デッキ確認",
                            tint = Color(0xFFDCE5F5),
                        )
                    }

                    IconButton(
                        onClick = onOpenHelp,
                        modifier = Modifier.testTag("game_help_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "あそび方",
                            tint = Color(0xFFB3C3DE),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BossQuotaReceiptBoard(
    run: DeckRunState,
    isCompact: Boolean = false,
) {
    val semantic = LocalSemanticColors.current
    val weather = run.waveConfig.weather
    val animatedAcc by animateIntAsState(
        targetValue = run.accumulatedScoreK,
        animationSpec = spring(stiffness = 260f),
        label = "quota_acc",
    )
    val progress by animateFloatAsState(
        targetValue = run.quotaProgressFraction,
        animationSpec = spring(stiffness = 220f),
        label = "quota_bar",
    )
    val onigiriNow = InflationViewModel.safeLong(150.0 * run.waveConfig.cpiMultiplier)

    ReceiptPaperSurface(verticalPadding = if (isCompact) 13.dp else 18.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp),
        ) {
            // Weather / Boss Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (weather.isBoss) semantic.inflationContainer
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (weather.isBoss) Icons.Filled.WarningAmber else Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (weather.isBoss) semantic.inflationRed else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = weather.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (weather.isBoss) semantic.onInflationContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = weather.ruleSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Quota Target & Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "物価ノルマ（このWaveの生活防衛ライン）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${animatedAcc}k",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = DisplayNumericFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (run.accumulatedScoreK >= run.waveConfig.quotaK) semantic.valueGreen else MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "/ ${run.waveConfig.quotaK}k",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DisplayNumericFamily),
                            color = semantic.inflationRed,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "おにぎり時価",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatYen(onigiriNow),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (run.waveConfig.cpiMultiplier > 1.1) semantic.inflationRed else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(semantic.valueGreen, semantic.goldAccent),
                            ),
                        ),
                )
            }

            // Remaining Hands & Discards Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusCounterPill(
                        label = "残り手数",
                        value = "${run.handsRemaining}",
                        accent = if (run.handsRemaining <= 1) semantic.inflationRed else MaterialTheme.colorScheme.primary,
                    )
                    val freeReady = run.character.id == CharacterId.FREELANCE_CREATOR && !run.freeDiscardUsedThisWave
                    StatusCounterPill(
                        label = if (freeReady) "無料引き直し有" else "引き直し",
                        value = "${run.discardsRemaining}",
                        accent = semantic.goldAccent,
                    )
                }
                if (run.nextHandBonusPct > 0 || run.waveBonusMult > 0.01) {
                    Text(
                        text = buildString {
                            if (run.nextHandBonusPct > 0) append("次手+${run.nextHandBonusPct}% ")
                            if (run.waveBonusMult > 0.01) append("波+${DeckRunEngine.formatMult(run.waveBonusMult)}x")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.valueGreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCounterPill(
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = DisplayNumericFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = accent,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComboFireworksStage(
    run: DeckRunState,
    activeStep: com.example.model.CascadeStep?,
    onSkipCascade: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val preview = run.previewEval

    val targetPower = activeStep?.runningPowerK ?: preview?.finalPowerK ?: 0
    val targetMult = (activeStep?.runningMult ?: preview?.finalMult ?: (1.0 + run.waveBonusMult)).toFloat()
    val targetTotal = if (activeStep != null) {
        (activeStep.runningPowerK * activeStep.runningMult).roundToInt()
    } else {
        preview?.totalScoreK ?: 0
    }

    val animPower by animateIntAsState(
        targetValue = targetPower,
        animationSpec = spring(stiffness = 380f),
        label = "stage_power",
    )
    val animMult by animateFloatAsState(
        targetValue = targetMult,
        animationSpec = spring(stiffness = 380f),
        label = "stage_mult",
    )
    val animTotal by animateIntAsState(
        targetValue = targetTotal,
        animationSpec = spring(stiffness = 320f),
        label = "stage_total",
    )

    val willBreakQuota = !run.isAnimatingPlay && preview != null &&
        (run.accumulatedScoreK + preview.totalScoreK >= run.waveConfig.quotaK)

    val stageBorder = when {
        activeStep?.isCrit == true || willBreakQuota -> Brush.horizontalGradient(listOf(Color(0xFFFFD86B), Color(0xFF5AD4B5)))
        preview != null -> Brush.horizontalGradient(listOf(Color(0xFF5AD4B5).copy(alpha = 0.7f), Color(0xFFF2B84B).copy(alpha = 0.7f)))
        else -> Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.08f)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(semantic.heroBannerBg)
            .border(width = if (willBreakQuota || activeStep?.isCrit == true) 2.dp else 1.dp, brush = stageBorder, shape = MaterialTheme.shapes.large)
            .clickable(enabled = run.isAnimatingPlay, onClick = onSkipCascade)
            .testTag("combo_fireworks_stage"),
    ) {
        HeatAuraCanvas(
            heatLevel = run.cpiHeatLevel,
            modifier = Modifier.matchParentSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top callout: either active Cascade Step OR Triggered Combo Chips OR Hint
            AnimatedContent(
                targetState = activeStep,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() },
                label = "cascade_callout",
            ) { step ->
                if (step != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (step.isComboBanner || step.isCrit) Color(0xFFF2B84B).copy(alpha = 0.25f)
                                else Color(0xFF23375C),
                            )
                            .border(
                                1.dp,
                                if (step.isComboBanner || step.isCrit) Color(0xFFF2B84B) else Color(0xFF5AD4B5),
                                RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFF2B84B),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${step.label}  ${step.deltaText}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else if (preview != null && preview.triggeredCombos.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        preview.triggeredCombos.forEach { combo ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF5AD4B5).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFF5AD4B5).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFF2B84B),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${combo.id.title} (${combo.id.rewardText})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (preview == null) {
                            "下のカードを選んでコンボを組もう！（最大3枚）"
                        } else {
                            "組み合わせ次第で経済シナジー役が爆発！"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFB7C7E3),
                    )
                }
            }

            // Iconic Equation: [ Power ] × [ Mult ] = [ Total ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EquationBox(
                    label = "基礎パワー",
                    value = "${animPower}k",
                    bg = Color(0xFF1F3864),
                    accent = Color(0xFF7CB8FF),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "×",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DisplayNumericFamily),
                    color = Color(0xFFF2B84B),
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                EquationBox(
                    label = "コンボ倍率",
                    value = "${DeckRunEngine.formatMult(animMult.toDouble())}x",
                    bg = Color(0xFF3E1F28),
                    accent = Color(0xFFFF8A75),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "=",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = DisplayNumericFamily),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                EquationBox(
                    label = if (willBreakQuota) "突破確定!!" else "予想パワー",
                    value = "${animTotal}k",
                    bg = if (willBreakQuota) Color(0xFF154738) else Color(0xFF282414),
                    accent = if (willBreakQuota) Color(0xFF5AD4B5) else Color(0xFFF2B84B),
                    modifier = Modifier.weight(1.1f),
                )
            }

            AnimatedVisibility(visible = run.isAnimatingPlay) {
                Text(
                    text = "タップで演出スキップ ›",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9EB2D4),
                )
            }
        }
    }
}

@Composable
private fun EquationBox(
    label: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent.copy(alpha = 0.9f),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = DisplayNumericFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BattleActionDock(
    run: DeckRunState,
    onDiscard: () -> Unit,
    onPlay: () -> Unit,
    onSkipCascade: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val selectedCount = run.selectedInstanceIds.size
    val freeDiscardAvailable = run.character.id == CharacterId.FREELANCE_CREATOR && !run.freeDiscardUsedThisWave
    val canDiscard = !run.isAnimatingPlay && selectedCount > 0 && (freeDiscardAvailable || run.discardsRemaining > 0)
    val canPlay = !run.isAnimatingPlay && selectedCount > 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onDiscard,
                enabled = canDiscard,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(52.dp)
                    .testTag("battle_discard_button"),
            ) {
                Text(
                    text = if (freeDiscardAvailable) "無料引き直し" else "引き直し(${run.discardsRemaining})",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = { if (run.isAnimatingPlay) onSkipCascade() else onPlay() },
                enabled = canPlay || run.isAnimatingPlay,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (run.previewEval != null && run.accumulatedScoreK + run.previewEval.totalScoreK >= run.waveConfig.quotaK) {
                        semantic.valueGreen
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                ),
                modifier = Modifier
                    .weight(1.35f)
                    .height(52.dp)
                    .testTag("battle_play_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        run.isAnimatingPlay -> "発動中… (スキップ)"
                        selectedCount == 0 -> "カードを選んで発動"
                        else -> "コンボ発動！（${selectedCount}枚）"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
