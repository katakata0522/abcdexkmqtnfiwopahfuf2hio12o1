package com.example

import com.example.data.DeckRunEngine
import com.example.data.InflationContentRepository
import com.example.model.CardCategory
import com.example.model.CardInstance
import com.example.model.CharacterId
import com.example.model.DeckRunPhase
import com.example.model.DeckRunState
import com.example.model.PlayerCharacter
import com.example.model.RelicId
import com.example.model.ScenarioId
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Automated Monte Carlo Playtester to audit strategy diversity, win rates,
 * dominant combos, boss difficulty curves, and character balance.
 */
class BalanceSimulationTest {

    enum class BotStrategy(val label: String) {
        OPTIMAL_FLEX("最適フレックス"),
        DEBT_LEVERAGE("借金レバレッジ軸"),
        GOLD_REAL("金・実物軸"),
        STOCK_COMPOUND("株式複利軸"),
        SKILL_HUMAN("人的資本スキル軸"),
        DIVERSIFIED("分散バランス軸"),
        CASUAL_NAIVE("初心者(現金残し)"),
    }

    data class SimSummary(
        val runs: Int,
        val wins: Int,
        val avgWaveReached: Double,
        val avgBestHandK: Double,
        val maxBestHandK: Int,
        val failByWave: Map<Int, Int>,
        val comboCounts: Map<String, Int>,
    ) {
        val winRatePct: Double get() = (wins * 100.0) / runs.coerceAtLeast(1)
    }

    @Test
    fun runBalanceAuditSimulation() {
        val scenarios = InflationContentRepository.scenarios
        val characters = InflationContentRepository.characters
        val runsPerBucket = 40

        println("================================================================")
        println("  INFLATION BREAKER - BALANCE & STRATEGY DIVERSITY AUDIT")
        println("================================================================")

        // 1. Strategy vs Stage Matrix (using best-fit or all characters averaged)
        println("\n[1] STRATEGY WIN RATES BY STAGE (averaged across all 3 characters, ${runsPerBucket * 3} runs each)")
        println(String.format("%-16s | %-10s | %-10s | %-10s | %-10s | %-10s", "Strategy", "Stage 1", "Stage 2", "Stage 3", "Stage 4", "AvgMaxHand"))
        println("-".repeat(82))

        val strategyStageRates = mutableMapOf<BotStrategy, List<Double>>()

        for (strategy in BotStrategy.entries) {
            val stageWinRates = mutableListOf<Double>()
            var totalBestHand = 0.0
            var totalCount = 0

            for (scenario in scenarios) {
                var wins = 0
                var runs = 0
                for (ch in characters) {
                    val res = simulateRuns(scenario.id, ch, strategy, runsPerBucket)
                    wins += res.wins
                    runs += res.runs
                    totalBestHand += res.avgBestHandK * res.runs
                    totalCount += res.runs
                }
                stageWinRates += (wins * 100.0) / runs
            }
            strategyStageRates[strategy] = stageWinRates

            println(
                String.format(
                    "%-16s | %8.1f%% | %8.1f%% | %8.1f%% | %8.1f%% | %7.0fk",
                    strategy.name,
                    stageWinRates[0],
                    stageWinRates[1],
                    stageWinRates[2],
                    stageWinRates[3],
                    totalBestHand / totalCount,
                ),
            )
        }

        // Automated Balance Assertions
        val buildStrategies = listOf(
            BotStrategy.DEBT_LEVERAGE,
            BotStrategy.GOLD_REAL,
            BotStrategy.STOCK_COMPOUND,
            BotStrategy.SKILL_HUMAN,
            BotStrategy.DIVERSIFIED,
        )
        for (strat in buildStrategies) {
            val rates = strategyStageRates[strat]!!
            assertTrue("$strat should comfortably clear Stage 1 (>=90%)", rates[0] >= 90.0)
            assertTrue("$strat should be viable on Stage 2 (>=70%)", rates[1] >= 70.0)
            assertTrue("$strat should be viable on Stage 4 (>=30%)", rates[3] >= 30.0)
        }
        val naiveRates = strategyStageRates[BotStrategy.CASUAL_NAIVE]!!
        assertTrue("Naive unthinking play should not beat Stage 4 (<10%)", naiveRates[3] < 10.0)
        val flexRates = strategyStageRates[BotStrategy.OPTIMAL_FLEX]!!
        assertTrue("Stage 4 should be genuinely harder than Stage 1", flexRates[3] < flexRates[0] - 15.0)

        // 2. Character Balance across Stages (with OPTIMAL_FLEX)
        println("\n[2] CHARACTER BALANCE (OPTIMAL_FLEX, $runsPerBucket runs per cell)")
        println(String.format("%-18s | %-10s | %-10s | %-10s | %-10s | %-10s", "Character", "Stage 1", "Stage 2", "Stage 3", "Stage 4", "AvgBestK"))
        println("-".repeat(84))
        for (ch in characters) {
            val rates = mutableListOf<Double>()
            var bestSum = 0.0
            for (scenario in scenarios) {
                val res = simulateRuns(scenario.id, ch, BotStrategy.OPTIMAL_FLEX, runsPerBucket)
                rates += res.winRatePct
                bestSum += res.avgBestHandK
            }
            println(
                String.format(
                    "%-18s | %8.1f%% | %8.1f%% | %8.1f%% | %8.1f%% | %7.0fk",
                    ch.id.name,
                    rates[0],
                    rates[1],
                    rates[2],
                    rates[3],
                    bestSum / scenarios.size,
                ),
            )
        }

        // 3. Wave Failure Distribution & Combo Usage for OPTIMAL_FLEX across all stages
        println("\n[3] FAILURE BOTTLENECK BY WAVE & COMBO FREQUENCY (OPTIMAL_FLEX)")
        for (scenario in scenarios) {
            val failCounts = mutableMapOf<Int, Int>()
            val comboTotals = mutableMapOf<String, Int>()
            var totalWins = 0
            var totalRuns = 0
            var maxHand = 0
            for (ch in characters) {
                val res = simulateRuns(scenario.id, ch, BotStrategy.OPTIMAL_FLEX, runsPerBucket)
                totalWins += res.wins
                totalRuns += res.runs
                maxHand = maxOf(maxHand, res.maxBestHandK)
                res.failByWave.forEach { (w, c) -> failCounts[w] = (failCounts[w] ?: 0) + c }
                res.comboCounts.forEach { (k, v) -> comboTotals[k] = (comboTotals[k] ?: 0) + v }
            }
            val topCombos = comboTotals.entries.sortedByDescending { it.value }.joinToString(", ") { "${it.key}:${it.value}" }
            val failSummary = failCounts.entries.sortedBy { it.key }.joinToString(", ") { "W${it.key}:${it.value}" }
            println("  ${scenario.id.name}: Win=${String.format("%.1f", totalWins * 100.0 / totalRuns)}% | MaxHand=${maxHand}k | Fails=[$failSummary]")
            println("    Combos: $topCombos")
        }
        println("================================================================")
    }

