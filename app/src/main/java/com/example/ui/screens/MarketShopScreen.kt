package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import com.example.model.CardCategory
import com.example.model.CardRarity
import com.example.model.DeckRunState
import com.example.model.EconomicRelic
import com.example.model.RelicId
import com.example.model.ShopOfferCard
import com.example.model.ShopOfferRelic
import com.example.ui.components.CardPreviewRow
import com.example.ui.components.ComboCheatSheetPanel
import com.example.ui.components.DeckInspectorDialog
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.RelicDetailDialog
import com.example.ui.components.RelicRibbonRow
import com.example.ui.components.TactileElevatedCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatMultiplier
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun MarketShopScreen(
    run: DeckRunState,
    onBuyCard: (Int) -> Unit,
    onBuyRelic: (Int) -> Unit,
    onSellRelic: (RelicId) -> Unit,
    onRerollShop: () -> Unit,
    onShredCard: (Int) -> Unit,
    onAdvanceNextWave: () -> Unit,
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val haptic = LocalHapticFeedback.current
    var showShredPicker by remember { mutableStateOf(false) }
    var showDeckDialog by remember { mutableStateOf(false) }
    var showCombosDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var inspectingRelic by remember { mutableStateOf<EconomicRelic?>(null) }

    BackHandler { showExitConfirm = true }

    Column(modifier = modifier.fillMaxSize()) {
        // 1. Celebratory Shop Header with Deck/Combo/Exit access
        ShopHeaderBar(
            run = run,
            onOpenExit = { showExitConfirm = true },
            onOpenCombos = { showCombosDialog = true },
            onOpenDeck = { showDeckDialog = true },
        )

        // 2. Responsive Shop Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (layout.isMediumOrWider) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1140.dp)
                        .padding(horizontal = layout.horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(layout.paneSpacing),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item { NextWaveForecastBanner(run = run) }
                        item {
                            ShopCardsShelf(
                                run = run,
                                onBuyCard = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onBuyCard(it)
                                },
                                onReroll = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRerollShop()
                                },
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            ShopRelicsShelf(
                                run = run,
                                onBuyRelic = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onBuyRelic(it)
                                },
                                onInspectOwnedRelic = { inspectingRelic = it },
                            )
                        }
                        item {
                            CashShredderCard(
                                run = run,
                                onOpenPicker = { showShredPicker = true },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item { NextWaveForecastBanner(run = run) }
                    item {
                        ShopCardsShelf(
                            run = run,
                            onBuyCard = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBuyCard(it)
                            },
                            onReroll = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRerollShop()
                            },
                        )
                    }
                    item {
                        ShopRelicsShelf(
                            run = run,
                            onBuyRelic = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBuyRelic(it)
                            },
                            onInspectOwnedRelic = { inspectingRelic = it },
                        )
                    }
                    item {
                        CashShredderCard(
                            run = run,
                            onOpenPicker = { showShredPicker = true },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(6.dp)) }
                }
            }
        }

        // 3. Pinned Next Wave CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.horizontalPadding, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                val nextNum = run.currentWave + 1
                val nextIsBoss = run.nextWaveConfig?.weather?.isBoss == true
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAdvanceNextWave()
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nextIsBoss) LocalSemanticColors.current.inflationRed else MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .height(54.dp)
                        .testTag("shop_next_wave_button"),
                ) {
                    Text(
                        text = if (nextIsBoss) "ボス戦 WAVE $nextNum へ出撃！" else "WAVE $nextNum へ進む",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }

    if (showShredPicker) {
        ShredCardPickerDialog(
            run = run,
            onSelectShred = { instanceId ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onShredCard(instanceId)
                showShredPicker = false
            },
            onDismiss = { showShredPicker = false },
        )
    }

    if (showDeckDialog) {
        DeckInspectorDialog(
            deck = run.deck,
            cpiMultiplier = run.nextWaveConfig?.cpiMultiplier ?: run.waveConfig.cpiMultiplier,
            permanentSalaryBonusK = run.permanentSalaryBonusK,
            onDismiss = { showDeckDialog = false },
        )
    }

    if (showCombosDialog) {
        AlertDialog(
            onDismissRequest = { showCombosDialog = false },
            title = { Text("経済シナジー役（全6種）") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    ComboCheatSheetPanel(triggeredComboIds = emptySet())
                }
            },
            confirmButton = {
                Button(onClick = { showCombosDialog = false }) {
                    Text("閉じる")
                }
            },
        )
    }

    inspectingRelic?.let { relic ->
        val refund = (relic.shopCost / 2).coerceAtLeast(2)
        RelicDetailDialog(
            relic = relic,
            onDismiss = { inspectingRelic = null },
            sellRefundCoins = refund,
            onSellRelic = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSellRelic(relic.id)
                inspectingRelic = null
            },
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("ステージ選択へ戻りますか？") },
            text = { Text("現在ショップ画面（WAVE ${run.currentWave} 突破後）です。戻るとこのランの進行はリセットされます。") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitToLobby()
                    },
                    modifier = Modifier.testTag("shop_confirm_exit_button"),
                ) {
                    Text("ステージ選択へ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("買い物を続ける")
                }
            },
        )
    }
}

