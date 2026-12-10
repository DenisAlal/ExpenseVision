package com.denalal.expensevision.core.model.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MixedReceiptParsingTest {

    @Test
    fun `all VAT-only OCR variants and tax lines are skipped`() {
        val raw = """
            HAC 22%
            HAC 22
            HOC 22
            HDC 22%
            HAC 107
            HAC 227
            HOC 10%
            HDC 10%
            HAC 10%
            BE3НАЛИЧНЫМИ
            =14.38
            сно осн
            MIR
        """.trimIndent()

        assertEquals(0, LineItemParser().parse(raw).size)
    }

    @Test
    fun `vAT lines are not items and weights are not prices`() {
        val raw = """
            Чижик
            7573FUN UP HAN.ORICIN.M/E 0.450
            59.00
            HAC 22%
            Томаты 1KГ
            161.99
            HAC 107
            199.00
            199.00*0.814 Kr
            ГРУШИ 1КГ
            131.05
            253.00*0.506 Kr
            259.00
            НАЛИЧНЫНИ:
            187.18
            MIR
            352.04 Кониссия 3а операцию 0 Руб.
            ИТОГ:
            352.04
        """.trimIndent()

        val items = LineItemParser().parse(raw)

        assertEquals(3, items.size)
        assertTrue(items.none { it.name.contains("HAC") })
        assertTrue(items.none { it.name.contains("НАЛИЧ") })
        assertTrue(items.none { it.name == "MIR" })

        val up = items.first { it.name.contains("FUN UP") }
        assertEquals(5900L, up.total)
        assertEquals(16199L, items.first { it.name.contains("Томаты") }.total)
        assertEquals(13105L, items.first { it.name.contains("ГРУШИ") }.total)

        val draft = ReceiptParser().parse(raw)
        assertEquals(35204L, draft.sum)
        assertEquals("Чижик", draft.storeName)
    }

    @Test
    fun `amount before name layout - total belongs to the next name`() {
        val raw = """
            000 "0'КЕЙ"
            630017, НОВОСИБИРСКАЯ ОБЛ., Г.НОВОСИБИРСК,
            УЛ. ВОЕННАЯ, 0.5
            KACCA:0002 KACCИP:
            СМEНА N: 0005
            (ПРИХОД)
            ДОКУМЕНТ НА ПРОДАЖУ 156
            =158.15 HAC 10%
            *1
            158.15
            НЕКТАР ВОНУИДА ЯБЛОЧНО
            =358.08 HAC 22%
            *4
            89.52
            WAP НOМECL 8CМ CBEPКАЮ
            =348.16 HAC 22%
            *1
            348.16
            БУСЫ НС 1,4CМ*5М ЦB.ЖЕ
            =397.89 HAC 22%
            *1
            397.89
            ШПИЛЬ PLATINUM CHOICE
            =298.41 HAC 22%
            *1
            298.41
            H-P УКРАШEH.HОМECLUB Ж
            29.11.26 18:20
            ИТОГО К ОПЛАТЕ С УЧЕТОМ СКИДКИ
            =1560.69
        """.trimIndent()

        val items = LineItemParser().parse(raw)

        assertEquals(5, items.size)
        assertEquals(15815L, items[0].total)
        assertTrue(items[0].name.contains("НЕКТАР"))
        assertEquals(35808L, items[1].total)
        assertEquals(4, items[1].qty)
        assertEquals(8952L, items[1].unitPrice)
        assertTrue(items[1].name.contains("WAP"))
        assertEquals(34816L, items[2].total)
        assertTrue(items[2].name.contains("БУСЫ"))
        assertEquals(39789L, items[3].total)
        assertTrue(items[3].name.contains("ШПИЛЬ"))
        assertEquals(29841L, items[4].total)
        assertTrue(items[4].name.contains("H-P"))
        assertEquals(156069L, items.sumOf { it.total ?: 0L })

        val draft = ReceiptParser().parse(raw)
        assertEquals(156069L, draft.sum)
    }
}
