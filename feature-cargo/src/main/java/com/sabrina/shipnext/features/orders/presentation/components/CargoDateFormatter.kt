package com.sabrina.shipnext.features.orders.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Formats cargo dates in the app's current locale, including legacy month-name values. */
@Composable
fun localizedCargoDate(value: String): String {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    return remember(value, locale) { formatCargoDate(value, locale) }
}

private fun formatCargoDate(value: String, locale: Locale): String {
    val raw = value.trim()
    val date = parseIsoDate(raw) ?: parseLegacyDate(raw, locale) ?: return value

    return SimpleDateFormat("d MMMM, HH:mm", locale).apply {
        timeZone = TimeZone.getTimeZone("Asia/Tashkent")
    }.format(date)
}

private fun parseIsoDate(value: String): Date? {
    // Supabase may return fractional seconds; accept the common ISO timestamp variants.
    val normalized = value.replace(
        Regex("\\.\\d+(?=(?:Z|[+-]\\d{2}:?\\d{2})$)"),
        ""
    )
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mmXXX",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd"
    )

    for (pattern in patterns) {
        val parser = SimpleDateFormat(pattern, Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("Asia/Tashkent")
        }
        val position = ParsePosition(0)
        val parsed = parser.parse(normalized, position)
        if (parsed != null && position.index == normalized.length) return parsed
    }
    return null
}

private fun parseLegacyDate(value: String, locale: Locale): Date? {
    val dayFirst = Regex(
        "^\\s*(\\d{1,2})\\s+([\\p{L}.]+)(?:,?\\s*(\\d{4}))?(?:,?\\s*(\\d{1,2}):(\\d{2}))?\\s*$",
        RegexOption.IGNORE_CASE
    ).matchEntire(value)
    val monthFirst = Regex(
        "^\\s*([\\p{L}.]+)\\s+(\\d{1,2})(?:,?\\s*(\\d{4}))?(?:,?\\s*(\\d{1,2}):(\\d{2}))?\\s*$",
        RegexOption.IGNORE_CASE
    ).matchEntire(value)
    val match = dayFirst ?: monthFirst ?: return null

    val day: Int
    val monthToken: String
    val yearGroup: String?
    val hourGroup: String?
    val minuteGroup: String?
    if (dayFirst != null) {
        day = match.groupValues[1].toIntOrNull() ?: return null
        monthToken = match.groupValues[2]
        yearGroup = match.groupValues[3].ifBlank { null }
        hourGroup = match.groupValues[4].ifBlank { null }
        minuteGroup = match.groupValues[5].ifBlank { null }
    } else {
        monthToken = match.groupValues[1]
        day = match.groupValues[2].toIntOrNull() ?: return null
        yearGroup = match.groupValues[3].ifBlank { null }
        hourGroup = match.groupValues[4].ifBlank { null }
        minuteGroup = match.groupValues[5].ifBlank { null }
    }

    val month = monthNumber(monthToken) ?: return null
    // Legacy values sometimes omit the year; use a leap reference year because the year is not
    // shown in the formatted output, instead of guessing which year the cargo belongs to.
    val year = yearGroup?.toIntOrNull() ?: 2000
    val hour = hourGroup?.toIntOrNull() ?: 0
    val minute = minuteGroup?.toIntOrNull() ?: 0

    return runCatching {
        Calendar.getInstance(TimeZone.getTimeZone("Asia/Tashkent"), locale).apply {
            clear()
            isLenient = false
            set(year, month, day, hour, minute, 0)
        }.time
    }.getOrNull()
}

private fun monthNumber(raw: String): Int? = when (raw.trim().trimEnd('.').lowercase(Locale.ROOT)) {
    "yanvar", "january", "jan", "январь", "января", "янв" -> Calendar.JANUARY
    "fevral", "february", "feb", "февраль", "февраля", "фев" -> Calendar.FEBRUARY
    "mart", "march", "mar", "март", "марта" -> Calendar.MARCH
    "aprel", "april", "apr", "апрель", "апреля", "апр" -> Calendar.APRIL
    "may", "май", "мая" -> Calendar.MAY
    "iyun", "june", "jun", "июнь", "июня", "июн" -> Calendar.JUNE
    "iyul", "july", "jul", "июль", "июля", "июл" -> Calendar.JULY
    "avgust", "august", "aug", "август", "августа", "авг" -> Calendar.AUGUST
    "sentabr", "sentyabr", "september", "sep", "сентябрь", "сентября", "сен", "сент" -> Calendar.SEPTEMBER
    "oktabr", "october", "oct", "октябрь", "октября", "окт" -> Calendar.OCTOBER
    "noyabr", "november", "nov", "ноябрь", "ноября", "ноя" -> Calendar.NOVEMBER
    "dekabr", "december", "dec", "декабрь", "декабря", "дек" -> Calendar.DECEMBER
    else -> null
}
