package com.example.model

import kotlin.math.roundToInt

enum class CardCategory(
    val label: String,
    val shortTag: String,
) {
    CASH("現金・預金", "現金"),
    STOCK("株式・投資", "株式"),
    REAL_GOLD("金・実物資産", "金・実物"),
    SKILL("スキル・副業", "スキル"),
    FINANCE("金融・借金テク", "金融"),
}

enum class CardRarity(
    val label: String,
) {
    COMMON("コモン"),
    RARE("レア"),
    EPIC("エピック"),
}

enum class CardEffect {
    NONE,
    MELTS_WITH_CPI,            // Cash cards: power shrinks by 1 / cpiMultiplier
    SCALES_WITH_CPI,           // Real assets / inflation-linked: power grows with cpiMultiplier
    CPI_TO_MULT,               // Adds CPI-scaled bonus directly to combo mult
    DEBT_LEVERAGE,             // Fixed-rate debt: high base power, triggers Debt Leverage with Real/Gold
    PERMANENT_SALARY_BOOST,    // Permanently adds +12k to all SKILL cards this run
    RESTORE_DISCARD,           // Restores +1 discard this wave (+12k salary for SKILL, +40% next hand for FINANCE)
    NEXT_HAND_BOOST,           // Boosts next hand's power by +45% and restores +1 discard
    COMPOUND_GROWTH,           // Permanently gains +24k power every time this card is played
    COPY_HIGHEST_POWER,        // Copies the highest power among other played cards
    HIGH_CPI_MULTIPLIER,       // If CPI >= 1.8x, multiplies total mult by x1.55
    SIDE_HUSTLE_COIN,          // Earns +2 shop coins immediately when played
    SAFE_BOND_FLOOR,           // Immune to rate-hike weather, scales with CPI, and adds +1.0x in rate hikes
}

data class DeckCardDef(
    val id: String,
    val name: String,
    val category: CardCategory,
    val rarity: CardRarity,
    val basePowerK: Int,
    val addMult: Double = 0.0,
    val multFactor: Double = 1.0,
    val shopCost: Int = 4,
    val shortRule: String,
    val economicLesson: String,
    val effect: CardEffect = CardEffect.NONE,
)

data class CardInstance(
    val instanceId: Int,
    val def: DeckCardDef,
    val bonusPowerK: Int = 0,
) {
    fun effectivePowerK(cpiMultiplier: Double, permanentSalaryBonusK: Int): Int {
        val salaryBonus = if (def.category == CardCategory.SKILL) permanentSalaryBonusK else 0
        val rawBase = (def.basePowerK + bonusPowerK + salaryBonus).coerceAtLeast(0)
        return when (def.effect) {
            CardEffect.MELTS_WITH_CPI -> {
                // Cash visibly melts as CPI climbs
                (rawBase.toDouble() / cpiMultiplier.coerceAtLeast(1.0)).roundToInt().coerceAtLeast(5)
            }
            CardEffect.SCALES_WITH_CPI -> {
                val cpiScale = 1.0 + (cpiMultiplier.coerceAtLeast(1.0) - 1.0) * 0.55
                (rawBase.toDouble() * cpiScale).roundToInt()
            }
            CardEffect.SAFE_BOND_FLOOR -> {
                val cpiScale = 1.0 + (cpiMultiplier.coerceAtLeast(1.0) - 1.0) * 0.45
                (rawBase.toDouble() * cpiScale).roundToInt()
            }
            else -> rawBase
        }
    }

    fun isMelted(cpiMultiplier: Double): Boolean {
        return def.effect == CardEffect.MELTS_WITH_CPI && cpiMultiplier >= 1.15
    }
}

