package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeckContentCatalog
import com.example.model.AchievementId
import com.example.model.CharacterId
import com.example.model.InflationScenario
import com.example.model.PlayerCharacter
import com.example.model.PlayerProfile
import com.example.model.ScenarioId
import com.example.ui.components.CharacterPortraitAvatar
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.StageAtmosphereBanner
import com.example.ui.components.TactileElevatedCard
import com.example.ui.components.formatScore
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HomeHubScreen(
    playerProfile: PlayerProfile,
    onStartAdventure: () -> Unit,
    onOpenAchievements: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    var showHowToPlay by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (layout.isMediumOrWider) {
            // Tablet / Foldable / Landscape: Cinematic 2-Column Title Showcase
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1080.dp)
                    .padding(horizontal = layout.horizontalPadding, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeHeroShowcaseCard(
                    heroHeight = 420.dp,
                    modifier = Modifier.weight(1.18f),
                )
                Column(
                    modifier = Modifier
                        .weight(0.92f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    PlayerProfileCompactCard(profile = playerProfile)
                    HomeActionCluster(
                        unlockedCount = playerProfile.unlockedAchievements.size,
                        onStartAdventure = onStartAdventure,
                        onOpenAchievements = onOpenAchievements,
                        onOpenHelp = { showHowToPlay = true },
                    )
                }
            }
        } else {
            // Phone Portrait: Clean Spacious Vertical Title Screen
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    HomeHeroShowcaseCard(heroHeight = 276.dp)
                }
                item {
                    PlayerProfileCompactCard(profile = playerProfile)
                }
                item {
                    HomeActionCluster(
                        unlockedCount = playerProfile.unlockedAchievements.size,
                        onStartAdventure = onStartAdventure,
                        onOpenAchievements = onOpenAchievements,
                        onOpenHelp = { showHowToPlay = true },
                    )
                }
            }
        }
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }
}

@Composable
private fun HomeHeroShowcaseCard(
    heroHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .shadow(
                elevation = 10.dp,
                shape = MaterialTheme.shapes.extraLarge,
                ambientColor = Color(0xFF07101F).copy(alpha = 0.35f),
                spotColor = Color(0xFF07101F).copy(alpha = 0.45f),
            )
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Color(0xFF091222))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFF5AD4B5).copy(alpha = 0.55f),
                        Color(0xFF4A90FF).copy(alpha = 0.35f),
                        Color(0xFFF2B84B).copy(alpha = 0.55f),
                    ),
                ),
                shape = MaterialTheme.shapes.extraLarge,
            ),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_breaker_stylish_1797465546374),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxSize(),
        )
        // Left-side directional scrim keeps right-side holographic card artwork crisp & vivid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xDD071020),
                        0.48f to Color(0x88091529),
                        0.82f to Color(0x18091529),
                        1.0f to Color.Transparent,
                    ),
                ),
        )
        // Bottom-edge contrast vignette for crisp white display typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x22071020),
                        0.52f to Color.Transparent,
                        0.76f to Color(0xA6071020),
                        1.0f to Color(0xEB071020),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-6).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CharacterPortraitAvatar(
                    characterId = CharacterId.YOUNG_WORKER,
                    contentDescription = "アオイ",
                    size = 46.dp,
                    accentColor = semantic.valueGreen,
                    isCircle = true,
                )
                CharacterPortraitAvatar(
                    characterId = CharacterId.FAMILY_PLANNER,
                    contentDescription = "ハルキ",
                    size = 46.dp,
                    accentColor = semantic.goldAccent,
                    isCircle = true,
                )
                CharacterPortraitAvatar(
                    characterId = CharacterId.FREELANCE_CREATOR,
                    contentDescription = "レン",
                    size = 46.dp,
                    accentColor = Color(0xFF7CB2FF),
                    isCircle = true,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4BE0B8), Color(0xFF4A90FF), Color(0xFFF2B84B)),
                            ),
                        ),
                )
                Text(
                    text = "インフレ・ブレイカー",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
                Text(
                    text = "経済カードのコンボで物価高の波を叩き潰す\n3〜5分で熱中するローグライク・デッキバトル",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE3ECFA),
                )
            }
        }
    }
}