    private fun simulateRuns(
        scenarioId: ScenarioId,
        character: PlayerCharacter,
        strategy: BotStrategy,
        runs: Int,
    ): SimSummary {
        val scenario = InflationContentRepository.scenarios.first { it.id == scenarioId }
        var wins = 0
        var waveSum = 0.0
        var bestHandSum = 0.0
        var maxHand = 0
        val failByWave = mutableMapOf<Int, Int>()
        val comboCounts = mutableMapOf<String, Int>()

        for (seed in 1..runs) {
            val random = Random(seed * 1009 + scenarioId.ordinal * 31 + character.id.ordinal * 7 + strategy.ordinal * 3)
            var state = DeckRunEngine.createInitialRun(scenario, character, random)
            var safetySteps = 0

            while (state.runPhase != DeckRunPhase.VICTORY && state.runPhase != DeckRunPhase.DEFEAT && safetySteps < 200) {
                safetySteps++
                when (state.runPhase) {
                    DeckRunPhase.BATTLE -> {
                        state = playBattleStep(state, strategy, random, comboCounts)
                    }
                    DeckRunPhase.SHOP -> {
                        state = playShopStep(state, strategy, random)
                    }
                    DeckRunPhase.VICTORY, DeckRunPhase.DEFEAT -> break
                }
            }

            if (state.runPhase == DeckRunPhase.VICTORY) {
                wins++
            } else {
                failByWave[state.currentWave] = (failByWave[state.currentWave] ?: 0) + 1
            }
            waveSum += state.currentWave
            bestHandSum += state.bestSingleHandK
            maxHand = maxOf(maxHand, state.bestSingleHandK)
        }

        return SimSummary(
            runs = runs,
            wins = wins,
            avgWaveReached = waveSum / runs,
            avgBestHandK = bestHandSum / runs,
            maxBestHandK = maxHand,
            failByWave = failByWave,
            comboCounts = comboCounts,
        )
    }

