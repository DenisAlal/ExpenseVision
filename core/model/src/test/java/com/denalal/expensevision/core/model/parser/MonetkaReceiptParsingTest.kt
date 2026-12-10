package com.denalal.expensevision.core.model.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Чек "МОНЕТКА": один весовой товар.
 * ОГУРЦЫ → HAC10% → 0.948KΓ x → 139.99 → 132.71.
 */
class MonetkaReceiptParsingTest {

    private val raw = """
        000 "ЭЛЕМЕНТ-ТРЕЙД"
        630099, Г. НОВОСИБИРСК, УЛ. КАМЕНСКАЯ, д. 32
        КАССОВЫЙ ЧЕК ПРИХОД
        ЧEК: 113.146.73
        НДС
        КОЛ-ВО
        НАИНЕНОВАНИЕ
        ЦЕНА
        СТОИМОСТЬ
        ОГУРЦЫ ГЛАДКИЕ, КГ
        HAC10%
        0.948KΓ x
        139.99
        132.71
        ИТОГ:
        .132.71
        ВКЛЮЧАЯ НАЛОГИ: СУММА НДС 10%
        .12.06
        ОПЛАТА: БЕЗНАЛИЧНЫМИ.
        .132.71
        04.12.2026 16:46 CYMMA(PYБ):132.71 KAPTA:*4297 MIR CREDIT OДOБP
        EHO RRN:633853908862 K/ABT:E84L08 M:441000222955 T:38588405 KOM
        (РУБ):0 ЧEК:0071 0ПЛАТА 51Е389С3303ВЕ6АСD89В37ЕВ32АС5Е23ЕA0В68С
        ИНН:6674121179 ФН:7384440901410876 4EK:73
        PH KKT:0009164704032474 3H KKT:02005029161
        СНЕНА:146 МЕСТО РАСЧЕТОВ:МАГАЗИН "МОНЕТКА"
        КАССИР:ПОКУПАТЕЛЬ 04.12.26 16:46 ФД:21092
        ЭЛ. АДР. ОТПРАВИТЕЛЯ:ЕСНЕСКО1-ОFD.RU
        CAйT ΦHC:WN.NALOG.GOU.RU ΦП:1839555997
        CП802-Ф
    """.trimIndent()

    @Test
    fun `parses one weighted item and skips receipt number`() {
        val items = LineItemParser().parse(raw)

        assertEquals(1, items.size)
        val item = items.single()
        assertTrue(item.name.contains("ОГУРЦЫ"))
        assertEquals(13271L, item.total)
        assertEquals(13999L, item.unitPrice)
    }

    @Test
    fun `parses summary total date and store`() {
        val draft = ReceiptParser().parse(raw)

        assertEquals(13271L, draft.sum)
        assertEquals(LocalDate.of(2026, 12, 4), draft.date)
        assertEquals("МАГАЗИН \"МОНЕТКА\"", draft.storeName)
    }
}
