package com.denalal.expensevision.core.model.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Вариант OCR того же чека SPAR (14:03), где:
 * - "ИТОГО" сверху — заголовок колонки, а цена 1549.99 выше итога;
 * - строка скидки "А 50.0C1";
 * - НДС "А: HAC 222";
 * - мусорная строка "оп" перед "4EK 0300 ИT0Г 929.98".
 */
class SparReceiptVariantParsingTest {

    private val raw = """
        6
        ОСО "ИНВЕСТ РЕСТОРАЦИЯ"
        З0С99, Г. НОЕОСИБИРСК, УЛ. КАМЕНСКАЯ, 44
        (ПРАХОД)
        КАССОВЫЙ ЧЕК № 320
        ЦЕНА
        ЦЕНА СО
        =ИТОГО
        КОЛ-BО
        СкиДкой
        СКИДКА
        1549.99
        1 *532116 ШT. ТОРТ КАРАМЕЛЬНЫЙ
        =499.99
        ( 499.99
        А 50.0C1
        469.99
        2 *588731. ШТ. 10РТ ЧЕРНИЧНЫЙ 6 4
        =429.99
        429.99
        В 40.0С1
        C: HAC 0%
        B: НДC 10%
        А: HAC 222
        =1019.98
        СУМНА ЧЕКА БЕЗ УЧЕТА СКИДОК
        =90.00
        ВАЦА СУННАРНАЯ СКИДКА:
        * - ТОВАР УЧАСТВУЕТ В АКЦИИ
        БАНКОВСКИЕ ОПЛАТЫ
        4EK 0274
        21:12
        03.12.26
        ОПЛΑΤΑ
        ПАО СБЕРЬАНК
        M:541000021358
        T: 23794091
        A0000006581010
        MIR
        ***************4297
        KAPTA:CE4>
        929.98
        СУМНА (РУ5):
        КОМИССИЯ ЗА ОПЕРАЦИЮ - О РУБ.
        СДОБРЕНО
        633716824830
        K/A: JZZVYH RRN:
        ПОДПИСЬ КЛИЕНТА НЕ ТРЕБУЕТСЯ
        0D8BC725F03AAF662EC8F60203F9F054
        929.98
        ИТОГО К ОПЛАТЕ
        =929.98
        БЕЗНАЛИЧНЫМИ
        =39.09
        CYMA НAC 10%
        =90.16
        СУКМА НДС 222
        САЙТ АЛЯ ПРОСМОТРА ЧЕКА: РLАТЕОРМАОFО.РU
        ОMEHA 0370 KACCA 0614
        оп
        4EK 0300 ИT0Г 929.98
        3H KKT 0128203013
        4H 7332440900176446
        PH KKT 0005723911016055
        HH 7017178115

        А
        : сно: осн
         122940 2039421240
        03.12.26 21:05 CAMT ΦHC: WWW.NALOG.GOV.RU
        МЕСТО РАСЧЕТОВ: СУПЕРМАРКЕТ "SPAR"
        КАССИР:
        AB10MA1 320123202100027
    """.trimIndent()

    @Test
    fun `parses only two cake items`() {
        val items = LineItemParser().parse(raw)

        assertEquals(2, items.size)
        assertTrue(items[0].name.contains("ТОРТ"))
        assertEquals(49999L, items[0].total)
        assertTrue(items[1].name.contains("ЧЕРНИЧНЫЙ"))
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
