package com.sabrina.shipnext.features.wallet.presentation.tab.cards.addcard

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.YearMonth

enum class CardType(val displayName: String,val prefixRange: List<String>) {
    UZCARD("UZCARD",listOf("8600")),
    HUMO("HUMO",listOf("9850")),
    VISA("VISA",listOf("4")),
    MASTERCARD("MASTERCARD", listOf("51", "52", "53", "54", "55")),
    UNKNOWN("UNKNOWN", emptyList());

    companion object {
        fun detect(cardNumber: String): CardType {
            val clean = cardNumber.replace(" ","")
            return values().firstOrNull {type ->
                type.prefixRange.any {prefix -> clean.startsWith(prefix)}
            } ?: UNKNOWN
        }
    }
}

object CardValidationUtils {
    //  Luhn Algorithm for validating payment card numbers
    fun isValidLuhn(cardNumber: String): Boolean {
        val clean = cardNumber.replace(" ","")
        if (clean.length < 13 || clean.length > 19 || !clean.all { it.isDigit() }) return false

        var sum = 0
        var alternate = false
        for (i in clean.length - 1 downTo 0) {
            var n = clean[i].digitToInt()
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    // Validates MM/YY format and ensures card is not expired
    @RequiresApi(Build.VERSION_CODES.O)
    fun isValidExpiry(expiry: String): Boolean {
        val clean = expiry.filter { it.isDigit() }
        if (clean.length != 4) return false

        val month = clean.substring(0, 2).toIntOrNull() ?: return false
        val year = 2000 + (clean.substring(2, 4).toIntOrNull() ?: return false)

        if (month !in 1..12) return false

        val currentMonth = YearMonth.now()
        val cardMonth = YearMonth.of(year, month)

        return !cardMonth.isBefore(currentMonth)
    }

    fun formatCardNumber(input: String): String {
        val digitsOnly = input.filter { it.isDigit() }.take(16)
        return digitsOnly.chunked(4).joinToString("")
    }
}