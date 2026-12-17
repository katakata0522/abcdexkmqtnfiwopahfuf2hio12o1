package com.example.data

import com.example.model.CardCategory
import com.example.model.CardEffect
import com.example.model.CardInstance
import com.example.model.CardRarity
import com.example.model.CascadeStep
import com.example.model.CharacterId
import com.example.model.ComboEvaluation
import com.example.model.ComboId
import com.example.model.DeckCardDef
import com.example.model.DeckRunPhase
import com.example.model.DeckRunState
import com.example.model.EconomicRelic
import com.example.model.InflationScenario
import com.example.model.PlayerCharacter
import com.example.model.RelicId
import com.example.model.ShopOfferCard
import com.example.model.ShopOfferRelic
import com.example.model.TriggeredCombo
import com.example.model.WeatherEffectType
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

object DeckRunEngine {

    const val MAX_PLAY_CARDS = 3
    const val MAX_RELIC_SLOTS = 4
    const val BASE_HANDS_PER_WAVE = 3
    const val BASE_DISCARDS_PER_WAVE = 2
    const val MIN_DECK_SIZE = 5

    fun createInitialRun(
        scenario: InflationScenario,
        character: PlayerCharacter,
        random: Random = Random.Default,
    ): DeckRunState {
        val waves = DeckContentCatalog.buildCampaignWaves(scenario.id)
        val firstWave = waves.first()
        val secondWave = waves.getOrNull(1)

        var nextId = 1
        val starterDeck = DeckContentCatalog.starterDeckFor(character.id).map { def ->
            CardInstance(instanceId = nextId++, def = def)
        }
        val initialMaxHand = if (character.id == CharacterId.FREELANCE_CREATOR) 6 else 5
        val shuffled = starterDeck.shuffled(random)
        val initialHand = shuffled.take(initialMaxHand)
        val initialDraw = shuffled.drop(initialMaxHand)

        return DeckRunState(
            scenario = scenario,
            character = character,
            runPhase = DeckRunPhase.BATTLE,
            currentWave = 1,
            totalWaves = waves.size,
            waveConfig = firstWave,
            nextWaveConfig = secondWave,
            accumulatedScoreK = 0,
            handsRemaining = BASE_HANDS_PER_WAVE,
            discardsRemaining = BASE_DISCARDS_PER_WAVE,
            freeDiscardUsedThisWave = false,
            coins = if (character.id == CharacterId.FAMILY_PLANNER) 6 else 4,
            deck = starterDeck,
            drawPile = initialDraw,
            hand = initialHand,
            discardPile = emptyList(),
            selectedInstanceIds = emptyList(),
            relics = emptyList(),
            nextCardInstanceId = nextId,
            waveCpiHistory = listOf(firstWave.cpiMultiplier),
        )
    }

    fun toggleCardSelection(state: DeckRunState, instanceId: Int): DeckRunState {
        if (state.runPhase != DeckRunPhase.BATTLE || state.isAnimatingPlay) return state
        if (state.hand.none { it.instanceId == instanceId }) return state

        val updatedIds = if (instanceId in state.selectedInstanceIds) {
            state.selectedInstanceIds - instanceId
        } else {
            if (state.selectedInstanceIds.size >= MAX_PLAY_CARDS) {
                return state
            }
            state.selectedInstanceIds + instanceId
        }

        val selectedCards = updatedIds.mapNotNull { id -> state.hand.find { it.instanceId == id } }
        val preview = if (selectedCards.isEmpty()) {
            null
        } else {
            val remainingInHand = state.hand.filterNot { it.instanceId in updatedIds }
            evaluateHand(selectedCards = selectedCards, remainingInHand = remainingInHand, state = state)
        }
        return state.copy(
            selectedInstanceIds = updatedIds,
            previewEval = preview,
        )
    }

