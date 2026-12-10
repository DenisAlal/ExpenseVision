package com.denalal.expensevision.core.model.parser

import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.core.model.categorizer.ReceiptCategorizer
import com.denalal.expensevision.core.model.text.normalizeForMatching
import java.time.LocalDate

private val dateDmy4 = Regex("""\b(\d{2})[.\-/](\d{2})[.\-/](\d{4})\b""")
private val dateIso = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
private val dateDmy2 = Regex("""\b(\d{2})[.\-/](\d{2})[.\-/](\d{2})\b""")

class ReceiptParser {
    private val categorizer = ReceiptCategorizer()

    fun parse(rawText: String): ReceiptDraftModel {
        val lines = rawText.lines()
        return ReceiptDraftModel(
            date = extractDate(rawText),
            sum = extractTotal(rawText),
            storeName = extractStore(lines),
            category = categorizer.categorize(rawText),
            rawText = rawText,
        )
    }

    private fun extractDate(rawText: String): LocalDate? {
        dateDmy4.find(rawText)?.let { m ->
            val (d, mo, y) = m.destructured
            runCatching { LocalDate.of(y.toInt(), mo.toInt(), d.toInt()) }
                .getOrNull()?.let { return it }
        }

        dateIso.find(rawText)?.let { m ->
            val (y, mo, d) = m.destructured
            runCatching { LocalDate.of(y.toInt(), mo.toInt(), d.toInt()) }
                .getOrNull()?.let { return it }
        }

        dateDmy2.find(rawText)?.let { m ->
            val (d, mo, y) = m.destructured
            runCatching { LocalDate.of(2000 + y.toInt(), mo.toInt(), d.toInt()) }
                .getOrNull()?.let { return it }
        }
        return null
    }

    private fun extractTotal(rawText: String): Long? {
        val number = Regex("""\d[\d\s\u00A0]*[.,]\d{2}""")
        val lines = rawText.lines()

        val amounts = lines.flatMap { line ->
            number.findAll(line).mapNotNull { toKopecks(it.value) }.toList()
        }.filter { it in 1..10_000_000_00L }
        if (amounts.isEmpty()) return null
        val maxAmount = amounts.max()

        val markerAny = Regex("""(?i)(к\s*оплате|ит[о0ас]г|всего)""")
        val paidMarker = Regex("""(?i)к\s*оплате""")
        val skip = listOf(
            "сумма", "сума", "ндс", "скид", "без учета",
            "наличн", "сдача", "бонус",
        )

        fun amountAt(index: Int): Long? {
            val sameLine = number.find(lines[index])?.value?.let { toKopecks(it) }
            if (sameLine != null) return sameLine
            return lines.drop(index + 1)
                .firstOrNull { it.isNotBlank() }
                ?.let { number.find(it)?.value }
                ?.let { toKopecks(it) }
        }


        var paid: Long? = null
        for ((index, line) in lines.withIndex()) {
            val l = normalizeForMatching(line)
            if (!paidMarker.containsMatchIn(l)) continue
            amountAt(index)?.let { paid = it }
        }
        if (paid != null) return paid


        for ((index, line) in lines.withIndex()) {
            val l = normalizeForMatching(line)
            if (skip.any { it in l }) continue
            if (!markerAny.containsMatchIn(l)) continue
            val value = amountAt(index) ?: continue
            if (value * 4 >= maxAmount * 3) return value
        }

        return maxAmount
    }

    private fun extractStore(lines: List<String>): String? {
        val marker = "место расчетов"
        val placeLine = lines.firstOrNull { it.contains(marker, ignoreCase = true) }
        if (placeLine != null) {
            val index = placeLine.indexOf(marker, ignoreCase = true)
            val afterMarker = placeLine.substring(index + marker.length).trim()
            if (afterMarker.startsWith(":")) {
                val store = afterMarker.removePrefix(":").trim()
                if (store.isNotBlank()) return store
            }
        }

        val skip = listOf("кассовый", "чек", "инн", "итог", "сумма", "смена", "кассир", "фд", "фн")

        return lines.map { it.trim() }
            .firstOrNull { l ->
                l.isNotBlank() &&
                        skip.none { it in l.lowercase() } &&
                        !l.matches(Regex("""\d+"""))
            }
    }

    private fun toKopecks(raw: String): Long? =
        raw.replace(Regex("""[\s\u00A0]"""), "")
            .replace(',', '.')
            .toBigDecimalOrNull()
            ?.multiply(java.math.BigDecimal(100))
            ?.toLong()
}