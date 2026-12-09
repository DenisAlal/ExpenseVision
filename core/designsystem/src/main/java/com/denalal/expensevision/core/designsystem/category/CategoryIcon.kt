package com.denalal.expensevision.core.designsystem.category

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector
import com.denalal.expensevision.core.model.CategoryType

fun CategoryType.icon(): ImageVector = when (this) {
    CategoryType.GROCERY -> Icons.Default.ShoppingCart
    CategoryType.PHARMACY -> Icons.Default.LocalPharmacy
    CategoryType.CLOTHING -> Icons.Default.Checkroom
    CategoryType.BEAUTY -> Icons.Default.Brush
    CategoryType.ELECTRONICS -> Icons.Default.Devices
    CategoryType.HOME -> Icons.Default.Home
    CategoryType.BOOKS -> Icons.Default.MenuBook
    CategoryType.ENTERTAINMENT -> Icons.Default.SportsEsports
    CategoryType.SPORTS -> Icons.Default.FitnessCenter
    CategoryType.PETS -> Icons.Default.Pets
    CategoryType.JEWELRY -> Icons.Default.Diamond
    CategoryType.FLOWERS -> Icons.Default.LocalFlorist
    CategoryType.AUTOMOTIVE -> Icons.Default.DirectionsCar
    CategoryType.BABY -> Icons.Default.ChildCare
    CategoryType.ALCOHOL -> Icons.Default.LocalBar
    CategoryType.OTHER -> Icons.Default.MoreHoriz
}