@Composable
private fun ShopHeaderBar(
    run: DeckRunState,
    onOpenExit: () -> Unit,
    onOpenCombos: () -> Unit,
    onOpenDeck: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = semantic.heroBannerBg,
        shadowElevation = 4.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1140.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = onOpenExit,
                        modifier = Modifier.testTag("shop_exit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WAVE ${run.currentWave} 突破！ショップ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        run.lastWaveRewardSummary?.let { summary ->
                            Text(
                                text = "報酬：$summary",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF2B84B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF233557))
                            .border(1.5.dp, Color(0xFFF2B84B), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "所持コイン",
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

                    IconButton(
                        onClick = onOpenCombos,
                        modifier = Modifier.testTag("shop_combos_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "コンボ役一覧",
                            tint = Color(0xFF5AD4B5),
                        )
                    }

                    IconButton(
                        onClick = onOpenDeck,
                        modifier = Modifier.testTag("shop_deck_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = "現在のデッキ確認",
                            tint = Color(0xFFDCE5F5),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextWaveForecastBanner(run: DeckRunState) {
    val next = run.nextWaveConfig ?: return
    val semantic = LocalSemanticColors.current
    val isBoss = next.weather.isBoss

    TactileElevatedCard(
        accentBorder = if (isBoss) semantic.inflationRed else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isBoss) Icons.Filled.WarningAmber else Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = if (isBoss) semantic.inflationRed else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "次戦予告 WAVE ${next.waveNumber}：${next.weather.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isBoss) semantic.inflationRed else MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "物価 ${formatMultiplier(next.cpiMultiplier)} ／ ノルマ ${next.quotaK}k ／ ${next.weather.ruleSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ShopCardsShelf(
    run: DeckRunState,
    onBuyCard: (Int) -> Unit,
    onReroll: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(contentPadding = 14.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "新カード獲得（デッキ強化）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "コンボ役を狙える資産やスキルを加えよう（現在${run.deck.size}枚）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = onReroll,
                    enabled = run.coins >= run.rerollCost,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("shop_reroll_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("更新", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    Spacer(modifier = Modifier.width(4.dp))
                    CoinPriceLabel(
                        amount = run.rerollCost,
                        tint = if (run.coins >= run.rerollCost) semantic.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            run.shopCards.forEach { offer ->
                ShopCardRow(
                    offer = offer,
                    cpiMultiplier = run.nextWaveConfig?.cpiMultiplier ?: run.waveConfig.cpiMultiplier,
                    canAfford = run.coins >= offer.cost,
                    onBuy = { onBuyCard(offer.offerId) },
                )
            }
        }
    }
}

@Composable
private fun ShopCardRow(
    offer: ShopOfferCard,
    cpiMultiplier: Double,
    canAfford: Boolean,
    onBuy: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val enabled = !offer.purchased && canAfford

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (offer.purchased) 0.5f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (offer.cardDef.rarity == CardRarity.EPIC) semantic.goldAccent.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CardPreviewRow(
            def = offer.cardDef,
            cpiMultiplier = cpiMultiplier,
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onBuy,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("shop_buy_card_${offer.offerId}"),
        ) {
            if (offer.purchased) {
                Text(
                    text = "済",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            } else {
                CoinPriceLabel(amount = offer.cost, tint = Color(0xFFF2B84B))
            }
        }
    }
}

@Composable
private fun ShopRelicsShelf(
    run: DeckRunState,
    onBuyRelic: (Int) -> Unit,
    onInspectOwnedRelic: (EconomicRelic) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val slotsFull = run.relics.size >= DeckRunEngine.MAX_RELIC_SLOTS

    TactileElevatedCard(
        accentBorder = semantic.goldAccent.copy(alpha = 0.55f),
        contentPadding = 14.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = semantic.goldAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "経済お守り（永続レリック）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "${run.relics.size}/${DeckRunEngine.MAX_RELIC_SLOTS}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DisplayNumericFamily),
                    color = semantic.goldAccent,
                )
            }

            if (run.relics.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "装備中（タップで詳細・売却して入れ替え可能）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    RelicRibbonRow(
                        relics = run.relics,
                        activeRelicId = null,
                        onInspectRelic = onInspectOwnedRelic,
                    )
                }
            }

            if (run.shopRelics.isEmpty()) {
                Text(
                    text = "現在入荷中のお守りはありません。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                run.shopRelics.forEach { offer ->
                    ShopRelicRow(
                        offer = offer,
                        canBuy = !offer.purchased && !slotsFull && run.coins >= offer.cost,
                        slotsFull = slotsFull,
                        onBuy = { onBuyRelic(offer.offerId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopRelicRow(
    offer: ShopOfferRelic,
    canBuy: Boolean,
    slotsFull: Boolean,
    onBuy: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (offer.purchased) 0.5f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(semantic.goldContainer.copy(alpha = 0.45f))
            .border(1.dp, semantic.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = offer.relic.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = offer.relic.shortEffect,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = offer.relic.economicMeaning,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(
            onClick = onBuy,
            enabled = canBuy,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = semantic.goldAccent, contentColor = Color.White),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("shop_buy_relic_${offer.offerId}"),
        ) {
            when {
                offer.purchased -> Text(
                    text = "装備済",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                slotsFull -> Text(
                    text = "満枠",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                else -> CoinPriceLabel(amount = offer.cost, tint = Color.White)
            }
        }
    }
}

@Composable
private fun CashShredderCard(
    run: DeckRunState,
    onOpenPicker: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val cashCount = run.deck.count { it.def.category == CardCategory.CASH }
    val canShred = !run.shredUsedInShop && run.coins >= run.shredCost && run.deck.size > DeckRunEngine.MIN_DECK_SIZE

    TactileElevatedCard(
        accentBorder = if (cashCount > 0 && canShred) semantic.inflationRed.copy(alpha = 0.55f) else null,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(semantic.inflationContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = semantic.inflationRed,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "タンス預金シュレッダー（デッキ圧縮）",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (run.shredUsedInShop) {
                        "このショップでの圧縮は完了しました！"
                    } else {
                        "目減りする現金カード(残${cashCount}枚)を削除してコンボ率UP！"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(
                onClick = onOpenPicker,
                enabled = canShred,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("shop_shred_button"),
            ) {
                if (run.shredUsedInShop) {
                    Text(
                        text = "済",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                } else {
                    CoinPriceLabel(
                        amount = run.shredCost,
                        tint = if (canShred) semantic.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinPriceLabel(
    amount: Int,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.MonetizationOn,
            contentDescription = "コイン",
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "$amount",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = DisplayNumericFamily),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun ShredCardPickerDialog(
    run: DeckRunState,
    onSelectShred: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val sortedDeck = remember(run.deck) {
        run.deck.sortedWith(compareBy<com.example.model.CardInstance> { it.def.category != CardCategory.CASH }.thenBy { it.def.category.ordinal })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("デッキから削除するカードを選択") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "※物価高で溶ける「タンス預金・普通預金」を消すと、強いコンボが毎ターン揃いやすくなります！",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.inflationRed,
                )
                sortedDeck.forEach { card ->
                    val accent = categoryAccentColor(card.def.category)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .clickable { onSelectShred(card.instanceId) }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("shred_pick_${card.instanceId}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(card.def.category),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.def.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = card.def.shortRule,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "削除",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = semantic.inflationRed,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        },
    )
}