    fun evaluateHand(
        selectedCards: List<CardInstance>,
        remainingInHand: List<CardInstance>,
        state: DeckRunState,
    ): ComboEvaluation {
        val cpi = state.waveConfig.cpiMultiplier
        val relicIds = state.relics.map { it.id }.toSet()
        val steps = mutableListOf<CascadeStep>()
        val triggeredCombos = mutableListOf<TriggeredCombo>()

        var runningPower = 0
        var runningMult = (1.0 + state.waveBonusMult).coerceAtLeast(1.0)
        var coinsEarned = 0
        var permanentSalaryDeltaK = 0
        var restoreDiscardCount = 0
        var nextHandBoostPct = 0

        if (state.waveBonusMult > 0.01) {
            steps += CascadeStep(
                label = "現金圧縮ボーナス継続",
                deltaText = "基礎倍率 ×${formatMult(runningMult)}",
                runningPowerK = runningPower,
                runningMult = runningMult,
            )
        }

        // Precompute individual base powers for COPY_HIGHEST_POWER cards
        val baseEffectivePowers = selectedCards.associate { card ->
            card.instanceId to card.effectivePowerK(cpi, state.permanentSalaryBonusK)
        }

        // 1. Evaluate each played card left-to-right
        for (card in selectedCards) {
            var powerAdd = baseEffectivePowers[card.instanceId] ?: 0
            var multAdd = card.def.addMult
            var multMul = card.def.multFactor
            val extras = mutableListOf<String>()

            when (card.def.effect) {
                CardEffect.CPI_TO_MULT -> {
                    val cpiAdd = (0.8 + (cpi - 1.0).coerceAtLeast(0.0) * 0.55).coerceAtMost(4.2)
                    multAdd += cpiAdd
                    extras += "CPI+${formatMult(cpiAdd)}x"
                }
                CardEffect.HIGH_CPI_MULTIPLIER -> {
                    if (cpi >= 1.8) {
                        multMul *= 1.55
                        extras += "高物価×1.55!"
                    }
                }
                CardEffect.COPY_HIGHEST_POWER -> {
                    val highestOther = selectedCards
                        .filter { it.instanceId != card.instanceId }
                        .maxOfOrNull { baseEffectivePowers[it.instanceId] ?: 0 } ?: 0
                    if (highestOther > 0) {
                        powerAdd += highestOther
                        extras += "コピー+${highestOther}k"
                    }
                }
                CardEffect.PERMANENT_SALARY_BOOST -> {
                    permanentSalaryDeltaK += 12
                    extras += "永続給与+12k"
                }
                CardEffect.RESTORE_DISCARD -> {
                    restoreDiscardCount += 1
                    if (card.def.category == CardCategory.SKILL) {
                        permanentSalaryDeltaK += 12
                        extras += "給与+12k＆引き直し+1"
                    } else {
                        nextHandBoostPct += 40
                        extras += "引き直し+1＆次手+40%"
                    }
                }
                CardEffect.NEXT_HAND_BOOST -> {
                    nextHandBoostPct += 45
                    restoreDiscardCount += 1
                    extras += "次手+45%＆引き直し+1"
                }
                CardEffect.SIDE_HUSTLE_COIN -> {
                    coinsEarned += 2
                    extras += "+2コイン"
                }
                CardEffect.COMPOUND_GROWTH -> {
                    extras += "複利成長+24k"
                }
                CardEffect.MELTS_WITH_CPI -> {
                    if (card.isMelted(cpi)) {
                        extras += "物価で目減り"
                    }
                }
                else -> Unit
            }

            // Character passive: Aoi (YOUNG_WORKER) grows permanent salary on every Skill card!
            if (state.character.id == CharacterId.YOUNG_WORKER && card.def.category == CardCategory.SKILL) {
                permanentSalaryDeltaK += 4
                extras += "アオイ固有+4k"
            }

            runningPower += powerAdd
            runningMult += multAdd
            runningMult *= multMul

            val deltaParts = buildList {
                add("+${powerAdd}k")
                if (multAdd > 0.01) add("+${formatMult(multAdd)}x")
                if (multMul > 1.01) add("×${formatMult(multMul)}")
                addAll(extras)
            }

            steps += CascadeStep(
                label = card.def.name,
                deltaText = deltaParts.joinToString(" "),
                runningPowerK = runningPower,
                runningMult = runningMult,
                sourceCardInstanceId = card.instanceId,
                isCrit = multMul >= 1.4 || card.def.effect == CardEffect.CPI_TO_MULT,
            )
        }

        // Apply carry-over boost from previous hand ("まとめ買い" / "生活防衛コンボ")
        if (state.nextHandBonusPct > 0 && runningPower > 0) {
            val boostK = (runningPower * state.nextHandBonusPct / 100.0).roundToInt()
            runningPower += boostK
            steps += CascadeStep(
                label = "前手バフ発動（+${state.nextHandBonusPct}%）",
                deltaText = "+${boostK}k",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isCrit = true,
            )
        }

        // 2. Evaluate the 6 Balanced Economic Synergy Combos
        val categories = selectedCards.map { it.def.category }
        val stockCount = categories.count { it == CardCategory.STOCK }
        val realGoldCount = categories.count { it == CardCategory.REAL_GOLD }
        val skillCount = categories.count { it == CardCategory.SKILL }
        val financeCount = categories.count { it == CardCategory.FINANCE }
        val cashCount = categories.count { it == CardCategory.CASH }
        val distinctCategories = categories.toSet().size
        val hasDebtCard = selectedCards.any { it.def.effect == CardEffect.DEBT_LEVERAGE }

        // Combo 1: Debt Leverage (requires actual DEBT_LEVERAGE loan card + RealGold!)
        val triggeredDebtLeverage = hasDebtCard && realGoldCount >= 1
        if (triggeredDebtLeverage) {
            val isHaruki = state.character.id == CharacterId.FAMILY_PLANNER
            val debtMul = if (isHaruki) 1.85 * 1.25 else 1.85
            runningMult *= debtMul
            val extra = if (isHaruki) "ハルキ固有×1.25!" else null
            triggeredCombos += TriggeredCombo(
                id = ComboId.DEBT_LEVERAGE,
                bonusPowerK = 0,
                addMult = 0.0,
                multiplyMult = debtMul,
                extraSummary = extra,
            )
            steps += CascadeStep(
                label = "役：${ComboId.DEBT_LEVERAGE.title}！",
                deltaText = if (isHaruki) "倍率 ×1.85 ＆ 固有×1.25" else "倍率 ×1.85",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
                isCrit = true,
            )
        }

        // Combo 2: Gold Rush (2+ Real/Gold — CPI boost + ×1.25, 3 Real/Gold = ×1.60!)
        if (realGoldCount >= 2) {
            val addM = (0.9 + ln(cpi.coerceAtLeast(1.0)) * 1.15).coerceAtMost(3.4)
            val goldMul = if (realGoldCount >= 3) 1.60 else 1.25
            runningMult = (runningMult + addM) * goldMul
            triggeredCombos += TriggeredCombo(
                id = ComboId.GOLD_RUSH,
                bonusPowerK = 0,
                addMult = addM,
                multiplyMult = goldMul,
            )
            steps += CascadeStep(
                label = if (realGoldCount >= 3) "大役：${ComboId.GOLD_RUSH.title}（3連）！" else "役：${ComboId.GOLD_RUSH.title}！",
                deltaText = "CPI連動 +${formatMult(addM)}x ＆ ×${formatMult(goldMul)}",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
                isCrit = true,
            )
        }

        // Combo 3: Compound Snowball (2+ Stocks = +35k & ×1.80, 3 Stocks = +85k & ×2.65!)
        if (stockCount >= 2) {
            val isTriple = stockCount >= 3
            val bonusP = if (isTriple) 85 else 35
            val mul = if (isTriple) 2.65 else 1.80
            runningPower += bonusP
            runningMult *= mul
            triggeredCombos += TriggeredCombo(
                id = ComboId.COMPOUND_SNOWBALL,
                bonusPowerK = bonusP,
                addMult = 0.0,
                multiplyMult = mul,
            )
            steps += CascadeStep(
                label = if (isTriple) "大役：${ComboId.COMPOUND_SNOWBALL.title}（3連）！" else "役：${ComboId.COMPOUND_SNOWBALL.title}！",
                deltaText = "+${bonusP}k ＆ 倍率 ×${formatMult(mul)}",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
                isCrit = true,
            )
        }

        // Combo 4: Diversified Portfolio (3 distinct categories, NOT double-dipping with Debt Leverage!)
        if (distinctCategories >= 3 && !triggeredDebtLeverage) {
            val isGoldenDiversified = cashCount == 0
            runningPower += 40
            runningMult += 1.2
            if (isGoldenDiversified) {
                runningMult *= 1.38
            }
            triggeredCombos += TriggeredCombo(
                id = ComboId.DIVERSIFIED,
                bonusPowerK = 40,
                addMult = 1.2,
                multiplyMult = if (isGoldenDiversified) 1.38 else 1.0,
                extraSummary = if (isGoldenDiversified) "黄金分散 ×1.38" else null,
            )
            steps += CascadeStep(
                label = if (isGoldenDiversified) "役：黄金${ComboId.DIVERSIFIED.title}！" else "役：${ComboId.DIVERSIFIED.title}！",
                deltaText = if (isGoldenDiversified) "+40k ＆ +1.2x ＆ ×1.38" else "+40k ＆ +1.2x",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
                isCrit = isGoldenDiversified,
            )
        }

        // Combo 5: Human Capital Boost (2+ Skills = ×1.65 & +14k salary, 3 Skills = ×2.25 & +24k salary!)
        if (skillCount >= 2) {
            val isTriple = skillCount >= 3
            val salGain = if (isTriple) 24 else 14
            val mul = if (isTriple) 2.25 else 1.65
            permanentSalaryDeltaK += salGain
            runningMult *= mul
            triggeredCombos += TriggeredCombo(
                id = ComboId.HUMAN_CAPITAL,
                bonusPowerK = 0,
                addMult = 0.0,
                multiplyMult = mul,
                extraSummary = "永続給与+${salGain}k",
            )
            steps += CascadeStep(
                label = if (isTriple) "大役：${ComboId.HUMAN_CAPITAL.title}（3連）！" else "役：${ComboId.HUMAN_CAPITAL.title}！",
                deltaText = "倍率 ×${formatMult(mul)} ＆ 永続給与+${salGain}k",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
                isCrit = true,
            )
        }

        // Combo 6: Smart Living (Cash + Skill/Finance)
        if (cashCount >= 1 && (skillCount >= 1 || financeCount >= 1)) {
            restoreDiscardCount += 1
            nextHandBoostPct += 50
            runningMult += 1.0
            triggeredCombos += TriggeredCombo(
                id = ComboId.SMART_LIVING,
                bonusPowerK = 0,
                addMult = 1.0,
                multiplyMult = 1.0,
                extraSummary = "引き直し+1 ＆ 次手+50%",
            )
            steps += CascadeStep(
                label = "役：${ComboId.SMART_LIVING.title}！",
                deltaText = "+1.0x ＆ 次手+50%",
                runningPowerK = runningPower,
                runningMult = runningMult,
                isComboBanner = true,
            )
        }

        // 3. Economic Weather / Boss Rules (Strategic Counters & Spotlights!)
        val weather = state.waveConfig.weather
        when (weather.effectType) {
            WeatherEffectType.YEN_DEPRECIATION -> {
                if (realGoldCount >= 1) {
                    runningMult += 0.9
                    steps += CascadeStep(
                        label = "相場追い風：${weather.title}",
                        deltaText = "+0.9x",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                    )
                }
            }
            WeatherEffectType.RATE_HIKE_SHOCK -> {
                val hasSafeBond = selectedCards.any { it.def.effect == CardEffect.SAFE_BOND_FLOOR }
                if (hasSafeBond) {
                    runningMult += 1.0
                    steps += CascadeStep(
                        label = "利上げ耐性：物価連動国債！",
                        deltaText = "+1.0x",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                        isCrit = true,
                    )
                }
                if (hasDebtCard && RelicId.LEVERAGE_MASTER !in relicIds) {
                    val ratePenalty = if (state.character.id == CharacterId.FAMILY_PLANNER) 0.85 else 0.65
                    runningMult = (runningMult * ratePenalty).coerceAtLeast(0.5)
                    steps += CascadeStep(
                        label = "利上げ直撃：${weather.title}",
                        deltaText = "借金コスト増 ×${formatMult(ratePenalty)}",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                    )
                }
            }
            WeatherEffectType.SHUNTO_WAGE_WAVE -> {
                if (skillCount >= 1) {
                    val wageBonus = skillCount * 35
                    runningPower += wageBonus
                    runningMult += 0.6
                    steps += CascadeStep(
                        label = "相場追い風：${weather.title}",
                        deltaText = "+${wageBonus}k ＆ +0.6x",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                    )
                }
            }
            WeatherEffectType.BUBBLE_SURGE -> {
                if (stockCount >= 2) {
                    runningMult *= 1.35
                    steps += CascadeStep(
                        label = "相場追い風：${weather.title}",
                        deltaText = "倍率 ×1.35",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                        isCrit = true,
                    )
                }
            }
            WeatherEffectType.CASH_MELTDOWN,
            WeatherEffectType.ENERGY_BOSS_SHOCK,
            WeatherEffectType.HYPER_INFLATION_BOSS -> {
                val retentionPerCash = when (weather.effectType) {
                    WeatherEffectType.CASH_MELTDOWN -> 0.88
                    WeatherEffectType.ENERGY_BOSS_SHOCK -> 0.82
                    else -> 0.76
                }
                val unplayedCash = remainingInHand.count { it.def.effect == CardEffect.MELTS_WITH_CPI }
                if (unplayedCash > 0) {
                    val factor = retentionPerCash.pow(unplayedCash)
                    runningMult = (runningMult * factor).coerceAtLeast(0.4)
                    steps += CascadeStep(
                        label = "現金溶解（手札に現金${unplayedCash}枚）",
                        deltaText = "最終倍率 ×${formatMult(factor)}",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                    )
                }
                if (weather.effectType == WeatherEffectType.HYPER_INFLATION_BOSS && triggeredCombos.isEmpty()) {
                    runningMult = (runningMult * 0.65).coerceAtLeast(0.4)
                    steps += CascadeStep(
                        label = "大ボス威圧：無役ペナルティ！",
                        deltaText = "倍率 ×0.65",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                    )
                }
            }
            WeatherEffectType.CALM_GROWTH -> Unit
        }

        // 4. Relics Cascade (each owned relic fires in sequence!)
        for (relic in state.relics) {
            when (relic.id) {
                RelicId.YEN_WEAK_BOOSTER -> {
                    if (realGoldCount >= 1) {
                        val add = realGoldCount * 0.85
                        runningMult += add
                        steps += CascadeStep(
                            label = "お守り：${relic.name}",
                            deltaText = "+${formatMult(add)}x",
                            runningPowerK = runningPower,
                            runningMult = runningMult,
                            sourceRelicId = relic.id,
                            isCrit = true,
                        )
                    }
                }
                RelicId.SHUNTO_MEGAPHONE -> {
                    if (skillCount >= 1) {
                        val pAdd = skillCount * 28
                        val mAdd = skillCount * 0.4
                        runningPower += pAdd
                        runningMult += mAdd
                        steps += CascadeStep(
                            label = "お守り：${relic.name}",
                            deltaText = "+${pAdd}k ＆ +${formatMult(mAdd)}x",
                            runningPowerK = runningPower,
                            runningMult = runningMult,
                            sourceRelicId = relic.id,
                            isCrit = skillCount >= 2,
                        )
                    }
                }
                RelicId.CPI_SHIELD -> {
                    val cpiAdd = (22.0 + (cpi - 1.0).coerceAtLeast(0.0) * 16.0).roundToInt().coerceAtMost(110)
                    runningPower += cpiAdd
                    steps += CascadeStep(
                        label = "お守り：${relic.name}",
                        deltaText = "+${cpiAdd}k",
                        runningPowerK = runningPower,
                        runningMult = runningMult,
                        sourceRelicId = relic.id,
                    )
                }
                RelicId.LEVERAGE_MASTER -> {
                    if (financeCount >= 1) {
                        runningMult += 0.9
                        steps += CascadeStep(
                            label = "お守り：${relic.name}",
                            deltaText = "+0.9x",
                            runningPowerK = runningPower,
                            runningMult = runningMult,
                            sourceRelicId = relic.id,
                            isCrit = true,
                        )
                    }
                }
                RelicId.DIVIDEND_FOUNTAIN -> {
                    if (stockCount >= 2) {
                        coinsEarned += 2
                        runningMult += 0.9
                        steps += CascadeStep(
                            label = "お守り：${relic.name}",
                            deltaText = "+0.9x ＆ +2コイン",
                            runningPowerK = runningPower,
                            runningMult = runningMult,
                            sourceRelicId = relic.id,
                            isCrit = true,
                        )
                    }
                }
                RelicId.LAW_OF_72_GLASSES -> {
                    if (runningMult >= 3.5) {
                        runningMult *= 1.4
                        steps += CascadeStep(
                            label = "お守り：${relic.name}",
                            deltaText = "倍率爆発 ×1.4!!",
                            runningPowerK = runningPower,
                            runningMult = runningMult,
                            sourceRelicId = relic.id,
                            isCrit = true,
                        )
                    }
                }
                else -> Unit
            }
        }

        val finalScoreK = (runningPower.toDouble() * runningMult).roundToInt().coerceAtLeast(1)
        return ComboEvaluation(
            selectedCards = selectedCards,
            triggeredCombos = triggeredCombos,
            finalPowerK = runningPower,
            finalMult = runningMult,
            totalScoreK = finalScoreK,
            coinsEarned = coinsEarned,
            permanentSalaryDeltaK = permanentSalaryDeltaK,
            restoreDiscardCount = restoreDiscardCount,
            nextHandBoostPct = nextHandBoostPct,
            steps = steps,
        )
    }

