package com.app.propertyfinder.utils

fun normalizePhoneCode(phoneCode: String): String {
    val digits = phoneCode.filter { it.isDigit() }
    return if (digits.isBlank()) "" else "+$digits"
}

fun buildInternationalPhoneNumber(phoneCode: String, localNumber: String): String {
    val code = normalizePhoneCode(phoneCode)
    val localDigits = localNumber.filter { it.isDigit() }
    return code + localDigits
}

fun looksLikePhoneNumber(value: String): Boolean {
    val compact = value.trim().replace(" ", "").replace("-", "")
    if (compact.contains("@")) return false
    return compact.matches(Regex("^\\+?[0-9]{8,15}$"))
}

fun normalizeForgotPasswordPhone(value: String): String {
    var compact = value.trim().replace(" ", "").replace("-", "")
    if (compact.startsWith("00")) {
        compact = "+" + compact.drop(2)
    }
    if (!compact.startsWith("+")) {
        compact = "+$compact"
    }
    return compact
}
