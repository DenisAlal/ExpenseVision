package com.denalal.expensevision.core.database.seed

import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import java.time.LocalDate
import kotlin.random.Random

data class DemoReceipt(
    val receipt: ReceiptModel,
    val items: List<ReceiptItemModel>,
)

/**
 * Демо-данные для разработки/портфолио.
 *
 * Генерируются детерминированно (Random(42)): 60 чеков за ~4 месяца,
 * по 2–6 позиций, суммы в копейках, сумма чека = сумма позиций.
 * Категории и магазины разные — чтобы работали фильтры и статистика.
 */
object DemoReceipts {

    private data class Store(
        val name: String,
        val category: CategoryType,
        val items: List<Pair<String, Long>>, // название -> цена за 1 шт в копейках
    )

    private fun store(name: String, category: CategoryType, vararg items: Pair<String, Long>) =
        Store(name, category, items.toList())

    private val stores: List<Store> = listOf(
        // ---------- Продукты ----------
        store(
            "Лента", CategoryType.GROCERY,
            "Молоко 2,5%" to 89_90,
            "Хлеб бородинский" to 54_90,
            "Яйца С1 10 шт" to 109_90,
            "Сыр Российский" to 349_90,
            "Куриное филе" to 289_90,
            "Бананы 1 кг" to 119_90,
            "Кофе Jacobs" to 399_90,
            "Макароны" to 89_90,
        ),
        store(
            "Магнит", CategoryType.GROCERY,
            "Кефир 1%" to 79_90,
            "Хлеб белый" to 39_90,
            "Сметана 20%" to 89_90,
            "Сосиски" to 199_90,
            "Помидоры 1 кг" to 149_90,
            "Огурцы 1 кг" to 99_90,
            "Чай чёрный" to 149_90,
            "Печенье овсяное" to 79_90,
        ),
        store(
            "Пятёрочка", CategoryType.GROCERY,
            "Молоко 1 л" to 79_90,
            "Батон нарезной" to 39_90,
            "Творог 5%" to 109_90,
            "Масло сливочное" to 179_90,
            "Сахар 1 кг" to 89_90,
            "Рис 1 кг" to 99_90,
            "Гречка 1 кг" to 109_90,
            "Шоколад молочный" to 99_90,
        ),
        store(
            "ВкусВилл", CategoryType.GROCERY,
            "Йогурт натуральный" to 89_90,
            "Сыр твёрдый" to 399_90,
            "Авокадо" to 129_90,
            "Хлеб цельнозерновой" to 79_90,
            "Смузи" to 159_90,
            "Куриная грудка" to 329_90,
        ),
        store(
            "Ашан", CategoryType.GROCERY,
            "Вода питьевая 5 л" to 89_90,
            "Сок яблочный 1 л" to 129_90,
            "Картофель 1 кг" to 59_90,
            "Морковь 1 кг" to 49_90,
            "Лук 1 кг" to 39_90,
            "Соль" to 29_90,
            "Специи" to 79_90,
        ),

        // ---------- Красота ----------
        store(
            "Летуаль", CategoryType.BEAUTY,
            "Тушь для ресниц" to 899_90,
            "Помада" to 1_299_90,
            "Крем для лица" to 1_599_90,
            "Шампунь" to 699_90,
            "Парфюм" to 4_999_90,
            "Маска для волос" to 899_90,
        ),
        store(
            "Золотое Яблоко", CategoryType.BEAUTY,
            "Тональный крем" to 1_899_90,
            "Гель для душа" to 499_90,
            "Лак для ногтей" to 299_90,
            "Бальзам для губ" to 399_90,
            "Тени для век" to 1_499_90,
            "Мицеллярная вода" to 599_90,
        ),

        // ---------- Аптека ----------
        store(
            "Аптека 36,6", CategoryType.PHARMACY,
            "Парацетамол" to 89_90,
            "Витамин C" to 299_90,
            "Пластырь" to 79_90,
            "Антисептик" to 199_90,
            "Маска медицинская" to 49_90,
            "Термометр" to 499_90,
        ),
        store(
            "Ригла", CategoryType.PHARMACY,
            "Ибупрофен" to 159_90,
            "Витамин D" to 599_90,
            "Крем от солнца" to 899_90,
            "Спрей для носа" to 249_90,
            "Бинт" to 49_90,
            "Грелка" to 399_90,
        ),

        // ---------- Электроника ----------
        store(
            "М.Видео", CategoryType.ELECTRONICS,
            "Наушники" to 2_999_90,
            "Кабель USB-C" to 599_90,
            "Зарядное устройство" to 1_499_90,
            "Мышь" to 999_90,
            "Флешка 64 GB" to 899_90,
            "Роутер" to 3_499_90,
        ),
        store(
            "DNS", CategoryType.ELECTRONICS,
            "Клавиатура" to 1_999_90,
            "Веб-камера" to 2_499_90,
            "Powerbank" to 1_999_90,
            "SSD 512 GB" to 3_999_90,
            "Колонка" to 2_999_90,
        ),

        // ---------- Дом и ремонт ----------
        store(
            "OBI", CategoryType.HOME,
            "Краска" to 1_299_90,
            "Кисть" to 199_90,
            "Шурупы" to 149_90,
            "Полка" to 999_90,
            "Светильник" to 1_499_90,
            "Плитка" to 899_90,
        ),
        store(
            "Леруа Мерлен", CategoryType.HOME,
            "Ламинат" to 1_999_90,
            "Плинтус" to 399_90,
            "Клей" to 299_90,
            "Грунтовка" to 499_90,
            "Розетка" to 199_90,
            "Кабель" to 599_90,
        ),

        // ---------- Одежда ----------
        store(
            "Zara", CategoryType.CLOTHING,
            "Футболка" to 1_499_90,
            "Джинсы" to 3_999_90,
            "Носки" to 399_90,
            "Куртка" to 6_999_90,
            "Шапка" to 999_90,
            "Ремень" to 1_999_90,
        ),
        store(
            "H&M", CategoryType.CLOTHING,
            "Свитер" to 2_499_90,
            "Рубашка" to 1_999_90,
            "Платье" to 2_999_90,
            "Перчатки" to 799_90,
            "Шарф" to 999_90,
        ),

        // ---------- Спорт ----------
        store(
            "Спортмастер", CategoryType.SPORTS,
            "Кроссовки" to 4_999_90,
            "Футболка" to 1_299_90,
            "Гантели" to 1_999_90,
            "Коврик" to 999_90,
            "Бутылка" to 599_90,
            "Рюкзак" to 2_499_90,
        ),
        store(
            "Декатлон", CategoryType.SPORTS,
            "Велосипед" to 14_999_90,
            "Шлем" to 1_999_90,
            "Перчатки" to 799_90,
            "Термос" to 999_90,
            "Палатка" to 5_999_90,
        ),

        // ---------- Книги ----------
        store(
            "Читай-город", CategoryType.BOOKS,
            "Книга" to 699_90,
            "Блокнот" to 299_90,
            "Ручка" to 149_90,
            "Тетрадь" to 89_90,
            "Настольная игра" to 1_999_90,
        ),

        // ---------- Детские товары ----------
        store(
            "Детский мир", CategoryType.BABY,
            "Подгузники" to 1_299_90,
            "Бутылочка" to 499_90,
            "Соска" to 199_90,
            "Крем детский" to 299_90,
            "Развивающая игрушка" to 899_90,
        ),

        // ---------- Зоотовары ----------
        store(
            "Четыре лапы", CategoryType.PETS,
            "Корм для кошек" to 1_299_90,
            "Наполнитель" to 599_90,
            "Игрушка" to 299_90,
            "Поводок" to 799_90,
            "Лакомство" to 249_90,
        ),

        // ---------- Украшения ----------
        store(
            "SUNLIGHT", CategoryType.JEWELRY,
            "Серьги" to 2_999_90,
            "Цепочка" to 4_999_90,
            "Браслет" to 3_999_90,
            "Кольцо" to 5_999_90,
            "Подвеска" to 1_999_90,
        ),

        // ---------- Цветы ----------
        store(
            "Цветочная лавка", CategoryType.FLOWERS,
            "Букет роз" to 1_999_90,
            "Тюльпаны" to 999_90,
            "Орхидея" to 1_499_90,
            "Упаковка" to 199_90,
            "Открытка" to 99_90,
        ),

        // ---------- Авто ----------
        store(
            "Автодок", CategoryType.AUTOMOTIVE,
            "Моторное масло" to 2_999_90,
            "Фильтр" to 899_90,
            "Щётки стеклоочистителя" to 999_90,
            "Антифриз" to 599_90,
            "Омыватель" to 299_90,
        ),

        // ---------- Алкоголь ----------
        store(
            "Красное и Белое", CategoryType.ALCOHOL,
            "Вино" to 899_90,
            "Пиво" to 199_90,
            "Виски" to 2_999_90,
            "Шампанское" to 1_299_90,
            "Сидр" to 299_90,
        ),

        // ---------- Развлечения ----------
        store(
            "Леонардо", CategoryType.ENTERTAINMENT,
            "Набор для творчества" to 799_90,
            "Пазл" to 599_90,
            "Краски" to 499_90,
            "Кисти" to 299_90,
        ),
    )

    /**
     * @param today опорная дата (для тестов/превью)
     * @param count сколько чеков сгенерировать
     */
    fun all(today: LocalDate = LocalDate.now(), count: Int = 60): List<DemoReceipt> {
        val random = Random(42)
        val result = ArrayList<DemoReceipt>(count)
        var dayOffset = 0

        repeat(count) {
            val store = stores[random.nextInt(stores.size)]
            val itemCount = (2 + random.nextInt(5)).coerceAtMost(store.items.size)
            val chosen = store.items.shuffled(random).take(itemCount)

            val items = chosen.map { (name, price) ->
                val qty = 1 + random.nextInt(3)
                ReceiptItemModel(
                    receiptId = 0,
                    name = name,
                    qty = qty,
                    unitPrice = price,
                    total = price * qty,
                )
            }

            val sum = items.sumOf { it.total ?: 0L }
            result += DemoReceipt(
                receipt = ReceiptModel(
                    date = today.minusDays(dayOffset.toLong()),
                    sum = sum,
                    storeName = store.name,
                    category = store.category,
                ),
                items = items,
            )

            dayOffset += 1 + random.nextInt(3) // 1–3 дня между чеками
        }

        return result
    }
}