    fun applyPlayResult(
        state: DeckRunState,
        eval: ComboEvaluation,
        random: Random = Random.Default,
    ): DeckRunState {
        val playedIds = eval.selectedCards.map { it.instanceId }.toSet()

        // Apply permanent compound growth to any played COMPOUND_GROWTH cards
        val grownIds = eval.selectedCards
            .filter { it.def.effect == CardEffect.COMPOUND_GROWTH }
            .map { it.instanceId }
            .toSet()

        val updatedDeck = if (grownIds.isEmpty()) {
            state.deck
        } else {
            state.deck.map { card ->
                if (card.instanceId in grownIds) card.copy(bonusPowerK = card.bonusPowerK + 24) else card
            }
        }

        val playedUpdated = eval.selectedCards.map { card ->
            if (card.instanceId in grownIds) card.copy(bonusPowerK = card.bonusPowerK + 24) else card
        }

        val newAccumulated = state.accumulatedScoreK + eval.totalScoreK
        val newHandsRemaining = (state.handsRemaining - 1).coerceAtLeast(0)
        val newDiscardsRemaining = (state.discardsRemaining + eval.restoreDiscardCount).coerceAtMost(5)
        val newSalaryBonus = state.permanentSalaryBonusK + eval.permanentSalaryDeltaK
        val newBestHand = maxOf(state.bestSingleHandK, eval.totalScoreK)
        val newBestComboName = if (eval.totalScoreK >= state.bestSingleHandK && eval.triggeredCombos.isNotEmpty()) {
            eval.triggeredCombos.joinToString(" × ") { it.id.title }
        } else {
            state.bestComboName
        }
        val newTotalCombos = state.totalCombosTriggered + eval.triggeredCombos.size
        val newTotalRunScore = state.totalRunScore + eval.totalScoreK

        val clearedWave = newAccumulated >= state.waveConfig.quotaK

        if (clearedWave) {
            val unusedHandBonus = newHandsRemaining * 2
            val overkillBonus = if (newAccumulated >= (state.waveConfig.quotaK * 1.45).roundToInt()) 2 else 0
            val waveRewardTotal = state.waveConfig.rewardCoins + unusedHandBonus + overkillBonus + eval.coinsEarned
            val updatedCoins = state.coins + waveRewardTotal
            val rewardSummary = buildString {
                append("基本+${state.waveConfig.rewardCoins}")
                if (unusedHandBonus > 0) append(" / 残手+${unusedHandBonus}")
                if (overkillBonus > 0) append(" / 圧倒突破+${overkillBonus}")
                if (eval.coinsEarned > 0) append(" / カード+${eval.coinsEarned}")
            }

            // Apply COMPOUND_SNOWBALL relic growth to all STOCK cards on wave clear
            val postWaveDeck = if (state.relics.any { it.id == RelicId.COMPOUND_SNOWBALL }) {
                updatedDeck.map { card ->
                    if (card.def.category == CardCategory.STOCK) card.copy(bonusPowerK = card.bonusPowerK + 18) else card
                }
            } else {
                updatedDeck
            }

            val updatedWaveScores = state.waveClearScoresK + newAccumulated

            if (state.currentWave >= state.totalWaves) {
                return state.copy(
                    runPhase = DeckRunPhase.VICTORY,
                    accumulatedScoreK = newAccumulated,
                    handsRemaining = newHandsRemaining,
                    coins = updatedCoins,
                    deck = postWaveDeck,
                    permanentSalaryBonusK = newSalaryBonus,
                    selectedInstanceIds = emptyList(),
                    previewEval = null,
                    isAnimatingPlay = false,
                    activeCascadeSteps = emptyList(),
                    activeCascadeIndex = -1,
                    lastResolvedScoreK = eval.totalScoreK,
                    lastWaveRewardSummary = rewardSummary,
                    totalRunScore = newTotalRunScore + (newHandsRemaining * 150) + 1000,
                    bestSingleHandK = newBestHand,
                    bestComboName = newBestComboName,
                    totalCombosTriggered = newTotalCombos,
                    waveClearScoresK = updatedWaveScores,
                )
            } else {
                val baseShopState = state.copy(
                    runPhase = DeckRunPhase.SHOP,
                    accumulatedScoreK = newAccumulated,
                    handsRemaining = newHandsRemaining,
                    coins = updatedCoins,
                    deck = postWaveDeck,
                    permanentSalaryBonusK = newSalaryBonus,
                    waveBonusMult = 0.0,
                    nextHandBonusPct = 0,
                    selectedInstanceIds = emptyList(),
                    previewEval = null,
                    isAnimatingPlay = false,
                    activeCascadeSteps = emptyList(),
                    activeCascadeIndex = -1,
                    lastResolvedScoreK = eval.totalScoreK,
                    lastWaveRewardSummary = rewardSummary,
                    shredUsedInShop = false,
                    rerollCountInShop = 0,
                    totalRunScore = newTotalRunScore + (newHandsRemaining * 120),
                    bestSingleHandK = newBestHand,
                    bestComboName = newBestComboName,
                    totalCombosTriggered = newTotalCombos,
                    waveClearScoresK = updatedWaveScores,
                )
                return populateShopOffers(baseShopState, random)
            }
        }

        // Wave not yet cleared: check if out of hands (Defeat!)
        if (newHandsRemaining <= 0) {
            return state.copy(
                runPhase = DeckRunPhase.DEFEAT,
                accumulatedScoreK = newAccumulated,
                handsRemaining = 0,
                coins = state.coins + eval.coinsEarned,
                deck = updatedDeck,
                permanentSalaryBonusK = newSalaryBonus,
                selectedInstanceIds = emptyList(),
                previewEval = null,
                isAnimatingPlay = false,
                activeCascadeSteps = emptyList(),
                activeCascadeIndex = -1,
                lastResolvedScoreK = eval.totalScoreK,
                totalRunScore = newTotalRunScore,
                bestSingleHandK = newBestHand,
                bestComboName = newBestComboName,
                totalCombosTriggered = newTotalCombos,
                waveClearScoresK = state.waveClearScoresK + newAccumulated,
            )
        }

        // Draw replacement cards up to maxHandSize
        val remainingHand = state.hand.filterNot { it.instanceId in playedIds }
        val newDiscard = state.discardPile + playedUpdated
        val drawNeed = (state.maxHandSize - remainingHand.size).coerceAtLeast(0)
        val (drawn, nextDrawPile, nextDiscardPile) = drawCards(state.drawPile, newDiscard, drawNeed, random)

        return state.copy(
            accumulatedScoreK = newAccumulated,
            handsRemaining = newHandsRemaining,
            discardsRemaining = newDiscardsRemaining,
            coins = state.coins + eval.coinsEarned,
            deck = updatedDeck,
            drawPile = nextDrawPile,
            hand = remainingHand + drawn,
            discardPile = nextDiscardPile,
            selectedInstanceIds = emptyList(),
            permanentSalaryBonusK = newSalaryBonus,
            nextHandBonusPct = eval.nextHandBoostPct,
            previewEval = null,
            isAnimatingPlay = false,
            activeCascadeSteps = emptyList(),
            activeCascadeIndex = -1,
            lastResolvedScoreK = eval.totalScoreK,
            totalRunScore = newTotalRunScore,
            bestSingleHandK = newBestHand,
            bestComboName = newBestComboName,
            totalCombosTriggered = newTotalCombos,
        )
    }

