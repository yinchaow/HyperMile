package com.hypermile.app.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val fullDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("M月d日")
    private val intFormatter = NumberFormat.getIntegerInstance(Locale.CHINA)

    fun formatMoney(value: Double): String =
        String.format(Locale.CHINA, "¥%.2f", value)

    fun formatUnitPrice(value: Double): String {
        val raw = String.format(Locale.US, "%.4f", value)
        val trimmed = raw.trimEnd('0').trimEnd('.')
        return if (!trimmed.contains('.')) {
            "$trimmed.00"
        } else {
            val decimals = trimmed.substringAfter('.').length
            if (decimals == 1) "${trimmed}0" else trimmed
        }
    }

    fun formatDecimal(value: Double, decimals: Int = 1): String =
        String.format(Locale.US, "%.${decimals}f", value)

    fun formatInt(value: Int): String = intFormatter.format(value)

    fun formatEpochDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(fullDateFormatter)

    fun formatFriendlyDate(epochDay: Long, today: LocalDate = LocalDate.now()): String {
        val date = LocalDate.ofEpochDay(epochDay)
        val prefix = when (date) {
            today -> "今天 "
            today.minusDays(1) -> "昨天 "
            else -> ""
        }
        val dateText = if (date.year == today.year) {
            date.format(shortDateFormatter)
        } else {
            date.format(fullDateFormatter)
        }
        return "$prefix$dateText"
    }

    fun formatShortMonthDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(shortDateFormatter)

    fun formatTime(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour, minute)

    fun sanitizeDecimalInput(input: String, maxDecimals: Int = 4): String {
        val filtered = buildString {
            var dotSeen = false
            var decimalsAfterDot = 0
            for (ch in input) {
                when {
                    ch.isDigit() -> {
                        if (!dotSeen) {
                            append(ch)
                        } else if (decimalsAfterDot < maxDecimals) {
                            append(ch)
                            decimalsAfterDot++
                        }
                    }

                    ch == '.' && !dotSeen -> {
                        if (isEmpty()) append('0')
                        append('.')
                        dotSeen = true
                    }
                }
            }
        }
        return filtered
    }

    fun sanitizeIntegerInput(input: String): String =
        input.filter { it.isDigit() }.take(7)
}
