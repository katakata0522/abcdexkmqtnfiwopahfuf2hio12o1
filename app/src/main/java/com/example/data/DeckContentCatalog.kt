package com.example.data

import com.example.model.CardCategory
import com.example.model.CardEffect
import com.example.model.CardRarity
import com.example.model.CharacterId
import com.example.model.ComboId
import com.example.model.DeckCardDef
import com.example.model.EconomicRelic
import com.example.model.EconomicWeather
import com.example.model.RelicId
import com.example.model.ScenarioId
import com.example.model.WaveConfig
import com.example.model.WeatherEffectType

object DeckContentCatalog {

    // ------------------------------------------------------------------
    // 24+ Synergistic Economic Cards across 5 distinct categories
    // ------------------------------------------------------------------
    val cashVault = DeckCardDef(
        id = "cash_vault",
        name = "タンス預金",
        category = CardCategory.CASH,
        rarity = CardRarity.COMMON,
        basePowerK = 48,
        addMult = 0.0,
        shopCost = 2,
        shortRule = "CPI上昇で実質パワーが溶ける",
        economicLesson = "額面は減らなくても、物価が上がると現金の購買力は確実に目減りします。",
        effect = CardEffect.MELTS_WITH_CPI,
    )

    val cashOrdinary = DeckCardDef(
        id = "cash_ordinary",
        name = "普通預金",
        category = CardCategory.CASH,
        rarity = CardRarity.COMMON,
        basePowerK = 54,
        addMult = 0.1,
        shopCost = 2,
        shortRule = "低金利。CPI上昇でパワー減少",
        economicLesson = "普通預金の金利は物価上昇に追いつきにくく、実質価値が下がりがちです。",
        effect = CardEffect.MELTS_WITH_CPI,
    )

    val cashBargain = DeckCardDef(
        id = "cash_bargain",
        name = "特売まとめ買い",
        category = CardCategory.CASH,
        rarity = CardRarity.COMMON,
        basePowerK = 45,
        addMult = 0.5,
        shopCost = 4,
        shortRule = "次手のパワー+45%・引き直し+1",
        economicLesson = "値上げ前のまとめ買いは短期的な家計防衛として強力な一手です。",
        effect = CardEffect.NEXT_HAND_BOOST,
    )

    val stockIndex = DeckCardDef(
        id = "stock_index",
        name = "全世界インデックス",
        category = CardCategory.STOCK,
        rarity = CardRarity.COMMON,
        basePowerK = 60,
        addMult = 0.6,
        shopCost = 4,
        shortRule = "安定成長。株式コンボの要",
        economicLesson = "世界中の企業に分散投資すると、インフレ時の価格転嫁の恩恵を受けやすくなります。",
        effect = CardEffect.NONE,
    )

    val stockDividend = DeckCardDef(
        id = "stock_dividend",
        name = "高配当バリュー株",
        category = CardCategory.STOCK,
        rarity = CardRarity.COMMON,
        basePowerK = 52,
        addMult = 0.6,
        shopCost = 5,
        shortRule = "発動時コイン+2獲得！",
        economicLesson = "インフレ下でも現金収入を生み出す高配当株はキャッシュフローを支えます。",
        effect = CardEffect.SIDE_HUSTLE_COIN,
    )

    val stockCompound = DeckCardDef(
        id = "stock_compound",
        name = "複利つみたてNISA",
        category = CardCategory.STOCK,
        rarity = CardRarity.RARE,
        basePowerK = 46,
        addMult = 0.7,
        shopCost = 6,
        shortRule = "使うたび永続パワー+24k成長！",
        economicLesson = "時間を味方につけた複利運用は、後半になるほど雪だるま式に力を発揮します。",
        effect = CardEffect.COMPOUND_GROWTH,
    )

    val stockPricingPower = DeckCardDef(
        id = "stock_pricing",
        name = "価格転嫁ブランド株",
        category = CardCategory.STOCK,
        rarity = CardRarity.RARE,
        basePowerK = 52,
        addMult = 0.4,
        shopCost = 6,
        shortRule = "パワーが現在CPI倍に比例成長！",
        economicLesson = "強いブランドを持つ企業は値上げしても売上が落ちず、インフレに強い特性があります。",
        effect = CardEffect.SCALES_WITH_CPI,
    )

