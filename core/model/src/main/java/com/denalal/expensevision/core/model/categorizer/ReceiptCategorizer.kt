package com.denalal.expensevision.core.model.categorizer

import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.text.normalizeForMatching


class ReceiptCategorizer(
    private val keywords: Map<CategoryType, List<String>> = categoryKeywords,
) {
    private fun normalize(s: String): String = normalizeForMatching(s)

    fun categorize(text: String): CategoryType {
        val t = normalize(text)
        return keywords.entries.firstOrNull { (_, words) -> words.any { normalize(it) in t } }?.key
            ?: CategoryType.OTHER
    }
}