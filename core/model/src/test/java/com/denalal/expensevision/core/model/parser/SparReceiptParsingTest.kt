package com.denalal.expensevision.core.model.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SparReceiptParsingTest {

    private val raw = """
        6
        ОСО "ИНВЕСТ РЕСТОРАЈИЯ"
        З0С99, Г. НОЕОСИБИРСК, УЛ. КАМЕНСКАЯ, 44
        (ПРИХОД)
        КАССОВЫЙ ЧЕК № 320
        ЦЕНА
        ЦЕНА СО
        =1ОГ0
        КОЛ-BО
        скидкой
        CKИДKА
        549.99
        1 *532116 ШT. Т0РТ КАРАМЕЛЬНЫЙ
        =499.99
        1
        499.99
        А 50.00
        469.99
        2 *588731. ШТ. Т0РТ ЧЕРНИЧНЫЙ Б
        =429.99
        3
        429.99
        В 40.00
        *
        C: HAC 0%
        B: HAC 10%
        А: НДC 222
        =1019.98
        СУМНА ЧЕКА БЕЗ УЧЕТА СКИДОК
        =90.00
        ВАЦА СУННАРНАЯ СКИДКА:
        * - ТОБАР УЧАСТВУЕТ В АКЦИИ
        БАНКОВСКИЕ ОПЛАТЫ
        4EK 0274
        21:12
        03.12.26
        ОПЛΑΤΑ
        ПАО СБЕРЕАНК
        M: 641000021358
        т: 23794091
        A0000006581010
        MIR
        ***************4237
        KAPTA:(E4>
        929.98
        СУММА (РУ):
        КОМИССИЯ ЗА СПЕРАЦИЮ - О РУБ.
        СДОБРЕНО
        K/A: JZ3VYH RRN:533716824830
        ПОДПИСЬ КЛИЕНТА НЕ ТРЕБУЕТСЯ
        0D8BC725F03AAFB62EC8F60203F9F054
        929.98
        ИТОГО К ОПЛАТЕ
        929.98
        БЕЗНАЛИЧНЫМИ
        =39.09
        CYMA НAC 10%
        =90.16
        СYКМА НДC 222
        САЙТ ДЛЯ ПРОСМОТРА ЧЕКА: PLАТЕОРМАОFО.RU
        СНEHA 0370 KACCA 0614
        4EK 0300 ИТCГ 929.98
        3H KKT 0128209013
        4H7332440900176446
        PH KKT 0005723911016055
        MHH 7017178115
        : сHО: ОCH
        Ф 122940  2039421240
        03.12.26 21:C5 CAMT ΦHC: WWW.NALOG. GOV.RU
        МЕСТО РАСЧЕТОВ: СУПIЕРМАРКЕТ "SPAR"
        KAСCIP:
        лотонлт
    """.trimIndent()

    @Test
    fun `parses only two cake items`() {
        val items = LineItemParser().parse(raw)

        assertEquals(2, items.size)
        assertTrue(items[0].name.contains("Т0РТ"))
        assertEquals(49999L, items[0].total)
        assertTrue(items[1].name.contains("Т0РТ ЧЕРНИЧНЫЙ"))
        assertEquals(42999L, items[1].total)
    }

    @Test
    fun `parses summary total and store`() {
        val draft = ReceiptParser().parse(raw)

        assertEquals(LocalDate.of(2026, 12, 3), draft.date)
        assertEquals(92998L, draft.sum)
        assertTrue(draft.storeName.orEmpty().contains("SPAR"))
    }
}
