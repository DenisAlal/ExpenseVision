package com.denalal.expensevision.core.designsystem.category

import androidx.annotation.StringRes
import com.denalal.expensevision.core.designsystem.R
import com.denalal.expensevision.core.model.CategoryType

/** Локализованные подписи категорий живут в UI-слое, а не в :core:model. */
@StringRes
fun CategoryType.labelRes(): Int = when (this) {
    CategoryType.GROCERY -> R.string.category_grocery
    CategoryType.PHARMACY -> R.string.category_pharmacy
    CategoryType.CLOTHING -> R.string.category_clothing
    CategoryType.BEAUTY -> R.string.category_beauty
    CategoryType.ELECTRONICS -> R.string.category_electronics
    CategoryType.HOME -> R.string.category_home
    CategoryType.BOOKS -> R.string.category_books
    CategoryType.ENTERTAINMENT -> R.string.category_entertainment
    CategoryType.SPORTS -> R.string.category_sports
    CategoryType.PETS -> R.string.category_pets
    CategoryType.JEWELRY -> R.string.category_jewelry
    CategoryType.FLOWERS -> R.string.category_flowers
    CategoryType.AUTOMOTIVE -> R.string.category_automotive
    CategoryType.BABY -> R.string.category_baby
    CategoryType.ALCOHOL -> R.string.category_alcohol
    CategoryType.OTHER -> R.string.category_other
}