    val stockAiMega = DeckCardDef(
        id = "stock_ai_mega",
        name = "AIグロース大相場",
        category = CardCategory.STOCK,
        rarity = CardRarity.EPIC,
        basePowerK = 60,
        addMult = 0.5,
        multFactor = 1.45,
        shopCost = 8,
        shortRule = "倍率 ×1.45！他の高火力カードをコピー",
        economicLesson = "技術革新を牽引する成長株は高いリターンを生みますが、利上げ局面では値動きが荒れます。",
        effect = CardEffect.COPY_HIGHEST_POWER,
    )

    val goldBar = DeckCardDef(
        id = "gold_bar",
        name = "ゴールド延べ棒",
        category = CardCategory.REAL_GOLD,
        rarity = CardRarity.COMMON,
        basePowerK = 44,
        addMult = 0.3,
        shopCost = 5,
        shortRule = "CPI上昇に応じて倍率を大きく加算（最大+4.2x）",
        economicLesson = "金（ゴールド）は通貨の価値が下がるインフレ局面で強い防衛力を発揮します。",
        effect = CardEffect.CPI_TO_MULT,
    )

    val realEstateApt = DeckCardDef(
        id = "real_estate",
        name = "都心マンション頭金",
        category = CardCategory.REAL_GOLD,
        rarity = CardRarity.RARE,
        basePowerK = 54,
        addMult = 0.6,
        shopCost = 6,
        shortRule = "CPI連動成長！借金と合わせると強力",
        economicLesson = "不動産は実物資産。インフレ時に家賃や物件価格が上がりやすく、借金との相性が抜群です。",
        effect = CardEffect.SCALES_WITH_CPI,
    )

    val goldCoin = DeckCardDef(
        id = "gold_coin",
        name = "外貨・金ETF",
        category = CardCategory.REAL_GOLD,
        rarity = CardRarity.COMMON,
        basePowerK = 48,
        addMult = 0.7,
        shopCost = 4,
        shortRule = "円安・物価高の波で輝く盾",
        economicLesson = "円以外の資産を持つことで、円安による輸入物価高騰のダメージを相殺できます。",
        effect = CardEffect.NONE,
    )

    val commodityEnergy = DeckCardDef(
        id = "commodity_energy",
        name = "資源・エネルギー株",
        category = CardCategory.REAL_GOLD,
        rarity = CardRarity.RARE,
        basePowerK = 54,
        addMult = 0.5,
        shopCost = 6,
        shortRule = "CPI 1.8倍以上で最終倍率 ×1.55！",
        economicLesson = "原油や資源価格の高騰は生活コストを上げますが、資源資産を持てば追い風に変えられます。",
        effect = CardEffect.HIGH_CPI_MULTIPLIER,
    )

    val realArtWatch = DeckCardDef(
        id = "real_antique",
        name = "希少ヴィンテージ資産",
        category = CardCategory.REAL_GOLD,
        rarity = CardRarity.EPIC,
        basePowerK = 62,
        addMult = 0.7,
        multFactor = 1.4,
        shopCost = 8,
        shortRule = "CPI連動成長 ＆ 倍率 ×1.4！",
        economicLesson = "供給量が限られた希少な実物資産は、紙幣が増える局面で価値を保ちやすくなります。",
        effect = CardEffect.SCALES_WITH_CPI,
    )

    val skillStudy = DeckCardDef(
        id = "skill_study",
        name = "リスキリング資格",
        category = CardCategory.SKILL,
        rarity = CardRarity.COMMON,
        basePowerK = 46,
        addMult = 0.5,
        shopCost = 4,
        shortRule = "永続ベース給与 +12k（全スキル強化）",
        economicLesson = "自分の市場価値を上げる自己投資は、インフレに負けない最高の資産です。",
        effect = CardEffect.PERMANENT_SALARY_BOOST,
    )

    val skillSideHustle = DeckCardDef(
        id = "skill_side_hustle",
        name = "週末クリエイター副業",
        category = CardCategory.SKILL,
        rarity = CardRarity.COMMON,
        basePowerK = 44,
        addMult = 0.6,
        shopCost = 4,
        shortRule = "発動時コイン+2 ＆ スキル強化",
        economicLesson = "本業以外の収入源を持つと、急な値上げにも柔軟に対応できます。",
        effect = CardEffect.SIDE_HUSTLE_COIN,
    )

