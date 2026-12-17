package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DeckContentCatalog
import com.example.data.DeckRunEngine
import com.example.model.CardCategory
import com.example.model.CardInstance
import com.example.model.CardRarity
import com.example.model.ComboId
import com.example.model.DeckCardDef
import com.example.model.EconomicRelic
import com.example.model.RelicId
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@Composable
fun categoryAccentColor(category: CardCategory): Color {
    val semantic = LocalSemanticColors.current
    return when (category) {
        CardCategory.CASH -> Color(0xFF6B778D)
        CardCategory.STOCK -> semantic.valueGreen
        CardCategory.REAL_GOLD -> semantic.goldAccent
        CardCategory.SKILL -> MaterialTheme.colorScheme.primary
        CardCategory.FINANCE -> semantic.inflationRed
    }
}

fun categoryIcon(category: CardCategory): ImageVector = when (category) {
    CardCategory.CASH -> Icons.Filled.Payments
    CardCategory.STOCK -> Icons.AutoMirrored.Filled.TrendingUp
    CardCategory.REAL_GOLD -> Icons.Filled.Diamond
    CardCategory.SKILL -> Icons.Filled.School
    CardCategory.FINANCE -> Icons.Filled.AccountBalance
}

@Composable
fun TactileDeckCard(
    card: CardInstance,
    cpiMultiplier: Double,
    permanentSalaryBonusK: Int,
    selectionOrder: Int?,
    isFiringNow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 122.dp,
    cardHeight: Dp = 166.dp,
) {
    val semantic = LocalSemanticColors.current
    val isDark = isSystemInDarkTheme()
    val isSelected = selectionOrder != null
    val melted = card.isMelted(cpiMultiplier)
    val accent = if (melted) semantic.inflationRed else categoryAccentColor(card.def.category)
    val effectivePower = card.effectivePowerK(cpiMultiplier, permanentSalaryBonusK)
    val rawPower = card.def.basePowerK + card.bonusPowerK

    val liftOffsetY by animateDpAsState(
        targetValue = when {
            isFiringNow -> (-18).dp
            isSelected -> (-12).dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "card_lift",
    )
    val popScale by animateFloatAsState(
        targetValue = when {
            isFiringNow -> 1.09f
            isSelected -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "card_scale",
    )

    val cardBgTop = when {
        isFiringNow -> if (isDark) Color(0xFF2B2414) else Color(0xFFFFF8E6)
        melted -> if (isDark) Color(0xFF261717) else Color(0xFFFFF4F2)
        else -> MaterialTheme.colorScheme.surface
    }
    val cardBgBottom = when {
        isFiringNow -> if (isDark) Color(0xFF1F190E) else Color(0xFFFFEECC)
        melted -> if (isDark) Color(0xFF1C1212) else Color(0xFFFCE8E3)
        else -> if (isDark) Color(0xFF131B2A) else Color(0xFFF7F4EC)
    }

    val borderBrush = when {
        isFiringNow -> Brush.verticalGradient(listOf(Color(0xFFFFD86B), semantic.goldAccent))
        isSelected -> Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.7f)))
        card.def.rarity == CardRarity.EPIC -> Brush.verticalGradient(listOf(Color(0xFFF2B84B), Color(0xFFB87BFF)))
        card.def.rarity == CardRarity.RARE -> Brush.verticalGradient(listOf(accent.copy(alpha = 0.75f), accent.copy(alpha = 0.35f)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isDark) 0.18f else 0.9f), MaterialTheme.colorScheme.outlineVariant))
    }

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .offset(y = liftOffsetY)
            .scale(popScale)
            .width(cardWidth)
            .height(cardHeight)
            .shadow(
                elevation = if (isFiringNow) 12.dp else if (isSelected) 8.dp else 3.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.35f),
                spotColor = accent.copy(alpha = 0.45f),
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(cardBgTop, cardBgBottom)))
            .border(
                width = if (isFiringNow || isSelected) 2.2.dp else 1.2.dp,
                brush = borderBrush,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .testTag("deck_card_${card.instanceId}"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Top Category Stripe
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = if (isDark) 0.32f else 0.16f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = if (melted) Icons.Filled.LocalFireDepartment else categoryIcon(card.def.category),
                        contentDescription = card.def.category.label,
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (melted) "溶解中" else card.def.category.shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                    )
                }
                if (selectionOrder != null) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$selectionOrder",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else if (card.def.rarity != CardRarity.COMMON) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = card.def.rarity.label,
                        tint = if (card.def.rarity == CardRarity.EPIC) semantic.goldAccent else accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            // Card Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = card.def.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                // Power & Multiplier Pills
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (melted) {
                            Text(
                                text = "${rawPower}k",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = DisplayNumericFamily,
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "+${effectivePower}k",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DisplayNumericFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (melted) semantic.inflationRed else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }

                    val multTag = buildString {
                        if (card.def.addMult > 0.01) append("+${DeckRunEngine.formatMult(card.def.addMult)}x")
                        if (card.def.multFactor > 1.01) {
                            if (isNotEmpty()) append(" ")
                            append("×${DeckRunEngine.formatMult(card.def.multFactor)}")
                        }
                    }
                    if (multTag.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (card.def.multFactor > 1.01) semantic.goldContainer
                                    else accent.copy(alpha = 0.14f),
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = multTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = DisplayNumericFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (card.def.multFactor > 1.01) semantic.onGoldContainer else accent,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Text(
                    text = if (melted) {
                        val lostPct = ((1.0 - (effectivePower.toDouble() / rawPower.coerceAtLeast(1))) * 100.0).roundToInt().coerceIn(1, 95)
                        "物価高で-${lostPct}%目減り！"
                    } else {
                        card.def.shortRule
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (melted) semantic.inflationRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun RelicRibbonRow(
    relics: List<EconomicRelic>,
    activeRelicId: RelicId?,
    onInspectRelic: (EconomicRelic) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (slot in 0 until DeckRunEngine.MAX_RELIC_SLOTS) {
            val relic = relics.getOrNull(slot)
            val isFiring = relic != null && relic.id == activeRelicId
            val scale by animateFloatAsState(
                targetValue = if (isFiring) 1.09f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "relic_pop",
            )
            if (relic != null) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isFiring) semantic.goldAccent.copy(alpha = 0.28f)
                            else semantic.goldContainer.copy(alpha = 0.72f),
                        )
                        .border(
                            width = if (isFiring) 2.dp else 1.dp,
                            color = if (isFiring) semantic.goldAccent else semantic.goldAccent.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { onInspectRelic(relic) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("relic_slot_$slot"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = relic.name,
                        tint = semantic.goldAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = relic.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.onGoldContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "お守り枠",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun ComboCheatSheetPanel(
    triggeredComboIds: Set<ComboId>,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(
        modifier = modifier,
        contentPadding = 14.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = semantic.goldAccent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "経済シナジー役（コンボ表）",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            DeckContentCatalog.allComboGuides.forEach { combo ->
                val active = combo in triggeredComboIds
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) semantic.valueContainer.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) semantic.valueGreen else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "成立中",
                                tint = semantic.valueGreen,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = combo.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (active) semantic.onValueContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = "${combo.recipe}  →  ${combo.rewardText}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (active) semantic.valueGreen else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = combo.economicTip,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun DeckInspectorDialog(
    deck: List<CardInstance>,
    cpiMultiplier: Double,
    permanentSalaryBonusK: Int,
    onDismiss: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val cashCount = deck.count { it.def.category == CardCategory.CASH }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "現在のデッキ（全${deck.size}枚）",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (cashCount > 0) "うち現金カード ${cashCount}枚（ショップで解約して圧縮しよう！）"
                    else "現金カード0枚！超高効率デッキです！",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (cashCount > 0) semantic.inflationRed else semantic.valueGreen,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deck.sortedBy { it.def.category.ordinal }.forEach { card ->
                    val accent = categoryAccentColor(card.def.category)
                    val effPower = card.effectivePowerK(cpiMultiplier, permanentSalaryBonusK)
                    val melted = card.isMelted(cpiMultiplier)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(card.def.category),
                            contentDescription = null,
                            tint = if (melted) semantic.inflationRed else accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = card.def.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = card.def.shortRule,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "学び：${card.def.economicLesson}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            )
                        }
                        Text(
                            text = "+${effPower}k",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = DisplayNumericFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (melted) semantic.inflationRed else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("deck_inspector_close_button"),
            ) {
                Text("閉じる")
            }
        },
    )
}

@Composable
fun RelicDetailDialog(
    relic: EconomicRelic,
    onDismiss: () -> Unit,
    sellRefundCoins: Int? = null,
    onSellRelic: (() -> Unit)? = null,
) {
    val semantic = LocalSemanticColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = semantic.goldAccent,
            )
        },
        title = { Text(relic.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = relic.shortEffect,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                HorizontalDivider()
                Text(
                    text = "経済の学び：${relic.economicMeaning}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        dismissButton = if (onSellRelic != null && sellRefundCoins != null) {
            {
                androidx.compose.material3.TextButton(
                    onClick = onSellRelic,
                    modifier = Modifier.testTag("relic_sell_button"),
                ) {
                    Text(
                        text = "売却して +${sellRefundCoins} コイン",
                        color = semantic.inflationRed,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        } else {
            null
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        },
    )
}

@Composable
fun CardPreviewRow(
    def: DeckCardDef,
    cpiMultiplier: Double,
    modifier: Modifier = Modifier,
) {
    val accent = categoryAccentColor(def.category)
    val sampleInstance = CardInstance(instanceId = -1, def = def)
    val power = sampleInstance.effectivePowerK(cpiMultiplier, 0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = categoryIcon(def.category),
                contentDescription = def.category.label,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = def.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = "+${power}k",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DisplayNumericFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = accent,
                    maxLines = 1,
                )
            }
            Text(
                text = def.shortRule,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
