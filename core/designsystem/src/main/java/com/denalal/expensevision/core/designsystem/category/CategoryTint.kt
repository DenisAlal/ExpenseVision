package com.denalal.expensevision.core.designsystem.category
import androidx.compose.ui.graphics.Color
import com.denalal.expensevision.core.model.CategoryType

fun CategoryType.tint(): Color = when (this) {
    CategoryType.GROCERY      -> Color(0xFF10B981) // изумруд
    CategoryType.PHARMACY     -> Color(0xFF3B82F6) // синий
    CategoryType.CLOTHING     -> Color(0xFF8B5CF6) // фиолетовый
    CategoryType.BEAUTY       -> Color(0xFFEC4899) // розовый
    CategoryType.ELECTRONICS  -> Color(0xFF6366F1) // индиго
    CategoryType.HOME         -> Color(0xFFF59E0B) // амбер
    CategoryType.BOOKS        -> Color(0xFF14B8A6) // бирюза
    CategoryType.ENTERTAINMENT-> Color(0xFFF97316) // оранжевый
    CategoryType.SPORTS       -> Color(0xFF22C55E) // зелёный
    CategoryType.PETS         -> Color(0xFFA855F7) // пурпурный
    CategoryType.JEWELRY      -> Color(0xFFEAB308) // золотой
    CategoryType.FLOWERS      -> Color(0xFFF472B6) // розовый
    CategoryType.AUTOMOTIVE   -> Color(0xFF64748B) // графит
    CategoryType.BABY         -> Color(0xFF38BDF8) // голубой
    CategoryType.ALCOHOL      -> Color(0xFFDC2626) // красный
    CategoryType.OTHER        -> Color(0xFF94A3B8) // серый
}