    val skillWageNegotiation = DeckCardDef(
        id = "skill_negotiation",
        name = "春闘・昇給交渉",
        category = CardCategory.SKILL,
        rarity = CardRarity.RARE,
        basePowerK = 54,
        addMult = 0.9,
        shopCost = 6,
        shortRule = "永続給与+12k ＆ 引き直し+1回復",
        economicLesson = "物価上昇に見合った賃上げを勝ち取ることは、購買力を守る王道です。",
        effect = CardEffect.RESTORE_DISCARD,
    )

    val skillGlobalCareer = DeckCardDef(
        id = "skill_global",
        name = "外貨稼ぎリモート転職",
        category = CardCategory.SKILL,
        rarity = CardRarity.EPIC,
        basePowerK = 66,
        addMult = 1.2,
        multFactor = 1.4,
        shopCost = 8,
        shortRule = "CPI連動成長 ＆ 倍率 ×1.4！",
        economicLesson = "海外水準の報酬を得るスキルがあれば、円安インフレをむしろチャンスに変えられます。",
        effect = CardEffect.SCALES_WITH_CPI,
    )

    val financeFixedLoan = DeckCardDef(
        id = "finance_fixed_loan",
        name = "固定金利ローン",
        category = CardCategory.FINANCE,
        rarity = CardRarity.COMMON,
        basePowerK = 64,
        addMult = 0.3,
        shopCost = 4,
        shortRule = "高火力！金・実物と組むと債務圧縮×1.85（利上げに注意）",
        economicLesson = "固定金利で借りたお金は、インフレが進むと実質的な返済負担が軽くなります。",
        effect = CardEffect.DEBT_LEVERAGE,
    )

    val financeInflationBond = DeckCardDef(
        id = "finance_tips_bond",
        name = "物価連動国債",
        category = CardCategory.FINANCE,
        rarity = CardRarity.COMMON,
        basePowerK = 52,
        addMult = 0.8,
        shopCost = 5,
        shortRule = "CPI連動成長！利上げ天候では逆に +1.0x",
        economicLesson = "物価連動国債はCPIに合わせて元本が増える設計で、インフレと利上げの揺れを和らげます。",
        effect = CardEffect.SAFE_BOND_FLOOR,
    )

    val financeRefinance = DeckCardDef(
        id = "finance_refinance",
        name = "固定費リバランス",
        category = CardCategory.FINANCE,
        rarity = CardRarity.COMMON,
        basePowerK = 44,
        addMult = 0.6,
        shopCost = 4,
        shortRule = "引き直し +1回回復＆次手パワー+40%",
        economicLesson = "通信費や保険など固定費を見直すと、毎月の家計に永続的な余力が生まれます。",
        effect = CardEffect.RESTORE_DISCARD,
    )

    val financeMarginBoost = DeckCardDef(
        id = "finance_leverage_x",
        name = "インフレ・レバレッジ",
        category = CardCategory.FINANCE,
        rarity = CardRarity.RARE,
        basePowerK = 56,
        addMult = 0.6,
        multFactor = 1.4,
        shopCost = 7,
        shortRule = "倍率 ×1.4！実物資産と組んで爆発（利上げに弱い）",
        economicLesson = "借入と実物資産の組み合わせはハイリターンですが、急激な金利上昇には備えが必要です。",
        effect = CardEffect.DEBT_LEVERAGE,
    )

    val financeHedgeFund = DeckCardDef(
        id = "finance_hedge",
        name = "マクロ経済ヘッジ",
        category = CardCategory.FINANCE,
        rarity = CardRarity.EPIC,
        basePowerK = 54,
        addMult = 0.8,
        multFactor = 1.45,
        shopCost = 8,
        shortRule = "他カードの最大パワーをコピー＆×1.45！",
        economicLesson = "景気や金利の転換点を先読みして資産を入れ替えると、危機を利益へ変えられます。",
        effect = CardEffect.COPY_HIGHEST_POWER,
    )

