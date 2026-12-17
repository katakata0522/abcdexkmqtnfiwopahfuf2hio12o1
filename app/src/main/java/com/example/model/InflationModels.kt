package com.example.model

enum class AppTab {
    PLAY,
    LAB,
    LEARN,
}

enum class GamePhase {
    SCENARIO_SELECT,
    PLAYING,
    RESULT,
}

enum class LobbyScreen {
    HOME,
    CHARACTER_SELECT,
    STAGE_SELECT,
    ACHIEVEMENTS,
}

enum class ScenarioId {
    MILD_TARGET,
    MODERN_WAVE,
    STAGFLATION_70S,
    HYPER_SHOCK,
}

enum class CharacterId {
    YOUNG_WORKER,
    FAMILY_PLANNER,
    FREELANCE_CREATOR,
}

data class PlayerCharacter(
    val id: CharacterId,
    val name: String,
    val roleLabel: String,
    val tagline: String,
    val passiveTitle: String,
)

enum class InflationHeatLevel(val label: String) {
    CALM("安定"),
    WARM("じわ上昇"),
    HOT("インフレ警戒"),
    CRITICAL("物価激震"),
}

data class InflationScenario(
    val id: ScenarioId,
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val expectedInflationLabel: String,
    val difficultyLabel: String,
    val difficultyLevel: Int,
)

data class EverydayItem(
    val id: String,
    val name: String,
    val unit: String,
    val basePriceYen: Long,
    val iconKey: String,
)

enum class AchievementId(
    val title: String,
    val description: String,
) {
    FIRST_CLEAR("初インフレ踏破", "いずれかのステージの全8 Wave（大ボス戦）をクリアする"),
    BEAT_ILLUSION("タンス預金キラー", "1ラン中に現金カードを2枚以上シュレッダーで圧縮する"),
    STREAK_MASTER("コンボ職人", "1ラン中に経済シナジー役を8回以上発動させる"),
    SKILL_INVESTOR("一撃500k突破", "1回のコンボ発動で 500k 以上の購買力パワーを叩き出す"),
    HYPER_SURVIVOR("ハイパー生還者", "ハイパーインフレ極限ステージの大ボスを撃破する"),
    S_RANK_HERO("Sランク達成", "いずれかのステージでSランク評価を獲得する"),
    QUIZ_GENIUS("インフレ博士", "まなぶタブの確認クイズで全問正解する"),
    LAB_EXPLORER("体感ラボ研究者", "体感ラボでシミュレーション条件を実験する"),
}

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topicTag: String,
)

data class LearnTopic(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val keyFormula: String,
    val tag: String,
)

data class LabState(
    val inflationRatePct: Float = 3.0f,
    val years: Int = 20,
    val principalManYen: Int = 100,
    val investmentReturnPct: Float = 5.0f,
)

data class LearnQuizState(
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val completed: Boolean = false,
)

data class PlayerProfile(
    val totalXp: Int = 0,
    val bestRanks: Map<ScenarioId, String> = emptyMap(),
    val bestScores: Map<ScenarioId, Int> = emptyMap(),
    val bestSingleComboK: Int = 0,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
) {
    val level: Int get() = (totalXp / 400) + 1
    val xpIntoCurrentLevel: Int get() = totalXp % 400
    val xpForNextLevel: Int get() = 400
    val rankTitle: String
        get() = when {
            level >= 6 -> "マクロ経済マスター"
            level >= 4 -> "購買力ストラテジスト"
            level >= 3 -> "資産防衛ガーディアン"
            level >= 2 -> "物価ウォッチャー"
            else -> "見習い家計士"
        }
}

data class InflationAppUiState(
    val currentTab: AppTab = AppTab.PLAY,
    val gamePhase: GamePhase = GamePhase.SCENARIO_SELECT,
    val lobbyScreen: LobbyScreen = LobbyScreen.HOME,
    val playerProfile: PlayerProfile = PlayerProfile(),
    val characters: List<PlayerCharacter> = emptyList(),
    val selectedCharacter: PlayerCharacter? = null,
    val scenarios: List<InflationScenario> = emptyList(),
    val selectedScenario: InflationScenario? = null,
    val deckRun: DeckRunState? = null,
    val lastRunXpGained: Int = 0,
    val newlyUnlockedBadgesInRun: List<AchievementId> = emptyList(),
    val everydayItems: List<EverydayItem> = emptyList(),
    val labState: LabState = LabState(),
    val learnTopics: List<LearnTopic> = emptyList(),
    val expandedTopicId: String? = null,
    val learnQuestions: List<QuizQuestion> = emptyList(),
    val learnQuizState: LearnQuizState = LearnQuizState(),
)
