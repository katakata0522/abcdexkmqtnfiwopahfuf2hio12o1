package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LearnQuizState
import com.example.model.LearnTopic
import com.example.model.QuizQuestion
import com.example.ui.components.LocalAdaptiveLayout
import com.example.ui.components.TactileElevatedCard
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun LearnScreen(
    topics: List<LearnTopic>,
    expandedTopicId: String?,
    questions: List<QuizQuestion>,
    quizState: LearnQuizState,
    onToggleTopic: (String) -> Unit,
    onAnswerQuiz: (Int) -> Unit,
    onNextQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    val layout = LocalAdaptiveLayout.current

    if (layout.isExpanded) {
        // Expanded Tablet / Desktop: 2-Column Study & Quiz Studio (Encyclopedia on left, Interactive Quiz on right)
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1160.dp)
                    .padding(horizontal = layout.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(layout.paneSpacing),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1.06f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item { LearnHeroBanner() }
                    items(topics, key = { it.id }) { topic ->
                        LearnTopicCard(
                            topic = topic,
                            expanded = expandedTopicId == topic.id,
                            onToggle = { onToggleTopic(topic.id) },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(0.94f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "理解度クイズ（全${questions.size}問）",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "左の図鑑を確認しながら挑戦してもOK。全問正解でバッジ獲得！",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item {
                        LearnQuizSection(
                            questions = questions,
                            quizState = quizState,
                            onAnswer = onAnswerQuiz,
                            onNext = onNextQuiz,
                            onReset = onResetQuiz,
                        )
                    }
                }
            }
        }
    } else {
        // Compact & Medium: Clean single-column with 2-mode segmented switcher
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(horizontal = layout.horizontalPadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item { LearnHeroBanner() }

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = modeIndex == 0,
                            onClick = { modeIndex = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("learn_mode_guide"),
                        ) {
                            Text("図鑑で学ぶ（${topics.size}テーマ）")
                        }
                        SegmentedButton(
                            selected = modeIndex == 1,
                            onClick = { modeIndex = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("learn_mode_quiz"),
                        ) {
                            Text("理解度クイズ（全${questions.size}問）")
                        }
                    }
                }

                if (modeIndex == 0) {
                    items(topics, key = { it.id }) { topic ->
                        LearnTopicCard(
                            topic = topic,
                            expanded = expandedTopicId == topic.id,
                            onToggle = { onToggleTopic(topic.id) },
                        )
                    }
                } else {
                    item {
                        LearnQuizSection(
                            questions = questions,
                            quizState = quizState,
                            onAnswer = onAnswerQuiz,
                            onNext = onNextQuiz,
                            onReset = onResetQuiz,
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun LearnHeroBanner() {
    val semantic = LocalSemanticColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(165.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(semantic.heroBannerBg),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_learn_economy_1797388628867),
            contentDescription = stringResource(R.string.cd_learn_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x3316243E),
                            Color(0xCC16243E),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "インフレ図鑑 ＆ 確認クイズ",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            Text(
                text = "ゲームで感じた疑問を、やさしい経済の仕組みでスッキリ整理。",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFDCE5F5),
            )
        }
    }
}

@Composable
private fun LearnTopicCard(
    topic: LearnTopic,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    TactileElevatedCard(
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onToggle)
            .testTag("learn_topic_${topic.id}"),
        accentBorder = if (expanded) MaterialTheme.colorScheme.primary else null,
        contentPadding = 16.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = topic.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = topic.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "閉じる" else "解説を開く",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = topic.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = topic.keyFormula,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnQuizSection(
    questions: List<QuizQuestion>,
    quizState: LearnQuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    TactileElevatedCard(contentPadding = 18.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (quizState.completed || questions.isEmpty()) {
                val pct = if (questions.isNotEmpty()) (quizState.score * 100 / questions.size) else 0
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "クイズ完了！",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "${quizState.score} / ${questions.size} 問正解（${pct}%）",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = DisplayNumericFamily),
                        color = if (pct >= 75) semantic.valueGreen else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (pct == 100) {
                            "全問正解！「インフレ博士」バッジ＆+150 XPを獲得しました！"
                        } else if (pct >= 75) {
                            "インフレと購買力の仕組みをしっかり理解できています！上級ステージにも挑戦してみましょう。"
                        } else {
                            "図鑑の解説を読み返してからもう一度チャレンジすると定着が早まります。"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (pct == 100) semantic.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (pct == 100) FontWeight.Bold else FontWeight.Normal,
                    )
                    Button(
                        onClick = onReset,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("learn_quiz_retry_button"),
                    ) {
                        Text("もう一度チャレンジする")
                    }
                }
            } else {
                val current = questions[quizState.currentIndex]
                val answered = quizState.selectedOptionIndex != null
                val isCorrect = quizState.selectedOptionIndex == current.correctIndex

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "第 ${quizState.currentIndex + 1} 問 / ${questions.size} 問 ・ ${current.topicTag}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "正解数 ${quizState.score}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = current.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                current.options.forEachIndexed { idx, option ->
                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        idx == current.correctIndex -> semantic.valueContainer
                        idx == quizState.selectedOptionIndex -> semantic.inflationContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .clickable(enabled = !answered) { onAnswer(idx) }
                            .padding(14.dp)
                            .testTag("learn_quiz_option_$idx"),
                    ) {
                        Text(
                            text = "${idx + 1}. $option",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (answered && idx == current.correctIndex) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                AnimatedVisibility(visible = answered) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCorrect) semantic.valueContainer else semantic.inflationContainer)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (isCorrect) "正解！" else "不正解・ここがポイント",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) semantic.onValueContainer else semantic.onInflationContainer,
                            )
                            Text(
                                text = current.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("learn_quiz_next_button"),
                        ) {
                            Text(
                                if (quizState.currentIndex + 1 >= questions.size) "結果を見る" else "次の問題へ",
                            )
                        }
                    }
                }
            }
        }
    }
}