    fun discardSelected(
        state: DeckRunState,
        random: Random = Random.Default,
    ): DeckRunState {
        if (state.runPhase != DeckRunPhase.BATTLE || state.isAnimatingPlay) return state
        if (state.selectedInstanceIds.isEmpty()) return state

        val isFreeDiscard = state.character.id == CharacterId.FREELANCE_CREATOR && !state.freeDiscardUsedThisWave
        if (!isFreeDiscard && state.discardsRemaining <= 0) return state

        val selectedSet = state.selectedInstanceIds.toSet()
        val discardedNow = state.hand.filter { it.instanceId in selectedSet }
        val remainingHand = state.hand.filterNot { it.instanceId in selectedSet }

        val cashDiscardedCount = discardedNow.count { it.def.category == CardCategory.CASH }
        val hasCashShredder = state.relics.any { it.id == RelicId.CASH_SHREDDER }
        val hasBargainHunter = state.relics.any { it.id == RelicId.BARGAIN_HUNTER }

        val bonusMultGain = if (hasCashShredder && cashDiscardedCount > 0) cashDiscardedCount * 0.7 else 0.0
        val bonusCoinGain = if (hasBargainHunter) 1 else 0

        val (drawn, nextDrawPile, nextDiscardPile) = drawCards(
            drawPile = state.drawPile,
            discardPile = state.discardPile + discardedNow,
            count = (state.maxHandSize - remainingHand.size).coerceAtLeast(0),
            random = random,
        )

        return state.copy(
            discardsRemaining = if (isFreeDiscard) state.discardsRemaining else (state.discardsRemaining - 1).coerceAtLeast(0),
            freeDiscardUsedThisWave = state.freeDiscardUsedThisWave || isFreeDiscard,
            coins = state.coins + bonusCoinGain,
            waveBonusMult = state.waveBonusMult + bonusMultGain,
            drawPile = nextDrawPile,
            hand = remainingHand + drawn,
            discardPile = nextDiscardPile,
            selectedInstanceIds = emptyList(),
            previewEval = null,
        )
    }

