package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeckRunEngine
import com.example.data.InflationContentRepository
import com.example.model.AchievementId
import com.example.model.AppTab
import com.example.model.ComboEvaluation
import com.example.model.DeckRunPhase
import com.example.model.DeckRunState
import com.example.model.GamePhase
import com.example.model.InflationAppUiState
import com.example.model.InflationScenario
import com.example.model.LabState
import com.example.model.LearnQuizState
import com.example.model.LobbyScreen
import com.example.model.PlayerCharacter
import com.example.model.RelicId
import com.example.model.ScenarioId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.random.Random

class InflationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        InflationAppUiState(
            characters = InflationContentRepository.characters,
            selectedCharacter = InflationContentRepository.characters.first(),
            scenarios = InflationContentRepository.scenarios,
            everydayItems = InflationContentRepository.everydayItems,
            learnTopics = InflationContentRepository.learnTopics,
            expandedTopicId = InflationContentRepository.learnTopics.firstOrNull()?.id,
            learnQuestions = InflationContentRepository.quizQuestions,
        ),
    )
    val uiState: StateFlow<InflationAppUiState> = _uiState.asStateFlow()

    private var cascadeJob: Job? = null
    private var pendingEvalForSkip: ComboEvaluation? = null

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun navigateLobbyScreen(screen: LobbyScreen) {
        _uiState.update { it.copy(lobbyScreen = screen) }
    }

    fun selectCharacter(character: PlayerCharacter) {
        _uiState.update { it.copy(selectedCharacter = character) }
    }

    fun startScenario(scenario: InflationScenario, random: Random = Random.Default) {
        cascadeJob?.cancel()
        pendingEvalForSkip = null

        val character = _uiState.value.selectedCharacter ?: InflationContentRepository.characters.first()
        val initialRun = DeckRunEngine.createInitialRun(
            scenario = scenario,
            character = character,
            random = random,
        )

        _uiState.update { state ->
            state.copy(
                currentTab = AppTab.PLAY,
                gamePhase = GamePhase.PLAYING,
                selectedCharacter = character,
                selectedScenario = scenario,
                deckRun = initialRun,
                lastRunXpGained = 0,
                newlyUnlockedBadgesInRun = emptyList(),
            )
        }
    }

    fun returnToScenarioSelect(targetScreen: LobbyScreen = LobbyScreen.STAGE_SELECT) {
        cascadeJob?.cancel()
        pendingEvalForSkip = null
        _uiState.update {
            it.copy(
                gamePhase = GamePhase.SCENARIO_SELECT,
                lobbyScreen = targetScreen,
                deckRun = null,
            )
        }
    }

    // ------------------------------------------------------------------
    // Roguelike Deckbuilder Actions
    // ------------------------------------------------------------------

    fun toggleDeckCard(instanceId: Int) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            val updated = DeckRunEngine.toggleCardSelection(run, instanceId)
            state.copy(deckRun = updated)
        }
    }

    fun clearDeckSelection() {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            if (run.isAnimatingPlay) return@update state
            state.copy(deckRun = run.copy(selectedInstanceIds = emptyList(), previewEval = null))
        }
    }

    fun discardSelectedCards(random: Random = Random.Default) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            val updated = DeckRunEngine.discardSelected(run, random)
            state.copy(deckRun = updated)
        }
    }

    fun playSelectedCards(instantResolve: Boolean = false, random: Random = Random.Default) {
        val state = _uiState.value
        val run = state.deckRun ?: return
        if (run.runPhase != DeckRunPhase.BATTLE || run.isAnimatingPlay) return
        val eval = run.previewEval ?: return
        if (eval.selectedCards.isEmpty()) return

        if (instantResolve || eval.steps.isEmpty()) {
            finalizePlayResult(eval, random)
            return
        }

        pendingEvalForSkip = eval
        cascadeJob?.cancel()
        cascadeJob = viewModelScope.launch {
            _uiState.update { s ->
                val r = s.deckRun ?: return@update s
                s.copy(
                    deckRun = r.copy(
                        isAnimatingPlay = true,
                        activeCascadeSteps = eval.steps,
                        activeCascadeIndex = 0,
                    ),
                )
            }
            for (idx in eval.steps.indices) {
                _uiState.update { s ->
                    val r = s.deckRun ?: return@update s
                    s.copy(deckRun = r.copy(activeCascadeIndex = idx))
                }
                val step = eval.steps[idx]
                val pauseMs = when {
                    step.isComboBanner -> 380L
                    step.isCrit -> 300L
                    else -> 220L
                }
                delay(pauseMs)
            }
            delay(220L)
            pendingEvalForSkip = null
            finalizePlayResult(eval, random)
        }
    }

    fun skipCascadeAnimation(random: Random = Random.Default) {
        val eval = pendingEvalForSkip ?: return
        cascadeJob?.cancel()
        pendingEvalForSkip = null
        finalizePlayResult(eval, random)
    }

    private fun finalizePlayResult(eval: ComboEvaluation, random: Random) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            if (run.runPhase != DeckRunPhase.BATTLE) return@update state
            val nextRun = DeckRunEngine.applyPlayResult(run, eval, random)

            val isFinished = nextRun.runPhase == DeckRunPhase.VICTORY || nextRun.runPhase == DeckRunPhase.DEFEAT
            if (!isFinished) {
                return@update state.copy(deckRun = nextRun)
            }

            // Compute final XP, Rank, and Newly Unlocked Achievements!
            val isVictory = nextRun.runPhase == DeckRunPhase.VICTORY
            val finalRank = DeckRunEngine.computeDeckRunRank(nextRun)
            val currentBadges = state.playerProfile.unlockedAchievements
            val earnedNow = mutableSetOf<AchievementId>()

            if (isVictory) {
                earnedNow += AchievementId.FIRST_CLEAR
                if (nextRun.scenario.id == ScenarioId.HYPER_SHOCK) {
                    earnedNow += AchievementId.HYPER_SURVIVOR
                }
            }
            if (nextRun.cashCardsShredded >= 2) {
                earnedNow += AchievementId.BEAT_ILLUSION
            }
            if (nextRun.totalCombosTriggered >= 8) {
                earnedNow += AchievementId.STREAK_MASTER
            }
            if (nextRun.bestSingleHandK >= 500) {
                earnedNow += AchievementId.SKILL_INVESTOR
            }
            if (finalRank == "S") {
                earnedNow += AchievementId.S_RANK_HERO
            }

            val trulyNewBadges = earnedNow.filterNot { it in currentBadges }
            val runXp = (nextRun.currentWave * 35) +
                (if (isVictory) 220 + nextRun.scenario.difficultyLevel * 45 else 40) +
                (trulyNewBadges.size * 100)

            var updatedBestRanks = state.playerProfile.bestRanks
            val prevRank = updatedBestRanks[nextRun.scenario.id]
            if (prevRank == null || rankOrder(finalRank) > rankOrder(prevRank)) {
                updatedBestRanks = updatedBestRanks + (nextRun.scenario.id to finalRank)
            }

            var updatedBestScores = state.playerProfile.bestScores
            val prevScore = updatedBestScores[nextRun.scenario.id] ?: 0
            if (nextRun.totalRunScore > prevScore) {
                updatedBestScores = updatedBestScores + (nextRun.scenario.id to nextRun.totalRunScore)
            }

            val updatedProfile = state.playerProfile.copy(
                totalXp = state.playerProfile.totalXp + runXp,
                bestRanks = updatedBestRanks,
                bestScores = updatedBestScores,
                bestSingleComboK = maxOf(state.playerProfile.bestSingleComboK, nextRun.bestSingleHandK),
                unlockedAchievements = currentBadges + trulyNewBadges,
            )

            state.copy(
                playerProfile = updatedProfile,
                gamePhase = GamePhase.RESULT,
                deckRun = nextRun,
                lastRunXpGained = runXp,
                newlyUnlockedBadgesInRun = trulyNewBadges,
            )
        }
    }

    fun buyShopCard(offerId: Int) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            state.copy(deckRun = DeckRunEngine.buyShopCard(run, offerId))
        }
    }

    fun buyShopRelic(offerId: Int) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            state.copy(deckRun = DeckRunEngine.buyShopRelic(run, offerId))
        }
    }

    fun sellOwnedRelic(relicId: RelicId) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            state.copy(deckRun = DeckRunEngine.sellOwnedRelic(run, relicId))
        }
    }

    fun rerollShop(random: Random = Random.Default) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            state.copy(deckRun = DeckRunEngine.rerollShop(run, random))
        }
    }

    fun shredDeckCard(instanceId: Int) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            state.copy(deckRun = DeckRunEngine.shredDeckCard(run, instanceId))
        }
    }

    fun advanceToNextWave(random: Random = Random.Default) {
        _uiState.update { state ->
            val run = state.deckRun ?: return@update state
            val next = DeckRunEngine.advanceToNextWave(run, random)
            state.copy(deckRun = next)
        }
    }

    // ------------------------------------------------------------------
    // Lab Controls (preserved for Educational Simulator tab)
    // ------------------------------------------------------------------

    fun updateLabInflationRate(ratePct: Float) {
        updateLabAndUnlockBadge { it.copy(inflationRatePct = ratePct.coerceIn(0f, 15f)) }
    }

    fun updateLabYears(years: Int) {
        updateLabAndUnlockBadge { it.copy(years = years.coerceIn(1, 40)) }
    }

    fun updateLabPrincipalManYen(manYen: Int) {
        updateLabAndUnlockBadge { it.copy(principalManYen = manYen.coerceIn(10, 1000)) }
    }

    fun updateLabInvestReturn(returnPct: Float) {
        updateLabAndUnlockBadge { it.copy(investmentReturnPct = returnPct.coerceIn(0f, 10f)) }
    }

    fun applyLabPreset(state: LabState) {
        updateLabAndUnlockBadge { state }
    }

    private fun updateLabAndUnlockBadge(transform: (LabState) -> LabState) {
        _uiState.update { current ->
            val alreadyUnlocked = AchievementId.LAB_EXPLORER in current.playerProfile.unlockedAchievements
            val updatedProfile = if (alreadyUnlocked) {
                current.playerProfile
            } else {
                current.playerProfile.copy(
                    totalXp = current.playerProfile.totalXp + 80,
                    unlockedAchievements = current.playerProfile.unlockedAchievements + AchievementId.LAB_EXPLORER,
                )
            }
            current.copy(
                labState = transform(current.labState),
                playerProfile = updatedProfile,
            )
        }
    }

    // ------------------------------------------------------------------
    // Learn Controls (preserved for Encyclopedia & Quiz tab)
    // ------------------------------------------------------------------

    fun toggleLearnTopic(topicId: String) {
        _uiState.update { state ->
            state.copy(
                expandedTopicId = if (state.expandedTopicId == topicId) null else topicId,
            )
        }
    }

    fun answerLearnQuiz(optionIndex: Int) {
        val state = _uiState.value
        val quizState = state.learnQuizState
        if (quizState.selectedOptionIndex != null || quizState.completed) return
        val question = state.learnQuestions.getOrNull(quizState.currentIndex) ?: return
        val isCorrect = optionIndex == question.correctIndex
        _uiState.update {
            it.copy(
                learnQuizState = quizState.copy(
                    selectedOptionIndex = optionIndex,
                    score = if (isCorrect) quizState.score + 1 else quizState.score,
                ),
            )
        }
    }

    fun nextLearnQuizQuestion() {
        _uiState.update { state ->
            val quizState = state.learnQuizState
            val nextIdx = quizState.currentIndex + 1
            if (nextIdx >= state.learnQuestions.size) {
                val perfect = quizState.score == state.learnQuestions.size && state.learnQuestions.isNotEmpty()
                val alreadyHasBadge = AchievementId.QUIZ_GENIUS in state.playerProfile.unlockedAchievements
                val updatedProfile = if (perfect && !alreadyHasBadge) {
                    state.playerProfile.copy(
                        totalXp = state.playerProfile.totalXp + 150,
                        unlockedAchievements = state.playerProfile.unlockedAchievements + AchievementId.QUIZ_GENIUS,
                    )
                } else {
                    state.playerProfile
                }
                state.copy(
                    playerProfile = updatedProfile,
                    learnQuizState = quizState.copy(
                        selectedOptionIndex = null,
                        completed = true,
                    ),
                )
            } else {
                state.copy(
                    learnQuizState = quizState.copy(
                        currentIndex = nextIdx,
                        selectedOptionIndex = null,
                    ),
                )
            }
        }
    }

    fun resetLearnQuiz() {
        _uiState.update { it.copy(learnQuizState = LearnQuizState()) }
    }

    companion object {
        private const val MAX_SAFE_YEN = 9_000_000_000_000L

        fun safeLong(value: Double): Long {
            if (value.isNaN() || value.isInfinite()) return 0L
            return value.roundToLong().coerceIn(0L, MAX_SAFE_YEN)
        }

        fun calculateCompoundMultiplier(ratePct: Double, years: Int): Double {
            return (1.0 + ratePct / 100.0).pow(years.toDouble())
        }

        private fun rankOrder(rank: String): Int = when (rank) {
            "S" -> 5
            "A" -> 4
            "B" -> 3
            "C" -> 2
            else -> 1
        }
    }
}
