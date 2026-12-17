package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayNumericFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HowToPlayDialog(
    onDismiss: () -> Unit,
) {
    val semantic = LocalSemanticColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "あそび方ガイド",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "3ステップでわかるインフレ・ブレイカー",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GuideStepRow(
                    step = "1",
                    icon = Icons.Filled.Style,
                    accent = MaterialTheme.colorScheme.primary,
                    title = "手札から1〜3枚選んでコンボ発動",
                    body = "各Waveの物価ノルマ（請求書）を3〜4手以内に突破しよう！出したいカードをタップして「コンボ発動」を押すと、基礎パワー × 倍率が爆発します。",
                )
                GuideStepRow(
                    step = "2",
                    icon = Icons.Filled.AutoAwesome,
                    accent = semantic.goldAccent,
                    title = "経済シナジー役＆お守りで倍率爆発",
                    body = "「固定ローン×現物」「金×CPI上昇」「インデックス×配当」など現実の経済法則の組み合わせで役が成立！経済お守り（最大4個）を重ねると青天井の火力になります。",
                )
                GuideStepRow(
                    step = "3",
                    icon = Icons.Filled.Storefront,
                    accent = semantic.valueGreen,
                    title = "溶ける現金をショップで圧縮しよう",
                    body = "タンス預金などの現金カードは物価（CPI）が上がるとパワーが目減りします。Wave後のショップで強力なカードを購入し、現金を破棄して最強デッキを組もう！",
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "攻略のコツ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    MiniGlossaryLine(
                        icon = Icons.Filled.LocalFireDepartment,
                        tint = semantic.inflationRed,
                        text = "溶ける現金：物価が上がると打消し線でパワー減少。ショップの圧縮で消そう！",
                    )
                    MiniGlossaryLine(
                        icon = Icons.Filled.WorkspacePremium,
                        tint = semantic.goldAccent,
                        text = "Wave 4 中ボス・Wave 8 大ボス：特殊ルール（天気）を読んで対策カードを仕込もう。",
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("how_to_play_close_button"),
            ) {
                Text("わかった！")
            }
        },
    )
}

@Composable
private fun GuideStepRow(
    step: String,
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = DisplayNumericFamily),
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MiniGlossaryLine(
    icon: ImageVector,
    tint: Color,
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ActiveGameResumeBar(
    stageNumber: Int,
    currentWave: Int,
    totalWaves: Int,
    isShopPhase: Boolean,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val phaseText = if (isShopPhase) "マーケット" else "WAVE $currentWave/$totalWaves"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(semantic.heroBannerBg)
            .border(1.dp, Color(0xFFF2B84B).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(onClick = onResumeClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("resume_active_game_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color(0xFFF2B84B),
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "挑戦中：STAGE $stageNumber（$phaseText）に戻る",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "ゲームへ戻る",
            tint = Color(0xFFF2B84B),
            modifier = Modifier.size(18.dp),
        )
    }
}
