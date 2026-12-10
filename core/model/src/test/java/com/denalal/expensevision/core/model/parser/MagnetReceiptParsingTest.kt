package com.denalal.expensevision.core.model.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Чек "Магнит": у первой позиции количество стоит отдельной строкой "1wt."
 * между названием и ценой.
 */
class MagnetReceiptParsingTest {

    private val raw = """
        ММАГНИТ
        ИТОГ
        ДЕНА ЦЕНА СО СКИДКОЙ КОЛ-ВО
        2275 МАГНИТ МОРС БРУСНИЧНЫЙ 1Л Т/ПАКСКПК:12
        1wt.
        85.99
        85.99
        96.99
        1628 JUSTЕR НаП 6/а ТОНиз 3НЕрГ Га3 БИШНЯ/чЕр
        119.99
        1WT.
        119.99
        119.99
        оссия Шоколад молочный пористый белый 70/75г
        74.99
        1WT.
        74.99
        159,99
        3490 ПАГВИЦА ВОДА МИН ГаЗ 1.Зл ПЛ/БУТСАЯН:6
        67.99
        67.99
        1WT.
        67,99
        PH KKT 0009972520050642
        28.11.26 20:41
        ИТОГ
        348.96
    """.trimIndent()

    @Test
    fun `parses four items including the first one with standalone qty`() {
        val items = LineItemParser().parse(raw)

        assertEquals(4, items.size)
        assertTrue(items.none { it.name.contains("KKT") })

        val mors = items.first { it.name.contains("МОРС") }
        assertEquals(8599L, mors.total)
        assertEquals(1, mors.qty)

        assertEquals(11999L, items.first { it.name.contains("JUSTЕR") }.total)
        assertEquals(7499L, items.first { it.name.contains("Шоколад") }.total)
        assertEquals(6799L, items.first { it.name.contains("ВОДА") }.total)
        assertEquals(34896L, items.sumOf { it.total ?: 0L })
    }

    @Test
    fun `parses summary`() {
        val draft = ReceiptParser().parse(raw)

        assertEquals(34896L, draft.sum)
        assertEquals(LocalDate.of(2026, 11, 28), draft.date)
        assertTrue(draft.storeName.orEmpty().contains("МАГНИТ"))
    }
}
