package com.sabrina.shipnext.feature.auth.core.validation

fun normalizeUzbekPhone(phone: String): String{
    val digits = phone.filter(Char::isDigit)

    return "+998$digits"
}

fun isValidUzbekPhone(phone: String): Boolean {
    val digits = phone.filter(Char::isDigit)
    val validPrefixes = setOf(
        "33", "50", "70", "77", "87", "88",
        "90", "91", "93", "94", "95", "97", "98", "99"
    )

    return digits.length == 9 && digits.take(2) in validPrefixes
}