    fun populateShopOffers(
        state: DeckRunState,
        random: Random = Random.Default,
    ): DeckRunState {
        // Weight rarer cards higher in later waves
        val weightedPool = DeckContentCatalog.shopCardPool.flatMap { card ->
            val weight = when (card.rarity) {
                CardRarity.COMMON -> 3
                CardRarity.RARE -> if (state.currentWave >= 2) 3 else 1
                CardRarity.EPIC -> if (state.currentWave >= 4) 2 else 1
            }
            List(weight) { card }
        }
        val pickedCards = mutableListOf<DeckCardDef>()
        var guard = 0
        while (pickedCards.size < 3 && guard < 40) {
            guard++
            val candidate = weightedPool[random.nextInt(weightedPool.size)]
            if (pickedCards.none { it.id == candidate.id }) {
                pickedCards += candidate
            }
        }
        val cardOffers = pickedCards.mapIndexed { idx, def ->
            ShopOfferCard(offerId = idx, cardDef = def, cost = def.shopCost)
        }

        val ownedRelicIds = state.relics.map { it.id }.toSet()
        val availableRelics = DeckContentCatalog.allRelics.filterNot { it.id in ownedRelicIds }
        val relicOffers = availableRelics.shuffled(random).take(2).mapIndexed { idx, relic ->
            ShopOfferRelic(offerId = idx, relic = relic, cost = relic.shopCost)
        }

        return state.copy(
            shopCards = cardOffers,
            shopRelics = relicOffers,
        )
    }