enum class ComboId(
    val title: String,
    val recipe: String,
    val rewardText: String,
    val economicTip: String,
) {
    DEBT_LEVERAGE(
        title = "インフレ債務圧縮",
        recipe = "「借金カード」＋「金・実物」",
        rewardText = "倍率 ×1.85（利上げに注意）",
        economicTip = "固定金利の借金はインフレが進むほど実質負担が軽くなり、不動産や金など実物資産は値上がりする！",
    ),
    GOLD_RUSH(
        title = "ゴールドラッシュ",
        recipe = "「金・実物」を2枚以上（3枚で超強化）",
        rewardText = "CPI連動加算 ＆ ×1.25（3枚×1.6）",
        economicTip = "インフレが強いほど実物資産や金（ゴールド）の防衛力が跳ね上がる！",
    ),
    COMPOUND_SNOWBALL(
        title = "複利スノーボール",
        recipe = "「株式」を2枚以上（3枚で超強化）",
        rewardText = "2枚:+35k＆×1.8 / 3枚:+85k＆×2.65",
        economicTip = "企業は価格転嫁と成長で利益を伸ばすため、株式の複利運用は中後半に圧倒的な爆発力を発揮！",
    ),
    DIVERSIFIED(
        title = "分散ポートフォリオ",
        recipe = "異なる3カテゴリ（借金コンボ以外）",
        rewardText = "+40k ＆ +1.2x（現金なし黄金分散は×1.38）",
        economicTip = "性格の異なる生産資産を組み合わせると、利上げでもインフレでも崩れない最強の布陣になる！",
    ),
    HUMAN_CAPITAL(
        title = "人的資本ブースト",
        recipe = "「スキル」を2枚以上（3枚で超強化）",
        rewardText = "永続給与 +14k ＆ 倍率 ×1.65（3枚×2.25）",
        economicTip = "自分の稼ぐ力（人的資本）を鍛え続ければ、どんな物価高でも収入で打ち勝てる！",
    ),
    SMART_LIVING(
        title = "生活防衛コンボ",
        recipe = "「現金」＋「スキル or 金融」",
        rewardText = "引き直し +1 ＆ 次手+50% ＆ +1.0x",
        economicTip = "現金をただ寝かせず、節約・自己投資・資金繰りのつなぎに活かすと戦術が安定する！",
    ),
}

data class TriggeredCombo(
    val id: ComboId,
    val bonusPowerK: Int,
    val addMult: Double,
    val multiplyMult: Double,
    val extraSummary: String? = null,
)

enum class RelicId {
    COMPOUND_SNOWBALL,
    YEN_WEAK_BOOSTER,
    SHUNTO_MEGAPHONE,
    CASH_SHREDDER,
    LAW_OF_72_GLASSES,
    CPI_SHIELD,
    LEVERAGE_MASTER,
    BARGAIN_HUNTER,
    DIVIDEND_FOUNTAIN,
    GOLDEN_COMPASS,
}

data class EconomicRelic(
    val id: RelicId,
    val name: String,
    val shortEffect: String,
    val economicMeaning: String,
    val shopCost: Int,
    val rarity: CardRarity,
)

enum class WeatherEffectType {
    CALM_GROWTH,
    YEN_DEPRECIATION,
    RATE_HIKE_SHOCK,
    SHUNTO_WAGE_WAVE,
    ENERGY_BOSS_SHOCK,
    CASH_MELTDOWN,
    BUBBLE_SURGE,
    HYPER_INFLATION_BOSS,
}

data class EconomicWeather(
    val id: String,
    val title: String,
    val headline: String,
    val ruleSummary: String,
    val isBoss: Boolean,
    val effectType: WeatherEffectType,
)

data class WaveConfig(
    val waveNumber: Int,
    val quotaK: Int,
    val cpiMultiplier: Double,
    val weather: EconomicWeather,
    val rewardCoins: Int,
)

data class CascadeStep(
    val label: String,
    val deltaText: String,
    val runningPowerK: Int,
    val runningMult: Double,
    val sourceCardInstanceId: Int? = null,
    val sourceRelicId: RelicId? = null,
    val isComboBanner: Boolean = false,
    val isCrit: Boolean = false,
)