    val shopCardPool: List<DeckCardDef> = listOf(
        cashBargain,
        stockIndex,
        stockDividend,
        stockCompound,
        stockPricingPower,
        stockAiMega,
        goldBar,
        realEstateApt,
        goldCoin,
        commodityEnergy,
        realArtWatch,
        skillStudy,
        skillSideHustle,
        skillWageNegotiation,
        skillGlobalCareer,
        financeFixedLoan,
        financeInflationBond,
        financeRefinance,
        financeMarginBoost,
        financeHedgeFund,
    )

    fun starterDeckFor(characterId: CharacterId): List<DeckCardDef> = when (characterId) {
        CharacterId.YOUNG_WORKER -> listOf(
            cashVault, cashVault, cashOrdinary,
            skillStudy, skillStudy, skillSideHustle,
            stockIndex, stockIndex,
            goldBar,
            financeRefinance,
        )
        CharacterId.FAMILY_PLANNER -> listOf(
            cashVault, cashVault, cashOrdinary,
            financeFixedLoan, financeFixedLoan, financeInflationBond,
            realEstateApt, goldCoin,
            stockIndex,
            skillStudy,
        )
        CharacterId.FREELANCE_CREATOR -> listOf(
            cashVault, cashVault, cashOrdinary, cashBargain,
            stockIndex, stockDividend, stockCompound,
            goldBar,
            skillSideHustle,
            financeFixedLoan,
        )
    }

    fun starterDeckSummary(characterId: CharacterId): String = when (characterId) {
        CharacterId.YOUNG_WORKER -> "スキル成長・人的資本デッキ（10枚）"
        CharacterId.FAMILY_PLANNER -> "固定ローン×不動産レバレッジ型（10枚）"
        CharacterId.FREELANCE_CREATOR -> "手札回転×株式複利コンボ型（10枚）"
    }

    fun deckPassiveDescription(characterId: CharacterId): String = when (characterId) {
        CharacterId.YOUNG_WORKER -> "スキルカードを発動するたび、永続ベース給与がさらに +4k 成長！"
        CharacterId.FAMILY_PLANNER -> "初期資金 +2コイン ＆「インフレ債務圧縮」倍率 ×1.25＆利上げ逆風を軽減！"
        CharacterId.FREELANCE_CREATOR -> "手札上限 +1枚（6枚ドロー）＆ 毎Wave最初の引き直しが無料！"
    }

