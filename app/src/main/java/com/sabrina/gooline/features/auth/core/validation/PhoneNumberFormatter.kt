package com.sabrina.gooline.features.auth.core.validation

fun normalizeUzbekPhone(phone: String): String{
    val digits = phone.filter(Char::isDigit)

    return when {
        digits.startsWith("998") -> "+$digits"
        digits.length == 9 -> "+998$digits"
        else -> "+998$digits"
    }
}