@Composable
private fun HomeActionCluster(
    unlockedCount: Int,
    onStartAdventure: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenHelp: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onStartAdventure,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("home_start_adventure_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "デッキバトルをはじめる",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onOpenAchievements,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("home_achievements_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = semantic.goldAccent,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "実績 $unlockedCount/${AchievementId.entries.size}",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = onOpenHelp,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("lobby_help_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "あそび方",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun CharacterSelectScreen(
    characters: List<PlayerCharacter>,
    selectedCharacter: PlayerCharacter?,
    onSelectCharacter: (PlayerCharacter) -> Unit,
    onContinueToStages: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "主人公を選ぼう",
            stepLabel = "STEP 1 / 2",
            maxBarWidth = if (layout.isExpanded) 1100.dp else 720.dp,
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (layout.isExpanded) {
                // Expanded Tablet: 3-Column RPG Party Selection Showcase
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1100.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = layout.horizontalPadding, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "どのデッキで全8 Waveのインフレに挑みますか？初期デッキ構成とコンボ固有スキルが変わります。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        characters.forEach { ch ->
                            CharacterPortraitVerticalCard(
                                ch = ch,
                                isSelected = selectedCharacter?.id == ch.id,
                                onSelect = { onSelectCharacter(ch) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else {
                // Compact / Medium: Clean Full-Width Horizontal Cards
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = layout.horizontalPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Text(
                            text = "どのデッキで全8 Waveのインフレに挑みますか？初期デッキ構成とコンボ固有スキルが変わります。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(characters, key = { it.id.name }) { ch ->
                        CharacterWideCard(
                            ch = ch,
                            isSelected = selectedCharacter?.id == ch.id,
                            onSelect = { onSelectCharacter(ch) },
                        )
                    }
                }
            }
        }

        // Pinned Next Step CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.horizontalPadding, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onContinueToStages,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .height(54.dp)
                        .testTag("character_next_stage_button"),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        text = "「${selectedCharacter?.name ?: "アオイ"}」でステージ選択へ",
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
}

@Composable
private fun CharacterPortraitVerticalCard(
    ch: PlayerCharacter,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val accent = when (ch.id) {
        CharacterId.YOUNG_WORKER -> semantic.valueGreen
        CharacterId.FAMILY_PLANNER -> semantic.goldAccent
        CharacterId.FREELANCE_CREATOR -> MaterialTheme.colorScheme.primary
    }
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 360f),
        label = "char_card_scale",
    )

    TactileElevatedCard(
        modifier = modifier
            .scale(scale)
            .clickable(onClick = onSelect)
            .testTag("character_card_${ch.id.name.lowercase()}"),
        accentBorder = if (isSelected) accent else null,
        contentPadding = 18.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                CharacterPortraitAvatar(
                    characterId = ch.id,
                    contentDescription = ch.name,
                    size = 112.dp,
                    accentColor = accent,
                    isHighlighted = isSelected,
                    isCircle = false,
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "選択中",
                        tint = accent,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = ch.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = ch.roleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = ch.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "初期デッキ（10枚）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = DeckContentCatalog.starterDeckSummary(ch.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    minLines = 2,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.09f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "固有コンボ：${ch.passiveTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = DeckContentCatalog.deckPassiveDescription(ch.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    minLines = 2,
                )
            }
        }
    }
}

@Composable
private fun CharacterWideCard(
    ch: PlayerCharacter,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val accent = when (ch.id) {
        CharacterId.YOUNG_WORKER -> semantic.valueGreen
        CharacterId.FAMILY_PLANNER -> semantic.goldAccent
        CharacterId.FREELANCE_CREATOR -> MaterialTheme.colorScheme.primary
    }
    val icon = when (ch.id) {
        CharacterId.YOUNG_WORKER -> Icons.Filled.School
        CharacterId.FAMILY_PLANNER -> Icons.Filled.FamilyRestroom
        CharacterId.FREELANCE_CREATOR -> Icons.Filled.LaptopMac
    }

    TactileElevatedCard(
        modifier = Modifier
            .clickable(onClick = onSelect)
            .testTag("character_card_${ch.id.name.lowercase()}"),
        accentBorder = if (isSelected) accent else null,
        contentPadding = 16.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CharacterPortraitAvatar(
                    characterId = ch.id,
                    contentDescription = ch.name,
                    size = 80.dp,
                    accentColor = accent,
                    isHighlighted = isSelected,
                    isCircle = false,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = ch.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = ch.roleLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = ch.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "選択中",
                        tint = accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "初期デッキ（10枚）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = DeckContentCatalog.starterDeckSummary(ch.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.09f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "固有コンボ：${ch.passiveTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = DeckContentCatalog.deckPassiveDescription(ch.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun StageSelectScreen(
    playerProfile: PlayerProfile,
    selectedCharacter: PlayerCharacter?,
    scenarios: List<InflationScenario>,
    onChangeCharacter: () -> Unit,
    onSelectScenario: (InflationScenario) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val useGrid = layout.isMediumOrWider
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "ステージを選ぼう",
            stepLabel = "STEP 2 / 2",
            maxBarWidth = if (useGrid) 1080.dp else 720.dp,
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (useGrid) 1080.dp else 720.dp),
                contentPadding = PaddingValues(horizontal = layout.horizontalPadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (selectedCharacter != null) {
                    item {
                        val charAccent = when (selectedCharacter.id) {
                            CharacterId.YOUNG_WORKER -> LocalSemanticColors.current.valueGreen
                            CharacterId.FAMILY_PLANNER -> LocalSemanticColors.current.goldAccent
                            CharacterId.FREELANCE_CREATOR -> MaterialTheme.colorScheme.primary
                        }
                        TactileElevatedCard(
                            accentBorder = charAccent.copy(alpha = 0.55f),
                            contentPadding = 10.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CharacterPortraitAvatar(
                                    characterId = selectedCharacter.id,
                                    contentDescription = selectedCharacter.name,
                                    size = 46.dp,
                                    accentColor = charAccent,
                                    isHighlighted = true,
                                    isCircle = true,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "選択中の主人公",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${selectedCharacter.name}（${selectedCharacter.roleLabel}）",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                TextButton(
                                    onClick = onChangeCharacter,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("change_character_button"),
                                ) {
                                    Text("変更する")
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "全8 Wave・3〜5分で1周！Wave 4の中ボスとWave 8の大ボスにデッキ構築で挑もう。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (useGrid) {
                    // Tablet / Foldable: Clean 2x2 World Showcase Grid
                    val rows = scenarios.chunked(2)
                    items(rows.size) { rowIdx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            rows[rowIdx].forEach { scenario ->
                                StageScenarioCard(
                                    scenario = scenario,
                                    bestRank = playerProfile.bestRanks[scenario.id],
                                    bestScore = playerProfile.bestScores[scenario.id],
                                    onClick = { onSelectScenario(scenario) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rows[rowIdx].size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(scenarios, key = { it.id.name }) { scenario ->
                        StageScenarioCard(
                            scenario = scenario,
                            bestRank = playerProfile.bestRanks[scenario.id],
                            bestScore = playerProfile.bestScores[scenario.id],
                            onClick = { onSelectScenario(scenario) },
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    unlocked: Set<AchievementId>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val useGrid = layout.isMediumOrWider
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "実績トロフィー",
            stepLabel = "${unlocked.size} / ${AchievementId.entries.size}",
            maxBarWidth = if (useGrid) 1040.dp else 720.dp,
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (useGrid) 1040.dp else 720.dp),
                contentPadding = PaddingValues(horizontal = layout.horizontalPadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = "条件を達成するとトロフィーが解除され、ボーナスXPが手に入ります。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (useGrid) {
                    val rows = AchievementId.entries.chunked(2)
                    items(rows.size) { rowIdx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rows[rowIdx].forEach { badge ->
                                AchievementBadgeTile(
                                    badge = badge,
                                    isUnlocked = badge in unlocked,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rows[rowIdx].size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(AchievementId.entries, key = { it.name }) { badge ->
                        AchievementBadgeTile(
                            badge = badge,
                            isUnlocked = badge in unlocked,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeTile(
    badge: AchievementId,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(
        modifier = modifier,
        accentBorder = if (isUnlocked) semantic.goldAccent else null,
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
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) semantic.goldAccent.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                    contentDescription = badge.title,
                    tint = if (isUnlocked) semantic.goldAccent else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isUnlocked) semantic.onGoldContainer else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (isUnlocked) "解除済" else "未解除",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) semantic.valueGreen else MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun SubScreenTopBar(
    title: String,
    stepLabel: String,
    maxBarWidth: Dp,
    onBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 2.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxBarWidth)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("subscreen_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stepLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DisplayNumericFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerProfileCompactCard(profile: PlayerProfile) {
    val semantic = LocalSemanticColors.current
    val xpFraction by animateFloatAsState(
        targetValue = (profile.xpIntoCurrentLevel.toFloat() / profile.xpForNextLevel.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "profile_xp_bar",
    )

    TactileElevatedCard(contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(semantic.heroBannerBg)
                    .border(1.5.dp, Color(0xFFF2B84B).copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Lv.${profile.level}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DisplayNumericFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFFF2B84B),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = profile.rankTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${profile.xpIntoCurrentLevel}/${profile.xpForNextLevel} XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    if (xpFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpFraction)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(semantic.valueGreen, semantic.goldAccent),
                                    ),
                                ),
                        )
                    }
                }
                if (profile.bestSingleComboK > 0) {
                    Text(
                        text = "最高1手コンボ：${profile.bestSingleComboK}k ・ 制覇 ${profile.bestRanks.size}/4 ステージ",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                        color = semantic.goldAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun StageScenarioCard(
    scenario: InflationScenario,
    bestRank: String?,
    bestScore: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val accentColor = when (scenario.id) {
        ScenarioId.MILD_TARGET -> semantic.valueGreen
        ScenarioId.MODERN_WAVE -> MaterialTheme.colorScheme.primary
        ScenarioId.STAGFLATION_70S -> semantic.goldAccent
        ScenarioId.HYPER_SHOCK -> semantic.inflationRed
    }
    val containerColor = when (scenario.id) {
        ScenarioId.MILD_TARGET -> semantic.valueContainer
        ScenarioId.MODERN_WAVE -> MaterialTheme.colorScheme.primaryContainer
        ScenarioId.STAGFLATION_70S -> semantic.goldContainer
        ScenarioId.HYPER_SHOCK -> semantic.inflationContainer
    }
    val icon = when (scenario.id) {
        ScenarioId.MILD_TARGET -> Icons.AutoMirrored.Filled.ShowChart
        ScenarioId.MODERN_WAVE -> Icons.Filled.Speed
        ScenarioId.STAGFLATION_70S -> Icons.Filled.WarningAmber
        ScenarioId.HYPER_SHOCK -> Icons.Filled.LocalFireDepartment
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = MaterialTheme.shapes.large,
                ambientColor = Color(0xFF16243E).copy(alpha = 0.14f),
            )
            .testTag("scenario_card_${scenario.id.name.lowercase()}")
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                StageAtmosphereBanner(scenarioId = scenario.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = scenario.title,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "STAGE ${scenario.stageNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = DisplayNumericFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFFF2B84B),
                            )
                            Row {
                                repeat(4) { idx ->
                                    Icon(
                                        imageVector = if (idx < scenario.difficultyLevel) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                        tint = if (idx < scenario.difficultyLevel) Color(0xFFF2B84B) else Color.White.copy(alpha = 0.35f),
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = scenario.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (bestRank != null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = bestRank,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = DisplayNumericFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "このステージを開始",
                            tint = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(6.dp))
                            .background(containerColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "全8 Wave ・ ${scenario.difficultyLabel} ・ ${scenario.expectedInflationLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (bestScore != null) {
                        Text(
                            text = "BEST ${formatScore(bestScore)} PTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = DisplayNumericFamily),
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                Text(
                    text = scenario.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    minLines = 2,
                )
            }
        }
    }
}