    // ------------------------------------------------------------------
    // 10 Engine-Breaking Economic Relics
    // ------------------------------------------------------------------
    val allRelics: List<EconomicRelic> = listOf(
        EconomicRelic(
            id = RelicId.COMPOUND_SNOWBALL,
            name = "複利の雪だるま",
            shortEffect = "Wave突破ごとに全「株式」カードのパワー永続 +18k",
            economicMeaning = "長期の複利成長は後半になるほど圧倒的な差を生む。",
            shopCost = 6,
            rarity = CardRarity.RARE,
        ),
        EconomicRelic(
            id = RelicId.YEN_WEAK_BOOSTER,
            name = "円安ブースター",
            shortEffect = "「金・実物」カード1枚発動ごとに倍率 +0.85x",
            economicMeaning = "円安局面では外貨建ての金・実物資産が大きく値上がりする。",
            shopCost = 6,
            rarity = CardRarity.RARE,
        ),
        EconomicRelic(
            id = RelicId.SHUNTO_MEGAPHONE,
            name = "春闘メガホン",
            shortEffect = "「スキル」カード1枚発動ごとに基礎 +28k ＆ 倍率 +0.4x",
            economicMeaning = "賃上げ交渉力は物価上昇に対する最良の家計ディフェンス。",
            shopCost = 5,
            rarity = CardRarity.COMMON,
        ),
        EconomicRelic(
            id = RelicId.CASH_SHREDDER,
            name = "タンス預金シュレッダー",
            shortEffect = "現金カードを捨て札(引き直し)にするたび今Wave倍率 +0.7x",
            economicMeaning = "眠っている現金を素早く資産へ移す決断力がインフレ勝ちの鍵。",
            shopCost = 5,
            rarity = CardRarity.COMMON,
        ),
        EconomicRelic(
            id = RelicId.LAW_OF_72_GLASSES,
            name = "72の法則の眼鏡",
            shortEffect = "最終倍率が ×3.5 以上なら、突破パワーをさらに ×1.4！",
            economicMeaning = "複利と高倍率の掛け算は、一定ラインを超えると指数関数的に跳ねる。",
            shopCost = 8,
            rarity = CardRarity.EPIC,
        ),
        EconomicRelic(
            id = RelicId.CPI_SHIELD,
            name = "物価連動シールド",
            shortEffect = "毎手、現在CPIに応じた防衛パワーを加算（最大+110k）",
            economicMeaning = "物価に連動して伸びる仕組みを持つとインフレ自体が味方になる。",
            shopCost = 6,
            rarity = CardRarity.RARE,
        ),
        EconomicRelic(
            id = RelicId.LEVERAGE_MASTER,
            name = "固定金利の極意",
            shortEffect = "「金融」カード発動時、利上げデバフ無効＆倍率 +0.9x",
            economicMeaning = "低金利時代に金利を固定しておけば、後の利上げショックを無力化できる。",
            shopCost = 6,
            rarity = CardRarity.RARE,
        ),
        EconomicRelic(
            id = RelicId.BARGAIN_HUNTER,
            name = "まとめ買い名人の袋",
            shortEffect = "毎Waveの引き直し回数 +1 ＆ 引き直し時にコイン+1",
            economicMeaning = "手札の回転率と買い物の工夫が、狙ったコンボを確実に引き寄せる。",
            shopCost = 5,
            rarity = CardRarity.COMMON,
        ),
        EconomicRelic(
            id = RelicId.DIVIDEND_FOUNTAIN,
            name = "配当金の泉",
            shortEffect = "「株式」2枚以上同時発動で、コイン+2 ＆ 倍率 +0.9x",
            economicMeaning = "配当金の再投資がさらなる資産購入の軍資金を生む好循環。",
            shopCost = 7,
            rarity = CardRarity.RARE,
        ),
        EconomicRelic(
            id = RelicId.GOLDEN_COMPASS,
            name = "インフレ羅針盤",
            shortEffect = "手札上限 +1枚（コンボ超安定）＆ ショップ更新費半額",
            economicMeaning = "経済の見通しと情報力があれば、手札の選択肢が広がり勝ちやすくなる。",
            shopCost = 8,
            rarity = CardRarity.EPIC,
        ),
    )

    // ------------------------------------------------------------------
    // Economic Weathers & Boss Waves
    // ------------------------------------------------------------------
    private val weatherCalm = EconomicWeather(
        id = "calm_growth",
        title = "ゆるやか景気拡大",
        headline = "物価も賃金もじわり上昇。まずは基本コンボを試そう！",
        ruleSummary = "全カテゴリ通常通り・最初の役を狙おう",
        isBoss = false,
        effectType = WeatherEffectType.CALM_GROWTH,
    )

    private val weatherYenWeak = EconomicWeather(
        id = "yen_weak",
        title = "急激な円安進行",
        headline = "輸入コストが急騰！外貨とゴールドが輝く相場。",
        ruleSummary = "「金・実物」カードを含むと倍率 +0.9x！",
        isBoss = false,
        effectType = WeatherEffectType.YEN_DEPRECIATION,
    )

    private val weatherRateHike = EconomicWeather(
        id = "rate_hike",
        title = "中央銀行の急利上げ",
        headline = "インフレ退治の利上げ発動！借金レバレッジに強い逆風。",
        ruleSummary = "「借金・レバレッジ」最終倍率 ×0.65（国債は+1.0x / 固定金利お守りで回避）",
        isBoss = false,
        effectType = WeatherEffectType.RATE_HIKE_SHOCK,
    )

    private val weatherShunto = EconomicWeather(
        id = "shunto_wage",
        title = "大企業・春闘大幅賃上げ",
        headline = "人手不足で賃上げの波！スキルカードが絶好調。",
        ruleSummary = "「スキル」発動ごとに基礎 +35k ＆ 倍率 +0.6x！",
        isBoss = false,
        effectType = WeatherEffectType.SHUNTO_WAGE_WAVE,
    )

    private val weatherCashMelt = EconomicWeather(
        id = "cash_meltdown",
        title = "値上げラッシュ警報",
        headline = "食品も日用品も一斉値上げ！手元の現金が急速に溶ける。",
        ruleSummary = "手札に残った現金カード1枚ごとに最終倍率 ×0.88！",
        isBoss = false,
        effectType = WeatherEffectType.CASH_MELTDOWN,
    )

