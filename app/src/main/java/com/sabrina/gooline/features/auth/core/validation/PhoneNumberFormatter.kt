package com.sabrina.gooline.features.auth.core.validation

fun normalizeUzbekPhone(phone: String): String{
    val digits = phone.filter(Char::isDigit)

    return "+998$digits"
}

fun isValidUzbekHone(phone: String) : Boolean{
    val digits = phone.filter(Char::isDigit)

    return digits.length == 9 && digits.startsWith("9")
}