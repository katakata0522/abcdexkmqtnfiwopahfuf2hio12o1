package com.example.data

import com.example.model.CharacterId
import com.example.model.EverydayItem
import com.example.model.InflationScenario
import com.example.model.LearnTopic
import com.example.model.PlayerCharacter
import com.example.model.QuizQuestion
import com.example.model.ScenarioId

object InflationContentRepository {

    val characters: List<PlayerCharacter> = listOf(
        PlayerCharacter(
            id = CharacterId.YOUNG_WORKER,
            name = "アオイ（24歳）",
            roleLabel = "新社会人・成長型",
            tagline = "スキルを使うほどベース給与が永続成長。後半戦に圧倒的な火力を発揮",
            passiveTitle = "学習ブースト",
        ),
        PlayerCharacter(
            id = CharacterId.FAMILY_PLANNER,
            name = "ハルキ（36歳）",
            roleLabel = "子育て家計・堅実型",
            tagline = "初期コインが厚く、固定ローン×実物資産の債務圧縮コンボが超強力",
            passiveTitle = "家計防衛のプロ",
        ),
        PlayerCharacter(
            id = CharacterId.FREELANCE_CREATOR,
            name = "レン（29歳）",
            roleLabel = "フリーランス・運用型",
            tagline = "手札6枚＆初回引き直し無料で事故知らず。株式の複利コンボを連発",
            passiveTitle = "目利きリターン",
        ),
    )

    val scenarios: List<InflationScenario> = listOf(
        InflationScenario(
            id = ScenarioId.MILD_TARGET,
            stageNumber = 1,
            title = "ゆるやかインフレ（年2%）",
            subtitle = "中央銀行が目指す標準ステージ",
            description = "物価がじわりと2.2倍まで上がる入門編。現金の目減りを体感しながら、基本の経済コンボとデッキ圧縮を覚えよう。",
            expectedInflationLabel = "最大 CPI 2.2倍",
            difficultyLabel = "初級",
            difficultyLevel = 1,
        ),
        InflationScenario(
            id = ScenarioId.MODERN_WAVE,
            stageNumber = 2,
            title = "令和の物価高ウェーブ",
            subtitle = "円安・資源高・利上げの綱引き",
            description = "円安・値上げラッシュ・急利上げなど多彩な経済天候が襲来。ショップで次戦の天候を読んで対策カードを仕込もう。",
            expectedInflationLabel = "最大 CPI 3.4倍",
            difficultyLabel = "中級",
            difficultyLevel = 2,
        ),
        InflationScenario(
            id = ScenarioId.STAGFLATION_70S,
            stageNumber = 3,
            title = "スタグフレーション危機",
            subtitle = "不況なのに物価が跳ね上がる難関",
            description = "利上げと現金溶解が立て続けに迫る高難度ステージ。物価連動国債や実物資産、お守りのシナジー構築が試されます。",
            expectedInflationLabel = "最大 CPI 5.0倍",
            difficultyLabel = "上級",
            difficultyLevel = 3,
        ),
        InflationScenario(
            id = ScenarioId.HYPER_SHOCK,
            stageNumber = 4,
            title = "ハイパーインフレ衝撃体験",
            subtitle = "おにぎりが8.5倍まで跳ねる極限モード",
            description = "物価が最大8.5倍へ暴走する極限チャレンジ！タンス預金を徹底圧縮し、倍率爆発コンボで大ボスを叩き潰せ。",
            expectedInflationLabel = "最大 CPI 8.5倍",
            difficultyLabel = "極限",
            difficultyLevel = 4,
        ),
    )