    private val weatherBubble = EconomicWeather(
        id = "bubble_surge",
        title = "金融緩和・株高バブル",
        headline = "市場にマネーが溢れ、株式コンボの倍率が跳ね上がる！",
        ruleSummary = "「株式」2枚以上で最終倍率 ×1.35！",
        isBoss = false,
        effectType = WeatherEffectType.BUBBLE_SURGE,
    )

    private val bossMidEnergy = EconomicWeather(
        id = "boss_mid_energy",
        title = "【中ボス】エネルギー・円安ショック",
        headline = "電気代もガソリンも2倍！現金を抱えていると一気に削られる！",
        ruleSummary = "手札に残った現金1枚ごとに最終倍率 ×0.82（引き直しで捨てよう！）",
        isBoss = true,
        effectType = WeatherEffectType.ENERGY_BOSS_SHOCK,
    )

    private val bossFinalHyper = EconomicWeather(
        id = "boss_final_hyper",
        title = "【大ボス】ハイパーインフレの渦",
        headline = "物価が雪だるま式に暴走！現金を圧縮し、磨き上げた役で叩き潰せ！",
        ruleSummary = "手札の現金1枚ごとに倍率 ×0.76 ／ 役なし手は倍率 ×0.65！",
        isBoss = true,
        effectType = WeatherEffectType.HYPER_INFLATION_BOSS,
    )

    val allComboGuides: List<ComboId> = ComboId.entries

    // ------------------------------------------------------------------
    // 4 Campaigns x 8 Waves (3-5 min tight progression)
    // ------------------------------------------------------------------
    fun buildCampaignWaves(scenarioId: ScenarioId): List<WaveConfig> {
        val (cpiCurve, quotaScale) = when (scenarioId) {
            ScenarioId.MILD_TARGET -> listOf(1.0, 1.12, 1.25, 1.42, 1.58, 1.75, 1.95, 2.20) to 0.66
            ScenarioId.MODERN_WAVE -> listOf(1.0, 1.18, 1.40, 1.72, 2.05, 2.45, 2.90, 3.40) to 1.16
            ScenarioId.STAGFLATION_70S -> listOf(1.0, 1.25, 1.55, 2.00, 2.55, 3.20, 4.00, 5.00) to 1.62
            ScenarioId.HYPER_SHOCK -> listOf(1.0, 1.35, 1.85, 2.60, 3.60, 4.90, 6.50, 8.50) to 2.50
        }

        val baseQuotas = listOf(360, 600, 1020, 1700, 2450, 3550, 5200, 7900)
        val rewards = listOf(4, 5, 5, 8, 6, 7, 8, 12)
        val weathers = when (scenarioId) {
            ScenarioId.MILD_TARGET -> listOf(
                weatherCalm,
                weatherShunto,
                weatherYenWeak,
                bossMidEnergy,
                weatherBubble,
                weatherCashMelt,
                weatherRateHike,
                bossFinalHyper,
            )
            ScenarioId.MODERN_WAVE -> listOf(
                weatherCalm,
                weatherYenWeak,
                weatherCashMelt,
                bossMidEnergy,
                weatherShunto,
                weatherRateHike,
                weatherBubble,
                bossFinalHyper,
            )
            ScenarioId.STAGFLATION_70S -> listOf(
                weatherYenWeak,
                weatherCashMelt,
                weatherRateHike,
                bossMidEnergy,
                weatherCashMelt,
                weatherRateHike,
                weatherYenWeak,
                bossFinalHyper,
            )
            ScenarioId.HYPER_SHOCK -> listOf(
                weatherCashMelt,
                weatherYenWeak,
                weatherBubble,
                bossMidEnergy,
                weatherCashMelt,
                weatherYenWeak,
                weatherRateHike,
                bossFinalHyper,
            )
        }

        return (0 until 8).map { i ->
            WaveConfig(
                waveNumber = i + 1,
                quotaK = (baseQuotas[i] * quotaScale).toInt(),
                cpiMultiplier = cpiCurve[i],
                weather = weathers[i],
                rewardCoins = rewards[i],
            )
        }
    }
}