    fun buyShopCard(state: DeckRunState, offerId: Int): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        val offer = state.shopCards.find { it.offerId == offerId } ?: return state
        if (offer.purchased || state.coins < offer.cost) return state

        val newCard = CardInstance(instanceId = state.nextCardInstanceId, def = offer.cardDef)
        return state.copy(
            coins = state.coins - offer.cost,
            deck = state.deck + newCard,
            nextCardInstanceId = state.nextCardInstanceId + 1,
            shopCards = state.shopCards.map { if (it.offerId == offerId) it.copy(purchased = true) else it },
        )
    }

    fun buyShopRelic(state: DeckRunState, offerId: Int): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        if (state.relics.size >= MAX_RELIC_SLOTS) return state
        val offer = state.shopRelics.find { it.offerId == offerId } ?: return state
        if (offer.purchased || state.coins < offer.cost) return state

        return state.copy(
            coins = state.coins - offer.cost,
            relics = state.relics + offer.relic,
            shopRelics = state.shopRelics.map { if (it.offerId == offerId) it.copy(purchased = true) else it },
        )
    }

    fun sellOwnedRelic(state: DeckRunState, relicId: RelicId): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        val owned = state.relics.find { it.id == relicId } ?: return state
        val refund = (owned.shopCost / 2).coerceAtLeast(2)
        return state.copy(
            coins = state.coins + refund,
            relics = state.relics.filterNot { it.id == relicId },
        )
    }

    fun rerollShop(state: DeckRunState, random: Random = Random.Default): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        val cost = state.rerollCost
        if (state.coins < cost) return state
        val updated = state.copy(
            coins = state.coins - cost,
            rerollCountInShop = state.rerollCountInShop + 1,
        )
        return populateShopOffers(updated, random)
    }

    fun shredDeckCard(state: DeckRunState, instanceId: Int): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        if (state.shredUsedInShop || state.coins < state.shredCost) return state
        if (state.deck.size <= MIN_DECK_SIZE) return state
        val target = state.deck.find { it.instanceId == instanceId } ?: return state

        return state.copy(
            coins = state.coins - state.shredCost,
            deck = state.deck.filterNot { it.instanceId == instanceId },
            shredUsedInShop = true,
            cashCardsShredded = state.cashCardsShredded + if (target.def.category == CardCategory.CASH) 1 else 0,
        )
    }

    fun advanceToNextWave(
        state: DeckRunState,
        random: Random = Random.Default,
    ): DeckRunState {
        if (state.runPhase != DeckRunPhase.SHOP) return state
        val waves = DeckContentCatalog.buildCampaignWaves(state.scenario.id)
        val nextWaveNum = (state.currentWave + 1).coerceAtMost(waves.size)
        val nextWaveConfig = waves[nextWaveNum - 1]
        val followingWave = waves.getOrNull(nextWaveNum)

        val extraDiscards = if (state.relics.any { it.id == RelicId.BARGAIN_HUNTER }) 1 else 0
        val shuffled = state.deck.shuffled(random)
        val initialHand = shuffled.take(state.maxHandSize)
        val initialDraw = shuffled.drop(state.maxHandSize)

        return state.copy(
            runPhase = DeckRunPhase.BATTLE,
            currentWave = nextWaveNum,
            waveConfig = nextWaveConfig,
            nextWaveConfig = followingWave,
            accumulatedScoreK = 0,
            handsRemaining = BASE_HANDS_PER_WAVE,
            discardsRemaining = BASE_DISCARDS_PER_WAVE + extraDiscards,
            freeDiscardUsedThisWave = false,
            drawPile = initialDraw,
            hand = initialHand,
            discardPile = emptyList(),
            selectedInstanceIds = emptyList(),
            waveBonusMult = 0.0,
            nextHandBonusPct = 0,
            previewEval = null,
            activeCascadeSteps = emptyList(),
            activeCascadeIndex = -1,
            lastResolvedScoreK = 0,
            isAnimatingPlay = false,
            lastWaveRewardSummary = null,
            waveCpiHistory = state.waveCpiHistory + nextWaveConfig.cpiMultiplier,
        )
    }

    fun drawCards(
        drawPile: List<CardInstance>,
        discardPile: List<CardInstance>,
        count: Int,
        random: Random = Random.Default,
    ): Triple<List<CardInstance>, List<CardInstance>, List<CardInstance>> {
        val currentDraw = drawPile.toMutableList()
        val currentDiscard = discardPile.toMutableList()
        val drawn = mutableListOf<CardInstance>()

        repeat(count) {
            if (currentDraw.isEmpty() && currentDiscard.isNotEmpty()) {
                currentDraw.addAll(currentDiscard.shuffled(random))
                currentDiscard.clear()
            }
            if (currentDraw.isNotEmpty()) {
                drawn += currentDraw.removeAt(0)
            }
        }
        return Triple(drawn, currentDraw, currentDiscard)
    }

    fun computeDeckRunRank(run: DeckRunState): String {
        if (run.runPhase != DeckRunPhase.VICTORY) return "D"
        val finalQuota = run.waveConfig.quotaK.coerceAtLeast(1)
        val overkillRatio = run.accumulatedScoreK.toDouble() / finalQuota.toDouble()
        return when {
            run.bestSingleHandK >= 3000 || (overkillRatio >= 1.35 && run.totalCombosTriggered >= 10) -> "S"
            run.bestSingleHandK >= 1600 || run.totalCombosTriggered >= 7 -> "A"
            else -> "B"
        }
    }

    fun formatMult(mult: Double): String {
        val rounded = (mult * 10.0).roundToInt() / 10.0
        return String.format(Locale.JAPAN, "%.1f", rounded)
    }
}
