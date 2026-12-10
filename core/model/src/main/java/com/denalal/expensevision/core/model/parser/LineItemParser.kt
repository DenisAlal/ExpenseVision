package com.denalal.expensevision.core.model.parser

import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.text.normalizeForMatching

class LineItemParser {

    private val amount = Regex("""\d+(?:[ \u00A0]\d{3})*[.,]\d{2}(?!\d)""")
    private val qty = Regex("""(?:\*|[xхX])\s*(\d{1,3})(?=\s*(?:=|$))""")
    private val starQty = Regex("""^\*\s*(\d{1,3})$""")

    private val simpleQty = Regex(
        """^(\d{1,3})\s*(?:шт|wt|wт|шt|pcs)?\.?$""",
        RegexOption.IGNORE_CASE,
    )
    private val hexLike = Regex("""^[0-9A-Fa-f]{16,}$""")
    private val namePrefix = Regex("""^\d+\s*\*\s*\d+\s*""")

    private val itogVariant = Regex("""ит[о0ас]г""")

    private val discountMarker = Regex("""^[АAБB]\s+\d""")

    private val vatMarker = Regex("""^[АAБBСC]\s*:\s*""")

    private val vatOnly = Regex("""^н[аодd]?с:?\s*\d{1,3}\s*%?$""")

    private val vatToken = Regex("""(?:нас|нос|ндс|нdс)""")

    private val taxLine = Regex("""^:?\s*сно\s*:?\s*осн$""")

    private val trailingWeight = Regex("""\s+\d+[.,]\d{3}\s*$""")

    private val weightLine = Regex("""^(\d+[.,]\d{1,3})\s*([A-Za-zА-Яа-яΓγ]{0,4})\s*[xхX]?$""")

    private val skip = listOf(
        "итог", "ит0г", "к оплате", "сумма", "сума", "ндс", "скид",
        "без учета", "бонус", "баланс", "начислено", "сдача", "комисси",
        "терминал", "мерчант", "rrn", "k/a", "фн", "фд", "kkt", "кассир",
        "смена", "снена", "касса", "чек", "4ек", "документ", "приход",
        "безналичн", "наличн", "карта", "оплата", "пао", "сбербанк", "mir",
        "проверено", "место расчетов", "кат", "фнс",
    )

    fun parse(rawText: String, onDebug: ((String) -> Unit)? = null): List<ReceiptItemModel> {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        onDebug?.invoke("lines=${lines.size}")

        val result = mutableListOf<ReceiptItemModel>()
        var i = 0

        while (i < lines.size) {
            val line = lines[i]
            val normalized = normalizeForMatching(line)

            // длинные hex-строки (фискальные хеши) — не товар
            if (hexLike.matches(line.replace(" ", ""))) {
                onDebug?.invoke("[skip:hex] $line")
                i++
                continue
            }
            if (discountMarker.containsMatchIn(line)) {
                onDebug?.invoke("[skip:discount] $line")
                i++
                continue
            }
            if (vatMarker.containsMatchIn(line)) {
                onDebug?.invoke("[skip:vat] $line")
                i++
                continue
            }
            if (vatOnly.containsMatchIn(normalized)) {
                onDebug?.invoke("[skip:vat-only] $line")
                i++
                continue
            }
            if (taxLine.containsMatchIn(normalized)) {
                onDebug?.invoke("[skip:tax] $line")
                i++
                continue
            }
            if (weightQty(line) != null) {
                onDebug?.invoke("[skip:weight] $line")
                i++
                continue
            }

            val lowerRaw = line.lowercase()
            val skipMatch = skip.firstOrNull { it in normalized || it in lowerRaw }
            if (skipMatch != null) {
                onDebug?.invoke("[skip:$skipMatch] $line")
                i++
                continue
            }
            if (itogVariant.containsMatchIn(normalized)) {
                onDebug?.invoke("[skip:itog-variant] $line")
                i++
                continue
            }

            val amounts = amount.findAll(line).mapNotNull { toKopecks(it.value) }.toList()
            val qtyMatch = qty.find(line)
            var qtyValue = qtyMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1

            if (isTotalWithVat(line) && amounts.isNotEmpty()) {
                val total = amounts.last()
                var j = i + 1
                var qtyFromStar = 1
                var unitPrice: Long? = null
                var name: String? = null
                var nameIndex = -1

                while (j < lines.size && j <= i + 5) {
                    val next = lines[j]
                    if (j > i + 1 && isTotalWithVat(next)) break

                    val star = starQty.find(next)?.groupValues?.get(1)?.toIntOrNull()
                    if (star != null) {
                        qtyFromStar = star
                        j++
                        continue
                    }

                    val nextName = nameOf(next)
                    if (nextName != null) {
                        name = nextName
                        nameIndex = j
                        break
                    }

                    val nextAmounts = amount.findAll(next).mapNotNull { toKopecks(it.value) }.toList()
                    if (nextAmounts.isNotEmpty()) {
                        unitPrice = nextAmounts.last()
                        j++
                        continue
                    }

                    j++
                }

                if (name != null) {
                    val item = ReceiptItemModel(
                        receiptId = 0,
                        name = name,
                        qty = qtyFromStar.coerceAtLeast(1),
                        unitPrice = unitPrice ?: total,
                        total = total,
                    )
                    result += item
                    onDebug?.invoke(
                        "[item:amount-first] name='${item.name}' qty=${item.qty} unit=${item.unitPrice} total=${item.total}"
                    )
                    i = nameIndex + 1
                    continue
                }
            }

            val name = nameOf(line)
            if (name == null) {
                onDebug?.invoke("[skip:no-name] $line")
                i++
                continue
            }

            var total = pickTotal(line, amounts)
            var consumedNext = false
            var consumedUpTo = -1
            var unitPriceOverride: Long? = null

            if (total == null) {
                val weighted = scanWeightedBlock(lines, i + 1)
                if (weighted != null) {
                    total = weighted.total
                    unitPriceOverride = weighted.unit
                    consumedUpTo = weighted.nextIndex
                    onDebug?.invoke(
                        "[weighted] name='$name' total=$total unit=$unitPriceOverride"
                    )
                }
            }

            if (total == null && i + 1 < lines.size) {
                val qtyLine = simpleQty.find(lines[i + 1].trim())
                if (qtyLine != null && i + 2 < lines.size) {
                    val amountLine = lines[i + 2]
                    val qtyAmounts = amount.findAll(amountLine)
                        .mapNotNull { toKopecks(it.value) }
                        .toList()
                    if (qtyAmounts.isNotEmpty()) {
                        qtyValue = qtyLine.groupValues[1].toIntOrNull() ?: qtyValue
                        total = qtyAmounts.first()
                        consumedUpTo = i + 3
                        onDebug?.invoke(
                            "[qty-lookahead] '${lines[i + 1]}' -> qty=$qtyValue total=$total"
                        )
                    }
                }
            }

            if (total == null && i + 1 < lines.size) {
                val next = lines[i + 1]
                val nextAmounts = amount.findAll(next).mapNotNull { toKopecks(it.value) }.toList()
                val nextQty = qty.find(next)?.groupValues?.get(1)?.toIntOrNull()
                if (nextQty != null) qtyValue = nextQty
                if (nextAmounts.isNotEmpty()) {
                    total = nextAmounts.last()
                    consumedNext = true
                    onDebug?.invoke("[lookahead] '$next' -> total=$total qty=$qtyValue")
                }
            }

            if (total != null && total > 0) {
                val unitPrice = unitPriceOverride ?: when {
                    amounts.size >= 2 -> amounts.first()
                    qtyValue > 1 -> total / qtyValue
                    else -> total
                }
                val item = ReceiptItemModel(
                    receiptId = 0,
                    name = name,
                    qty = qtyValue.coerceAtLeast(1),
                    unitPrice = unitPrice,
                    total = total,
                )
                result += item
                onDebug?.invoke(
                    "[item] name='${item.name}' qty=${item.qty} unit=${item.unitPrice} total=${item.total} | raw='$line'"
                )
            } else {
                onDebug?.invoke("[skip:no-total] $line | amounts=$amounts")
            }

            i = when {
                consumedUpTo >= 0 -> consumedUpTo
                consumedNext -> i + 2
                else -> i + 1
            }
        }

        onDebug?.invoke("items=${result.size}")
        return result
    }

