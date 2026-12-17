package com.example.ui.components

import java.util.Locale
import kotlin.math.abs

fun formatYen(amount: Long): String {
    return when {
        abs(amount) >= 100_000_000L -> String.format(Locale.JAPAN, "¥%.2f億", amount / 100_000_000.0)
        abs(amount) >= 10_000_000L -> String.format(Locale.JAPAN, "¥%,.0f万", amount / 10_000.0)
        else -> String.format(Locale.JAPAN, "¥%,d", amount)
    }
}

fun formatManYen(amountYen: Long): String {
    val absYen = abs(amountYen)
    return when {
        absYen >= 100_000_000L -> {
            val oku = amountYen / 100_000_000.0
            if (abs(oku) >= 100.0) {
                String.format(Locale.JAPAN, "%,.0f億円", oku)
            } else {
                String.format(Locale.JAPAN, "%.2f億円", oku)
            }
        }
        absYen >= 10_000_000L -> String.format(Locale.JAPAN, "%,.0f万円", amountYen / 10_000.0)
        absYen >= 1_000_000L -> String.format(Locale.JAPAN, "%.0f万円", amountYen / 10_000.0)
        else -> String.format(Locale.JAPAN, "%.1f万円", amountYen / 10_000.0)
    }
}

fun formatMultiplier(multiplier: Double): String {
    return if (multiplier >= 100.0) {
        String.format(Locale.JAPAN, "%.0f倍", multiplier)
    } else {
        String.format(Locale.JAPAN, "%.2f倍", multiplier)
    }
}

fun formatScore(score: Int): String = String.format(Locale.JAPAN, "%,d", score)
