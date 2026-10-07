package com.sabrina.gooline.core.common.util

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