data class ComboEvaluation(
    val selectedCards: List<CardInstance>,
    val triggeredCombos: List<TriggeredCombo>,
    val finalPowerK: Int,
    val finalMult: Double,
    val totalScoreK: Int,
    val coinsEarned: Int,
    val permanentSalaryDeltaK: Int,
    val restoreDiscardCount: Int,
    val nextHandBoostPct: Int,
    val steps: List<CascadeStep>,
)

enum class DeckRunPhase {
    BATTLE,
    SHOP,
    VICTORY,
    DEFEAT,
}

data class ShopOfferCard(
    val offerId: Int,
    val cardDef: DeckCardDef,
    val cost: Int,
    val purchased: Boolean = false,
)

data class ShopOfferRelic(
    val offerId: Int,
    val relic: EconomicRelic,
    val cost: Int,
    val purchased: Boolean = false,
)

data class DeckRunState(
    val scenario: InflationScenario,
    val character: PlayerCharacter,
    val runPhase: DeckRunPhase = DeckRunPhase.BATTLE,
    val currentWave: Int = 1,
    val totalWaves: Int = 8,
    val waveConfig: WaveConfig,
    val nextWaveConfig: WaveConfig? = null,
    val accumulatedScoreK: Int = 0,
    val handsRemaining: Int = 3,
    val discardsRemaining: Int = 2,
    val freeDiscardUsedThisWave: Boolean = false,
    val coins: Int = 4,
    val deck: List<CardInstance> = emptyList(),
    val drawPile: List<CardInstance> = emptyList(),
    val hand: List<CardInstance> = emptyList(),
    val discardPile: List<CardInstance> = emptyList(),
    val selectedInstanceIds: List<Int> = emptyList(),
    val relics: List<EconomicRelic> = emptyList(),
    val permanentSalaryBonusK: Int = 0,
    val waveBonusMult: Double = 0.0,
    val nextHandBonusPct: Int = 0,
    val previewEval: ComboEvaluation? = null,
    val activeCascadeSteps: List<CascadeStep> = emptyList(),
    val activeCascadeIndex: Int = -1,
    val lastResolvedScoreK: Int = 0,
    val isAnimatingPlay: Boolean = false,
    val lastWaveRewardSummary: String? = null,
    val shopCards: List<ShopOfferCard> = emptyList(),
    val shopRelics: List<ShopOfferRelic> = emptyList(),
    val shredUsedInShop: Boolean = false,
    val rerollCountInShop: Int = 0,
    val totalRunScore: Int = 0,
    val bestSingleHandK: Int = 0,
    val bestComboName: String = "なし",
    val totalCombosTriggered: Int = 0,
    val cashCardsShredded: Int = 0,
    val nextCardInstanceId: Int = 100,
    val waveClearScoresK: List<Int> = emptyList(),
    val waveCpiHistory: List<Double> = emptyList(),
) {
    val maxHandSize: Int
        get() {
            var base = 5
            if (character.id == CharacterId.FREELANCE_CREATOR) base += 1
            if (relics.any { it.id == RelicId.GOLDEN_COMPASS }) base += 1
            return base.coerceAtMost(7)
        }

    val quotaProgressFraction: Float
        get() = if (waveConfig.quotaK <= 0) 1f else (accumulatedScoreK.toFloat() / waveConfig.quotaK.toFloat()).coerceIn(0f, 1f)

    val rerollCost: Int
        get() {
            val base = 2 + rerollCountInShop
            return if (relics.any { it.id == RelicId.GOLDEN_COMPASS }) (base / 2).coerceAtLeast(1) else base
        }

    val shredCost: Int get() = 3

    val cpiHeatLevel: InflationHeatLevel
        get() = when {
            waveConfig.cpiMultiplier >= 3.2 || waveConfig.weather.isBoss -> InflationHeatLevel.CRITICAL
            waveConfig.cpiMultiplier >= 2.0 -> InflationHeatLevel.HOT
            waveConfig.cpiMultiplier >= 1.3 -> InflationHeatLevel.WARM
            else -> InflationHeatLevel.CALM
        }
}
