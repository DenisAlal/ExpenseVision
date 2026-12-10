package com.denalal.expensevision.feature.scan.component

import DatePickerField
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.feature.scan.R


@Composable
fun EditingContent(
    draft: ReceiptDraftModel,
    bitmap: Bitmap,
    onDraftChanged: (ReceiptDraftModel) -> Unit,
    onSave: () -> Unit,
) {
    var storeText by remember { mutableStateOf(draft.storeName ?: "") }
    var sumText by remember { mutableStateOf(formatRub(draft.sum)) }
    var categoryExpanded by remember { mutableStateOf(false) }
    val selectedCategory = draft.category
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

    var isFullscreen by remember { mutableStateOf(false) }

    if (isFullscreen) {
        FullscreenImageDialog(
            imageBitmap = imageBitmap,
            onDismiss = { isFullscreen = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            stringResource(R.string.scan_confirm_title),
            modifier = Modifier.padding(start = 60.dp, top = 5.dp),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(15.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .clickable { isFullscreen = true }) {
                Image(
                    bitmap = imageBitmap,
                    modifier = Modifier
                        .heightIn(max = 260.dp),
                    contentScale = ContentScale.Fit,
                    contentDescription = null
                )
            }
            Column(modifier = Modifier.weight(0.65f),) {
                OutlinedTextField(
                    value = storeText,
                    onValueChange = {
                        storeText = it
                        onDraftChanged(draft.copy(storeName = it.ifBlank { null }))
                    },
                    label = { Text(stringResource(R.string.scan_store)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = sumText,
                    onValueChange = {
                        sumText = it
                        onDraftChanged(draft.copy(sum = parseRub(it)))
                    },
                    label = { Text(stringResource(R.string.scan_sum)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                DatePickerField(
                    date = draft.date,
                    onDateSelected = { newDate ->
                        onDraftChanged(draft.copy(date = newDate))
                    },
                )
                Spacer(Modifier.height(12.dp))
                Box {
                    OutlinedButton(
                        onClick = { categoryExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                R.string.scan_category,
                                stringResource(selectedCategory.labelRes())
                            )
                        )
                    }
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        CategoryType.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(stringResource(category.labelRes())) },
                                onClick = {
                                    onDraftChanged(draft.copy(category = category))
                                    categoryExpanded = false
                                },
                            )
                        }
                    }
                }
            }

        }
        ItemsEditor(
            items = draft.items,
            onItemsChanged = { onDraftChanged(draft.copy(items = it)) },
        )
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.scan_save))
        }
    }
}

@Composable
private fun ItemsEditor(
    items: List<ReceiptItemModel>,
    onItemsChanged: (List<ReceiptItemModel>) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Позиции", style = MaterialTheme.typography.titleMedium)

        items.forEachIndexed { index, item ->
            ItemRow(
                item = item,
                onChange = { updated ->
                    onItemsChanged(items.toMutableList().also { it[index] = updated })
                },
                onDelete = {
                    onItemsChanged(items.filterIndexed { i, _ -> i != index })
                },
            )
        }

        OutlinedButton(
            onClick = {
                onItemsChanged(
                    items + ReceiptItemModel(
                        receiptId = 0,
                        name = "",
                        qty = 1,
                        unitPrice = null,
                        total = null,
                    )
                )
            },
        ) { Text("Добавить позицию") }
    }
}

@Composable
private fun ItemRow(
    item: ReceiptItemModel,
    onChange: (ReceiptItemModel) -> Unit,
    onDelete: () -> Unit,
) {
    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                2.dp,
                shape = cardShape,
                spotColor = MaterialTheme.colorScheme.onSurface,
            )
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = item.name,
                    onValueChange = { onChange(item.copy(name = it)) },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = item.qty.toString(),
                    onValueChange = { onChange(item.copy(qty = it.toIntOrNull() ?: 1)) },
                    label = { Text("Кол-во") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f),
                )
                OutlinedTextField(
                    value = formatRub(item.unitPrice),
                    onValueChange = { onChange(item.copy(unitPrice = parseRub(it))) },
                    label = { Text("Цена") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = formatRub(item.total),
                    onValueChange = { onChange(item.copy(total = parseRub(it))) },
                    label = { Text("Сумма") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun formatRub(minor: Long?): String {
    if (minor == null) return ""
    val rub = minor / 100
    val kop = minor % 100
    return "$rub,${kop.toString().padStart(2, '0')}"
}

private fun parseRub(text: String): Long? {
    val cleaned = text.replace(" ", "").replace(',', '.').trim()
    return cleaned.toBigDecimalOrNull()
        ?.multiply(java.math.BigDecimal(100))
        ?.toLong()
}
