package com.example

import com.example.data.DeckContentCatalog
import com.example.data.DeckRunEngine
import com.example.data.InflationContentRepository
import com.example.model.AchievementId
import com.example.model.CardCategory
import com.example.model.CardInstance
import com.example.model.CharacterId
import com.example.model.ComboId
import com.example.model.DeckRunPhase
import com.example.model.GamePhase
import com.example.model.RelicId
import com.example.model.ScenarioId
import com.example.ui.components.formatManYen
import com.example.ui.components.formatYen
import com.example.viewmodel.InflationViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExampleUnitTest {

    @Test
    fun allCharactersAndScenariosInitializeValid8WaveRuns() {
        for (character in InflationContentRepository.characters) {
            for (scenario in InflationContentRepository.scenarios) {
                val run = DeckRunEngine.createInitialRun(
                    scenario = scenario,
                    character = character,
                    random = Random(42),
                )
                assertEquals(DeckRunPhase.BATTLE, run.runPhase)
                assertEquals(1, run.currentWave)
                assertEquals(8, run.totalWaves)
                assertEquals(10, run.deck.size)
                val expectedHand = if (character.id == CharacterId.FREELANCE_CREATOR) 6 else 5
                assertEquals(expectedHand, run.hand.size)
                assertEquals(10 - expectedHand, run.drawPile.size)
                assertNotNull(run.nextWaveConfig)

                val waves = DeckContentCatalog.buildCampaignWaves(scenario.id)
                assertEquals(8, waves.size)
                assertTrue("Wave 4 should be mid-boss", waves[3].weather.isBoss)
                assertTrue("Wave 8 should be final boss", waves[7].weather.isBoss)
                assertTrue("CPI should escalate across campaign", waves.last().cpiMultiplier > waves.first().cpiMultiplier)
            }
        }
    }

    @Test
    fun cashCardsVisiblyMeltUnderHighCpiWhileGoldAndTipsBondScale() {
        val cashVault = CardInstance(instanceId = 1, def = DeckContentCatalog.cashVault)
        val goldBar = CardInstance(instanceId = 2, def = DeckContentCatalog.goldBar)
        val tipsBond = CardInstance(instanceId = 3, def = DeckContentCatalog.financeInflationBond)

        assertFalse(cashVault.isMelted(1.0))
        assertEquals(DeckContentCatalog.cashVault.basePowerK, cashVault.effectivePowerK(1.0, 0))

        assertTrue("Cash should visibly melt at CPI 2.0", cashVault.isMelted(2.0))
        assertEquals(DeckContentCatalog.cashVault.basePowerK / 2, cashVault.effectivePowerK(2.0, 0))

        assertFalse("Gold should not melt", goldBar.isMelted(2.5))
        assertEquals(DeckContentCatalog.goldBar.basePowerK, goldBar.effectivePowerK(2.5, 0))

        assertTrue(
            "Inflation-linked bond should scale up with CPI",
            tipsBond.effectivePowerK(2.5, 0) > tipsBond.effectivePowerK(1.0, 0),
        )
    }

    @Test
    fun allSixEconomicSynergyCombosAndPassivesFireCorrectly() {
        val scenario = InflationContentRepository.scenarios.first { it.id == ScenarioId.MODERN_WAVE }
        val waves = DeckContentCatalog.buildCampaignWaves(scenario.id)
        val haruki = InflationContentRepository.characters.first { it.id == CharacterId.FAMILY_PLANNER }
        val calmRun = DeckRunEngine.createInitialRun(scenario, haruki, Random(7))
            .copy(waveConfig = waves[4]) // Wave 5 (no rate hike)
        val rateHikeRun = calmRun.copy(waveConfig = waves[5]) // Wave 6 (RATE_HIKE_SHOCK)

        // 1. Debt Leverage (Loan + RealGold) + Haruki passive (x1.25) AND no double-dip with Diversified
        val debtEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.financeFixedLoan),
                CardInstance(2, DeckContentCatalog.realEstateApt),
                CardInstance(3, DeckContentCatalog.stockIndex),
            ),
            remainingInHand = emptyList(),
            state = calmRun,
        )
        assertTrue(debtEval.triggeredCombos.any { it.id == ComboId.DEBT_LEVERAGE })
        assertFalse("Debt Leverage should not double-dip with Diversified", debtEval.triggeredCombos.any { it.id == ComboId.DIVERSIFIED })
        assertTrue("Haruki debt leverage should explode multiplier", debtEval.finalMult >= 4.5)

        // Rate Hike should dampen Debt Leverage vs calm weather, while boosting TIPS bond
        val debtUnderRateHike = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.financeFixedLoan),
                CardInstance(2, DeckContentCatalog.realEstateApt),
            ),
            remainingInHand = emptyList(),
            state = rateHikeRun,
        )
        val debtUnderCalm = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.financeFixedLoan),
                CardInstance(2, DeckContentCatalog.realEstateApt),
            ),
            remainingInHand = emptyList(),
            state = calmRun,
        )
        assertTrue("Rate hike should reduce leverage multiplier", debtUnderRateHike.finalMult < debtUnderCalm.finalMult)

        // 2. Gold Rush (2x RealGold)
        val goldEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.goldBar),
                CardInstance(2, DeckContentCatalog.goldCoin),
            ),
            remainingInHand = emptyList(),
            state = calmRun,
        )
        assertTrue(goldEval.triggeredCombos.any { it.id == ComboId.GOLD_RUSH })
        assertTrue(goldEval.finalMult > 3.0)

        // 3. Compound Snowball (2x & 3x Stock)
        val stockEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.stockIndex),
                CardInstance(2, DeckContentCatalog.stockDividend),
                CardInstance(3, DeckContentCatalog.stockCompound),
            ),
            remainingInHand = emptyList(),
            state = calmRun,
        )
        assertTrue(stockEval.triggeredCombos.any { it.id == ComboId.COMPOUND_SNOWBALL })
        assertTrue(stockEval.totalScoreK >= 400)

        // 4. Golden Diversified Portfolio (3 distinct non-cash/non-debt categories)
        val divEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.stockIndex),
                CardInstance(2, DeckContentCatalog.goldBar),
                CardInstance(3, DeckContentCatalog.skillStudy),
            ),
            remainingInHand = emptyList(),
            state = calmRun,
        )
        assertTrue(divEval.triggeredCombos.any { it.id == ComboId.DIVERSIFIED })

        // 5. Human Capital (2x Skill) with Aoi passive (+4k per skill)
        val aoi = InflationContentRepository.characters.first { it.id == CharacterId.YOUNG_WORKER }
        val aoiRun = DeckRunEngine.createInitialRun(scenario, aoi, Random(7))
        val skillEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.skillStudy),
                CardInstance(2, DeckContentCatalog.skillSideHustle),
            ),
            remainingInHand = emptyList(),
            state = aoiRun,
        )
        assertTrue(skillEval.triggeredCombos.any { it.id == ComboId.HUMAN_CAPITAL })
        assertTrue("Aoi + SkillStudy + HumanCapital should grow permanent salary strongly", skillEval.permanentSalaryDeltaK >= 34)

        // 6. Smart Living (Cash + Skill)
        val livingEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(1, DeckContentCatalog.cashOrdinary),
                CardInstance(2, DeckContentCatalog.skillSideHustle),
            ),
            remainingInHand = emptyList(),
            state = aoiRun,
        )
        assertTrue(livingEval.triggeredCombos.any { it.id == ComboId.SMART_LIVING })
        assertTrue(livingEval.nextHandBoostPct >= 50)
        assertTrue(livingEval.restoreDiscardCount >= 1)
    }

    @Test
    fun relicsAmplifyScoringAndCashShredderRewardsDiscardingCash() {
        val scenario = InflationContentRepository.scenarios.first()
        val ren = InflationContentRepository.characters.first { it.id == CharacterId.FREELANCE_CREATOR }
        val cashShredder = DeckContentCatalog.allRelics.first { it.id == RelicId.CASH_SHREDDER }
        val lawOf72 = DeckContentCatalog.allRelics.first { it.id == RelicId.LAW_OF_72_GLASSES }
        val yenWeak = DeckContentCatalog.allRelics.first { it.id == RelicId.YEN_WEAK_BOOSTER }

        val cashCard = CardInstance(100, DeckContentCatalog.cashVault)
        val run = DeckRunEngine.createInitialRun(scenario, ren, Random(11)).copy(
            hand = listOf(
                cashCard,
                CardInstance(101, DeckContentCatalog.goldBar),
                CardInstance(102, DeckContentCatalog.goldCoin),
                CardInstance(103, DeckContentCatalog.financeFixedLoan),
                CardInstance(104, DeckContentCatalog.stockIndex),
                CardInstance(105, DeckContentCatalog.skillStudy),
            ),
            relics = listOf(cashShredder, lawOf72, yenWeak),
        )

        // Ren gets 1st discard free AND Cash Shredder grants +0.7x wave bonus!
        val selectedCash = DeckRunEngine.toggleCardSelection(run, 100)
        val afterDiscard = DeckRunEngine.discardSelected(selectedCash, Random(11))
        assertEquals("Ren's first discard should be free", run.discardsRemaining, afterDiscard.discardsRemaining)
        assertTrue(afterDiscard.freeDiscardUsedThisWave)
        assertTrue("Cash Shredder should raise waveBonusMult", afterDiscard.waveBonusMult >= 0.69)

        // Playing Gold + Gold + Fixed Loan triggers Debt Leverage + Gold Rush + YenWeak + Law of 72!
        val eval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(101, DeckContentCatalog.goldBar),
                CardInstance(102, DeckContentCatalog.goldCoin),
                CardInstance(103, DeckContentCatalog.financeFixedLoan),
            ),
            remainingInHand = emptyList(),
            state = afterDiscard,
        )
        assertTrue(eval.steps.any { it.sourceRelicId == RelicId.YEN_WEAK_BOOSTER })
        assertTrue(eval.steps.any { it.sourceRelicId == RelicId.LAW_OF_72_GLASSES })
        assertTrue("Relic synergy should produce massive score", eval.totalScoreK >= 600)
    }

    @Test
    fun shopBuyRerollShredAndWaveAdvanceWorkEndToEnd() {
        val scenario = InflationContentRepository.scenarios.first { it.id == ScenarioId.MILD_TARGET }
        val aoi = InflationContentRepository.characters.first { it.id == CharacterId.YOUNG_WORKER }
        var run = DeckRunEngine.createInitialRun(scenario, aoi, Random(99))

        // Clear Wave 1 with a big hand
        val bigEval = DeckRunEngine.evaluateHand(
            selectedCards = listOf(
                CardInstance(901, DeckContentCatalog.stockAiMega),
                CardInstance(902, DeckContentCatalog.financeFixedLoan),
                CardInstance(903, DeckContentCatalog.goldBar),
            ),
            remainingInHand = emptyList(),
            state = run,
        )
        run = DeckRunEngine.applyPlayResult(run, bigEval, Random(99))
        assertEquals(DeckRunPhase.SHOP, run.runPhase)
        assertEquals(3, run.shopCards.size)
        assertEquals(2, run.shopRelics.size)

        // Give coins to verify every shop action
        run = run.copy(coins = 30)
        val deckBeforeBuy = run.deck.size
        val firstCardOffer = run.shopCards.first()
        run = DeckRunEngine.buyShopCard(run, firstCardOffer.offerId)
        assertEquals(deckBeforeBuy + 1, run.deck.size)
        assertTrue(run.shopCards.first().purchased)

        val firstRelicOffer = run.shopRelics.first()
        run = DeckRunEngine.buyShopRelic(run, firstRelicOffer.offerId)
        assertEquals(1, run.relics.size)
        assertTrue(run.shopRelics.first().purchased)

        // Selling an owned relic refunds half cost (min 2) and frees the slot
        val coinsBeforeSell = run.coins
        val soldRelic = run.relics.first()
        run = DeckRunEngine.sellOwnedRelic(run, soldRelic.id)
        assertTrue(run.relics.isEmpty())
        assertEquals(coinsBeforeSell + (soldRelic.shopCost / 2).coerceAtLeast(2), run.coins)

        // Skill card with SCALES_WITH_CPI (skillGlobalCareer) should also receive permanentSalaryBonusK
        val globalCareer = CardInstance(instanceId = 777, def = DeckContentCatalog.skillGlobalCareer)
        assertTrue(
            "skillGlobalCareer should scale with permanentSalaryBonusK",
            globalCareer.effectivePowerK(2.0, 40) > globalCareer.effectivePowerK(2.0, 0),
        )

        val cashToShred = run.deck.first { it.def.category == CardCategory.CASH }
        run = DeckRunEngine.shredDeckCard(run, cashToShred.instanceId)
        assertTrue(run.shredUsedInShop)
        assertEquals(1, run.cashCardsShredded)
        assertTrue(run.deck.none { it.instanceId == cashToShred.instanceId })

        val rerollBefore = run.rerollCountInShop
        run = DeckRunEngine.rerollShop(run, Random(100))
        assertEquals(rerollBefore + 1, run.rerollCountInShop)

        run = DeckRunEngine.advanceToNextWave(run, Random(101))
        assertEquals(DeckRunPhase.BATTLE, run.runPhase)
        assertEquals(2, run.currentWave)
        assertEquals(0, run.accumulatedScoreK)
        assertEquals(DeckRunEngine.BASE_HANDS_PER_WAVE, run.handsRemaining)
    }

    @Test
    fun drawPileAutoReshufflesWithoutLosingCards() {
        val cards = (1..6).map { CardInstance(it, DeckContentCatalog.stockIndex) }
        val (drawn, nextDraw, nextDiscard) = DeckRunEngine.drawCards(
            drawPile = cards.take(2),
            discardPile = cards.drop(2),
            count = 5,
            random = Random(5),
        )
        assertEquals(5, drawn.size)
        assertEquals(1, nextDraw.size)
        assertTrue(nextDiscard.isEmpty())
        assertEquals(6, (drawn + nextDraw + nextDiscard).map { it.instanceId }.toSet().size)
    }

    @Test
    fun viewModelStartsDeckRunAndPreservesLabLearnAndFormatters() {
        val vm = InflationViewModel()
        val scenario = InflationContentRepository.scenarios.first()
        vm.startScenario(scenario)
        assertEquals(GamePhase.PLAYING, vm.uiState.value.gamePhase)
        val run = vm.uiState.value.deckRun
        assertNotNull(run)
        assertEquals(DeckRunPhase.BATTLE, run!!.runPhase)

        // Toggle up to 3 cards and verify live preview updates
        run.hand.take(3).forEach { card ->
            vm.toggleDeckCard(card.instanceId)
        }
        val selectedState = vm.uiState.value.deckRun!!
        assertEquals(3, selectedState.selectedInstanceIds.size)
        assertNotNull(selectedState.previewEval)
        assertTrue(selectedState.previewEval!!.totalScoreK > 0)

        // Lab explorer achievement
        vm.updateLabInflationRate(8.0f)
        assertTrue(AchievementId.LAB_EXPLORER in vm.uiState.value.playerProfile.unlockedAchievements)

        // Learn quiz completion achievement
        val questions = vm.uiState.value.learnQuestions
        questions.forEach { q ->
            vm.answerLearnQuiz(q.correctIndex)
            vm.nextLearnQuizQuestion()
        }
        assertTrue(vm.uiState.value.learnQuizState.completed)
        assertTrue(AchievementId.QUIZ_GENIUS in vm.uiState.value.playerProfile.unlockedAchievements)

        // Formatters and Rule of 72
        assertTrue(formatManYen(150_000_000L).contains("億円"))
        assertTrue(formatYen(250_000_000L).contains("億"))
        val mult = InflationViewModel.calculateCompoundMultiplier(ratePct = 3.0, years = 24)
        assertTrue("Rule of 72 check", mult in 1.95..2.10)
    }
}