    private fun isTotalWithVat(line: String): Boolean {
        val firstAmount = amount.find(line) ?: return false
        val startsWithAmount = firstAmount.range.first == 0 ||
                (line.startsWith("=") && firstAmount.range.first == 1)
        return startsWithAmount && vatToken.containsMatchIn(normalizeForMatching(line))
    }

    private fun nameOf(line: String): String? {
        val qtyMatch = qty.find(line)
        val cut = listOfNotNull(
            amount.find(line)?.range?.first,
            qtyMatch?.range?.first,
            line.indexOf('=').takeIf { it >= 0 },
        ).minOrNull() ?: line.length

        val rawName = line.substring(0, cut).trim('=', '*', ' ', '-').trim()
        val name = rawName
            .replace(namePrefix, "")
            .replace(trailingWeight, "")
            .trim('.', ',', ':', '*', ' ', '-')
            .trim()

        return name.takeIf { candidate -> candidate.count { it.isLetter() } >= 3 }
    }

    private data class WeightedScan(
        val total: Long,
        val unit: Long?,
        val nextIndex: Int,
    )

    private fun weightQty(line: String): Double? {
        val match = weightLine.find(line.trim()) ?: return null
        val raw = match.groupValues[1].replace(',', '.')
        val decimals = raw.substringAfter('.', "").length
        val unit = match.groupValues[2]
        if (decimals == 2 && unit.isBlank()) return null
        return raw.toDoubleOrNull()
    }

    private fun scanWeightedBlock(lines: List<String>, start: Int): WeightedScan? {
        var j = start
        var weightSeen = false
        val amounts = mutableListOf<Long>()

        while (j < lines.size && j <= start + 5) {
            val line = lines[j]
            val normalized = normalizeForMatching(line)
            if (vatOnly.containsMatchIn(normalized) || vatMarker.containsMatchIn(line)) {
                j++
                continue
            }
            if (weightQty(line) != null) {
                weightSeen = true
                j++
                continue
            }
            val found = amount.findAll(line).mapNotNull { toKopecks(it.value) }.toList()
            if (found.isNotEmpty()) {
                amounts += found
                j++
                continue
            }
            break
        }

        if (!weightSeen || amounts.isEmpty()) return null
        return WeightedScan(
            total = amounts.last(),
            unit = amounts.dropLast(1).lastOrNull(),
            nextIndex = j,
        )
    }

    private fun pickTotal(line: String, amounts: List<Long>): Long? {
        val eq = line.indexOf('=')
        if (eq >= 0) {
            val after = line.substring(eq + 1)
            amount.find(after)?.value?.let { return toKopecks(it) }
        }
        return amounts.lastOrNull()
    }

    private fun toKopecks(raw: String): Long? =
        raw.replace(Regex("""[\s\u00A0]"""), "")
            .replace(',', '.')
            .toBigDecimalOrNull()
            ?.multiply(java.math.BigDecimal(100))
            ?.toLong()
}