    private fun playBattleStep(
        state: DeckRunState,
        strategy: BotStrategy,
        random: Random,
        comboCounts: MutableMap<String, Int>,
    ): DeckRunState {
        val hand = state.hand
        if (hand.isEmpty()) return state.copy(runPhase = DeckRunPhase.DEFEAT)

        // Generate all subsets of size 1..3
        val subsets = generateSubsets(hand, DeckRunEngine.MAX_PLAY_CARDS)
        val evaluated = subsets.map { subset ->
            val ids = subset.map { it.instanceId }.toSet()
            val remaining = hand.filterNot { it.instanceId in ids }
            val eval = DeckRunEngine.evaluateHand(subset, remaining, state)
            subset to eval
        }

        // Check if we can discard dead cash cards first (non-casual bots)
        val canDiscard = (state.discardsRemaining > 0) ||
            (state.character.id == CharacterId.FREELANCE_CREATOR && !state.freeDiscardUsedThisWave)
        val bestPair = if (strategy == BotStrategy.CASUAL_NAIVE) {
            // Naive player picks first 3 cards without optimizing combos
            val naivePick = hand.take(minOf(3, hand.size))
            val ids = naivePick.map { it.instanceId }.toSet()
            naivePick to DeckRunEngine.evaluateHand(naivePick, hand.filterNot { it.instanceId in ids }, state)
        } else {
            evaluated.maxBy { (_, eval) ->
                var score = eval.totalScoreK.toDouble()
                // Value permanent salary growth & coins slightly in early waves
                if (state.currentWave <= 5) {
                    score += eval.permanentSalaryDeltaK * 3.5
                    score += eval.coinsEarned * 14.0
                }
                score
            }
        }

        val remainingQuota = state.waveConfig.quotaK - state.accumulatedScoreK
        if (strategy != BotStrategy.CASUAL_NAIVE && canDiscard && bestPair.second.totalScoreK < remainingQuota) {
            val deadCash = hand.filter { it.def.category == CardCategory.CASH }
            val shouldDiscardCash = deadCash.size >= 2 ||
                (deadCash.isNotEmpty() && state.relics.any { it.id == RelicId.CASH_SHREDDER }) ||
                (deadCash.isNotEmpty() && state.waveConfig.weather.isBoss)
            if (shouldDiscardCash) {
                var s = state
                deadCash.take(3).forEach { c -> s = DeckRunEngine.toggleCardSelection(s, c.instanceId) }
                return DeckRunEngine.discardSelected(s, random)
            }
        }

        val eval = bestPair.second
        eval.triggeredCombos.forEach { combo ->
            comboCounts[combo.id.name] = (comboCounts[combo.id.name] ?: 0) + 1
        }
        return DeckRunEngine.applyPlayResult(state, eval, random)
    }

