package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppTab
import com.example.model.DeckRunPhase
import com.example.model.GamePhase
import com.example.model.InflationAppUiState
import com.example.model.LobbyScreen
import com.example.ui.components.ActiveGameResumeBar
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.TactileAppBackdrop
import com.example.ui.components.computeAdaptiveLayoutSpec
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.GameResultScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.InflationLabScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.MarketShopScreen
import com.example.ui.screens.StageSelectScreen
import com.example.viewmodel.InflationViewModel

@Composable
fun InfureTaikanApp(
    viewModel: InflationViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val navItems = listOf(
        NavTabItem(
            tab = AppTab.PLAY,
            label = stringResource(R.string.nav_play),
            selectedIcon = Icons.Filled.SportsEsports,
            unselectedIcon = Icons.Outlined.SportsEsports,
            tag = "nav_tab_play",
        ),
        NavTabItem(
            tab = AppTab.LAB,
            label = stringResource(R.string.nav_lab),
            selectedIcon = Icons.Filled.Science,
            unselectedIcon = Icons.Outlined.Science,
            tag = "nav_tab_lab",
        ),
        NavTabItem(
            tab = AppTab.LEARN,
            label = stringResource(R.string.nav_learn),
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
            tag = "nav_tab_learn",
        ),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val layoutSpec = computeAdaptiveLayoutSpec(maxWidth = maxWidth, maxHeight = maxHeight)
        val useRail = layoutSpec.isMediumOrWider

        CompositionLocalProvider(LocalAdaptiveLayout provides layoutSpec) {
            TactileAppBackdrop {
                if (useRail) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            ) {
                                navItems.forEach { item ->
                                    val selected = state.currentTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag(item.tag),
                                    )
                                }
                            }
                            MainTabContent(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                tonalElevation = 3.dp,
                            ) {
                                navItems.forEach { item ->
                                    val selected = state.currentTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag(item.tag),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        MainTabContent(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    state: InflationAppUiState,
    viewModel: InflationViewModel,
    modifier: Modifier = Modifier,
) {
    when (state.currentTab) {
        AppTab.PLAY -> {
            when (state.gamePhase) {
                GamePhase.SCENARIO_SELECT -> AnimatedContent(
                    targetState = state.lobbyScreen,
                    modifier = modifier,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        if (forward) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    label = "lobby_screen_transition",
                ) { lobby ->
                    when (lobby) {
                        LobbyScreen.HOME -> HomeHubScreen(
                            playerProfile = state.playerProfile,
                            onStartAdventure = { viewModel.navigateLobbyScreen(LobbyScreen.CHARACTER_SELECT) },
                            onOpenAchievements = { viewModel.navigateLobbyScreen(LobbyScreen.ACHIEVEMENTS) },
                        )
                        LobbyScreen.CHARACTER_SELECT -> CharacterSelectScreen(
                            characters = state.characters,
                            selectedCharacter = state.selectedCharacter,
                            onSelectCharacter = viewModel::selectCharacter,
                            onContinueToStages = { viewModel.navigateLobbyScreen(LobbyScreen.STAGE_SELECT) },
                            onBack = { viewModel.navigateLobbyScreen(LobbyScreen.HOME) },
                        )
                        LobbyScreen.STAGE_SELECT -> StageSelectScreen(
                            playerProfile = state.playerProfile,
                            selectedCharacter = state.selectedCharacter,
                            scenarios = state.scenarios,
                            onChangeCharacter = { viewModel.navigateLobbyScreen(LobbyScreen.CHARACTER_SELECT) },
                            onSelectScenario = viewModel::startScenario,
                            onBack = { viewModel.navigateLobbyScreen(LobbyScreen.CHARACTER_SELECT) },
                        )
                        LobbyScreen.ACHIEVEMENTS -> AchievementsScreen(
                            unlocked = state.playerProfile.unlockedAchievements,
                            onBack = { viewModel.navigateLobbyScreen(LobbyScreen.HOME) },
                        )
                    }
                }
                GamePhase.PLAYING -> {
                    val activeRun = state.deckRun
                    if (activeRun != null) {
                        AnimatedContent(
                            targetState = activeRun.runPhase,
                            modifier = modifier,
                            transitionSpec = {
                                (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 5 } + fadeOut())
                            },
                            label = "deck_run_phase_transition",
                        ) { phase ->
                            when (phase) {
                                DeckRunPhase.SHOP -> MarketShopScreen(
                                    run = activeRun,
                                    onBuyCard = viewModel::buyShopCard,
                                    onBuyRelic = viewModel::buyShopRelic,
                                    onSellRelic = viewModel::sellOwnedRelic,
                                    onRerollShop = viewModel::rerollShop,
                                    onShredCard = viewModel::shredDeckCard,
                                    onAdvanceNextWave = viewModel::advanceToNextWave,
                                    onExitToLobby = {
                                        viewModel.returnToScenarioSelect(LobbyScreen.STAGE_SELECT)
                                    },
                                )
                                DeckRunPhase.BATTLE,
                                DeckRunPhase.VICTORY,
                                DeckRunPhase.DEFEAT,
                                -> BattleArenaScreen(
                                    run = activeRun,
                                    everydayItems = state.everydayItems,
                                    onToggleCard = viewModel::toggleDeckCard,
                                    onPlaySelected = viewModel::playSelectedCards,
                                    onSkipCascade = viewModel::skipCascadeAnimation,
                                    onDiscardSelected = viewModel::discardSelectedCards,
                                    onRestartScenario = {
                                        state.selectedScenario?.let(viewModel::startScenario)
                                    },
                                    onExitToLobby = {
                                        viewModel.returnToScenarioSelect(LobbyScreen.STAGE_SELECT)
                                    },
                                )
                            }
                        }
                    }
                }
                GamePhase.RESULT -> GameResultScreen(
                    state = state,
                    onReplaySame = {
                        state.selectedScenario?.let(viewModel::startScenario)
                    },
                    onChooseAnother = { viewModel.returnToScenarioSelect(LobbyScreen.STAGE_SELECT) },
                    modifier = modifier,
                )
            }
        }
        AppTab.LAB -> Column(modifier = modifier.fillMaxSize()) {
            val activeRun = if (state.gamePhase == GamePhase.PLAYING) state.deckRun else null
            if (activeRun != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ActiveGameResumeBar(
                        stageNumber = activeRun.scenario.stageNumber,
                        currentWave = activeRun.currentWave,
                        totalWaves = activeRun.totalWaves,
                        isShopPhase = activeRun.runPhase == DeckRunPhase.SHOP,
                        onResumeClick = { viewModel.selectTab(AppTab.PLAY) },
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }
            }
            InflationLabScreen(
                labState = state.labState,
                everydayItems = state.everydayItems,
                onInflationChange = viewModel::updateLabInflationRate,
                onYearsChange = viewModel::updateLabYears,
                onPrincipalChange = viewModel::updateLabPrincipalManYen,
                onInvestReturnChange = viewModel::updateLabInvestReturn,
                onApplyPreset = viewModel::applyLabPreset,
                modifier = Modifier.weight(1f),
            )
        }
        AppTab.LEARN -> Column(modifier = modifier.fillMaxSize()) {
            val activeRun = if (state.gamePhase == GamePhase.PLAYING) state.deckRun else null
            if (activeRun != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ActiveGameResumeBar(
                        stageNumber = activeRun.scenario.stageNumber,
                        currentWave = activeRun.currentWave,
                        totalWaves = activeRun.totalWaves,
                        isShopPhase = activeRun.runPhase == DeckRunPhase.SHOP,
                        onResumeClick = { viewModel.selectTab(AppTab.PLAY) },
                        modifier = Modifier.widthIn(max = 680.dp),
                    )
                }
            }
            LearnScreen(
                topics = state.learnTopics,
                expandedTopicId = state.expandedTopicId,
                questions = state.learnQuestions,
                quizState = state.learnQuizState,
                onToggleTopic = viewModel::toggleLearnTopic,
                onAnswerQuiz = viewModel::answerLearnQuiz,
                onNextQuiz = viewModel::nextLearnQuizQuestion,
                onResetQuiz = viewModel::resetLearnQuiz,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private data class NavTabItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String,
)