    val everydayItems: List<EverydayItem> = listOf(
        EverydayItem("onigiri", "コンビニおにぎり", "1個", 150L, "rice"),
        EverydayItem("coffee", "カフェラテ", "1杯", 480L, "coffee"),
        EverydayItem("ramen", "ラーメン", "1杯", 950L, "ramen"),
        EverydayItem("movie", "映画チケット", "1枚", 2_000L, "movie"),
        EverydayItem("rent", "ワンルーム家賃", "1か月", 85_000L, "home"),
        EverydayItem("car", "軽自動車（新車）", "1台", 1_800_000L, "car"),
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            question = "毎年3%のインフレが続いた場合、銀行に預けたまま（金利ほぼ0%）の100万円の実質的な購買力は、約24年後にどうなりますか？",
            options = listOf(
                "額面と同じ100万円分のモノが買える",
                "約50万円分（半分）のモノしか買えなくなる",
                "約150万円分のモノが買えるようになる",
            ),
            correctIndex = 1,
            explanation = "「72の法則（72 ÷ 3 = 24年）」により、年3%のインフレが24年続くと物価は約2倍になり、現金の購買力は約半分に目減りします。",
            topicTag = "72の法則",
        ),
        QuizQuestion(
            id = "q2",
            question = "給料が前年より2%増えたのに、同じ年の物価が5%上がりました。生活のゆとり（実質賃金）はどう変化しましたか？",
            options = listOf(
                "約3%分、実質的に苦しくなった",
                "給料が増えたので2%分ゆとりが増えた",
                "変化なし",
            ),
            correctIndex = 0,
            explanation = "実質賃金 ≒ 名目賃金の伸び(2%) − 物価上昇率(5%) = −3%。額面が増えても物価がそれ以上に上がると買える量は減ります（貨幣錯覚に注意）。",
            topicTag = "実質賃金",
        ),
        QuizQuestion(
            id = "q3",
            question = "原油高や円安で原材料費が上がり、景気が良くないのに物価が上がる現象を何と呼びますか？",
            options = listOf(
                "需要プル型インフレ",
                "コストプッシュ型インフレ",
                "デフレスパイラル",
            ),
            correctIndex = 1,
            explanation = "原材料・エネルギー・輸送費など生産コストの上昇が価格に転嫁されて起こる物価上昇を「コストプッシュ型インフレ」と呼びます。",
            topicTag = "インフレの種類",
        ),
        QuizQuestion(
            id = "q4",
            question = "中央銀行が過熱したインフレを抑えたいとき、一般的に行う金融政策はどれですか？",
            options = listOf(
                "政策金利を引き上げる（利上げ）",
                "政策金利を引き下げる（利下げ）",
                "お札を大量に印刷して配る",
            ),
            correctIndex = 0,
            explanation = "金利を上げるとローンや企業の借入コストが上がり、消費や投資が落ち着くため、物価上昇にブレーキがかかります。",
            topicTag = "金融政策",
        ),
        QuizQuestion(
            id = "q5",
            question = "「景気停滞（不況）」と「物価上昇（インフレ）」が同時に進行する厄介な経済状態を何と呼びますか？",
            options = listOf(
                "リフレーション",
                "スタグフレーション",
                "ハイパーデフレ",
            ),
            correctIndex = 1,
            explanation = "停滞（Stagnation）とインフレ（Inflation）を合わせた言葉が「スタグフレーション」です。賃金が伸びないのに生活費だけ上がります。",
            topicTag = "スタグフレーション",
        ),
        QuizQuestion(
            id = "q6",
            question = "インフレの進行に対して、一般的に「実質価値を守りにくい」とされる資産はどれですか？",
            options = listOf(
                "低金利の普通預金・タンス預金（現金）",
                "企業の成長を取り込む株式インデックス",
                "希少性のある実物資産（金など）",
            ),
            correctIndex = 0,
            explanation = "現金は額面が減らなくても、物価上昇率より金利が低いと確実に購買力が目減りします。企業収益や実物資産は物価と連動しやすい性質があります。",
            topicTag = "資産防衛",
        ),
        QuizQuestion(
            id = "q7",
            question = "物価の変動を測る代表的な指標「CPI」とは何の略称ですか？",
            options = listOf(
                "消費者物価指数（Consumer Price Index）",
                "中央銀行金利指数（Central Policy Index）",
                "企業利益率指標（Corporate Profit Index）",
            ),
            correctIndex = 0,
            explanation = "CPIは、一般家庭が購入する食料・住居・光熱・交通などのモノやサービスの平均的な価格水準を指数化したものです。",
            topicTag = "CPIの仕組み",
        ),
        QuizQuestion(
            id = "q8",
            question = "お菓子の価格は100円のまま変えず、内容量だけを減らす現象を俗に何と呼びますか？",
            options = listOf(
                "シュリンクフレーション",
                "ディスインフレ",
                "グリーンフレーション",
            ),
            correctIndex = 0,
            explanation = "「縮む（Shrink）」＋「インフレ」。値札は同じでも1グラムあたりの単価が上がっているため、実質的な値上げ（ステルス値上げ）です。",
            topicTag = "身近なインフレ",
        ),
    )

    val learnTopics: List<LearnTopic> = listOf(
        LearnTopic(
            id = "purchasing_power",
            title = "インフレの正体は「お金のダイエット」",
            summary = "モノが高くなるのではなく、同じ1万円で買える量が減る現象。",
            body = "インフレ（インフレーション）とは、モノやサービスの価格が継続的に上がることです。裏返して見ると、お札の数字は変わらなくても「お金1単位あたりの価値（購買力）」が薄まっている状態です。100円だったおにぎりが200円になれば、1,000円札で買える個数は10個から5個へ半減します。",
            keyFormula = "実質価値 ＝ 名目金額 ÷（物価指数 ÷ 100）",
            tag = "基本",
        ),
        LearnTopic(
            id = "money_illusion",
            title = "気をつけたい「貨幣錯覚」のワナ",
            summary = "通帳の残高が増えても、豊かになっているとは限らない。",
            body = "資産が200万円から240万円へ+20%増えると嬉しくなりますが、その間に物価が+30%上がっていれば、実際に買えるモノの量は減っています。このように「額面の数字（名目）」だけを見て判断してしまう心理を貨幣錯覚（マネー・イリュージョン）と呼びます。体感ラボのグラフで『名目』と『実質』の差をぜひ見比べてください。",
            keyFormula = "実質リターン ≒ 名目リターン − インフレ率",
            tag = "心理",
        ),
        LearnTopic(
            id = "rule_of_72",
            title = "複利の衝撃「72の法則」",
            summary = "年2〜3%の小さな差も、20年積み重なると大きな壁になる。",
            body = "「72 ÷ 年率(%)」で、物価が2倍（現金の価値が半分）になるおよその年数がわかります。年2%なら約36年、年3%なら約24年、年6%ならわずか12年です。毎日の買い物では気づきにくい数パーセントの変化も、長い時間軸で見ると家計に大きな差を生みます。",
            keyFormula = "物価が2倍になる年数 ≒ 72 ÷ インフレ率(%)",
            tag = "計算",
        ),
        LearnTopic(
            id = "two_types",
            title = "良いインフレと悪いインフレ",
            summary = "需要プル型（好景気）とコストプッシュ型（資源高）の違い。",
            body = "景気が良くみんなの消費や賃金が増えて物価が緩やかに上がるのが「需要プル型インフレ」。一方、原油高や円安などで原材料コストが上がり、給料が追いつかないまま値上がりするのが「コストプッシュ型インフレ」です。中央銀行が年2%を目指すのは、賃上げと企業投資が回る穏やかな好循環を保つためです。",
            keyFormula = "好循環：企業収益↑ → 賃上げ↑ → 消費↑ → 穏やかな物価↑",
            tag = "メカニズム",
        ),
        LearnTopic(
            id = "central_bank",
            title = "中央銀行のブレーキ「金利」",
            summary = "インフレが過熱すると金利を上げ、冷え込むと金利を下げる。",
            body = "日本銀行や米国FRBなどの中央銀行は、政策金利を操作して物価の安定を図ります。インフレが強すぎるときは利上げをしてお金を借りにくくし、需要を冷まします。ただし急な利上げは景気や株価を冷やす副作用もあるため、舵取りは常に難しいバランスになります。",
            keyFormula = "利上げ → 借入減・預金魅力↑ → 物価にブレーキ",
            tag = "金融政策",
        ),
        LearnTopic(
            id = "asset_defense",
            title = "インフレに強い資産・弱い資産",
            summary = "現金・債券・株式・金・そして自分の「稼ぐ力」の組み合わせ。",
            body = "低金利の現金はインフレに最も弱く、確実に実質価値が削られます。株式は企業が値上げによって売上を伸ばせるため中長期でインフレに強い傾向があり、物価連動債は物価に連動して元本が調整されます。金（ゴールド）は通貨価値への不安が高まる局面で選ばれやすい実物資産です。さらに自分のスキルを高めて年収を上げる「人的資本」も強力なインフレ対策です。",
            keyFormula = "分散防衛 ＝ 現金（生活防衛）＋ 株式・債券・金 ＋ スキル投資",
            tag = "対策",
        ),
    )
}