    private fun playShopStep(
        state: DeckRunState,
        strategy: BotStrategy,
        random: Random,
    ): DeckRunState {
        var s = state
        if (strategy == BotStrategy.CASUAL_NAIVE) {
            // Casual player forgets to shred cash, just buys first affordable card
            val offer = s.shopCards.firstOrNull { !it.purchased && it.cost <= s.coins }
            if (offer != null) s = DeckRunEngine.buyShopCard(s, offer.offerId)
            return DeckRunEngine.advanceToNextWave(s, random)
        }

        // 1. Always prioritize shredding melting cash cards!
        val cashCard = s.deck.firstOrNull { it.def.category == CardCategory.CASH && it.def.id != "cash_bargain" }
        if (cashCard != null && !s.shredUsedInShop && s.coins >= s.shredCost && s.deck.size > DeckRunEngine.MIN_DECK_SIZE) {
            s = DeckRunEngine.shredDeckCard(s, cashCard.instanceId)
        }

        // 2. Buy synergistic relics first if affordable
        val preferredRelics = preferredRelicIds(strategy)
        val relicToBuy = s.shopRelics
            .filter { !it.purchased && it.cost <= s.coins && s.relics.size < DeckRunEngine.MAX_RELIC_SLOTS }
            .maxByOrNull { offer ->
                if (offer.relic.id in preferredRelics) 100 - offer.cost else 40 - offer.cost
            }
        if (relicToBuy != null) {
            s = DeckRunEngine.buyShopRelic(s, relicToBuy.offerId)
        }

        // 3. Buy cards matching the bot's archetype
        val preferredCats = preferredCategories(strategy)
        val sortedCards = s.shopCards
            .filter { !it.purchased && it.cost <= s.coins }
            .sortedByDescending { offer ->
                var score = offer.cardDef.shopCost * 10
                if (offer.cardDef.category in preferredCats) score += 50
                if (offer.cardDef.category == CardCategory.CASH) score -= 40
                score
            }
        for (offer in sortedCards.take(2)) {
            if (s.coins >= offer.cost && s.deck.size < 14) {
                if (strategy == BotStrategy.OPTIMAL_FLEX || offer.cardDef.category in preferredCats) {
                    s = DeckRunEngine.buyShopCard(s, offer.offerId)
                }
            }
        }

        // 4. Reroll once if rich and didn't find a preferred card
        if (s.coins >= s.rerollCost + 6 && s.rerollCountInShop == 0) {
            s = DeckRunEngine.rerollShop(s, random)
            val secondPick = s.shopCards
                .filter { !it.purchased && it.cost <= s.coins && it.cardDef.category in preferredCats }
                .maxByOrNull { it.cardDef.shopCost }
            if (secondPick != null && s.deck.size < 14) {
                s = DeckRunEngine.buyShopCard(s, secondPick.offerId)
            }
        }

        return DeckRunEngine.advanceToNextWave(s, random)
    }

    private fun preferredCategories(strategy: BotStrategy): Set<CardCategory> = when (strategy) {
        BotStrategy.OPTIMAL_FLEX -> setOf(CardCategory.FINANCE, CardCategory.REAL_GOLD, CardCategory.STOCK, CardCategory.SKILL)
        BotStrategy.DEBT_LEVERAGE -> setOf(CardCategory.FINANCE, CardCategory.REAL_GOLD)
        BotStrategy.GOLD_REAL -> setOf(CardCategory.REAL_GOLD)
        BotStrategy.STOCK_COMPOUND -> setOf(CardCategory.STOCK)
        BotStrategy.SKILL_HUMAN -> setOf(CardCategory.SKILL)
        BotStrategy.DIVERSIFIED -> setOf(CardCategory.STOCK, CardCategory.REAL_GOLD, CardCategory.SKILL, CardCategory.FINANCE)
        BotStrategy.CASUAL_NAIVE -> emptySet()
    }

    private fun preferredRelicIds(strategy: BotStrategy): Set<RelicId> = when (strategy) {
        BotStrategy.DEBT_LEVERAGE -> setOf(RelicId.LEVERAGE_MASTER, RelicId.LAW_OF_72_GLASSES, RelicId.GOLDEN_COMPASS)
        BotStrategy.GOLD_REAL -> setOf(RelicId.YEN_WEAK_BOOSTER, RelicId.CPI_SHIELD, RelicId.LAW_OF_72_GLASSES)
        BotStrategy.STOCK_COMPOUND -> setOf(RelicId.COMPOUND_SNOWBALL, RelicId.DIVIDEND_FOUNTAIN, RelicId.LAW_OF_72_GLASSES)
        BotStrategy.SKILL_HUMAN -> setOf(RelicId.SHUNTO_MEGAPHONE, RelicId.CPI_SHIELD, RelicId.GOLDEN_COMPASS)
        BotStrategy.DIVERSIFIED -> setOf(RelicId.GOLDEN_COMPASS, RelicId.LAW_OF_72_GLASSES, RelicId.CPI_SHIELD)
        else -> setOf(RelicId.LAW_OF_72_GLASSES, RelicId.GOLDEN_COMPASS, RelicId.CPI_SHIELD, RelicId.LEVERAGE_MASTER)
    }

    private fun generateSubsets(hand: List<CardInstance>, maxSize: Int): List<List<CardInstance>> {
        val result = mutableListOf<List<CardInstance>>()
        val n = hand.size
        for (i in 0 until n) {
            result += listOf(hand[i])
            if (maxSize >= 2) {
                for (j in i + 1 until n) {
                    result += listOf(hand[i], hand[j])
                    if (maxSize >= 3) {
                        for (k in j + 1 until n) {
                            result += listOf(hand[i], hand[j], hand[k])
                        }
                    }
                }
            }
        }
        return result
    }
}
