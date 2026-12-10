package com.denalal.expensevision.core.model.text

private val LATIN_TO_CYRILLIC = mapOf(
    'a' to 'а', 'c' to 'с', 'e' to 'е', 'h' to 'н',
    'k' to 'к', 'm' to 'м', 'o' to 'о', 'p' to 'р',
    't' to 'т', 'x' to 'х', 'y' to 'у',
)

fun normalizeForMatching(s: String): String {
    val lower = s.lowercase().replace('ё', 'е')
    val out = StringBuilder(lower.length)
    for (ch in lower) out.append(LATIN_TO_CYRILLIC[ch] ?: ch)
    return out.toString()
}