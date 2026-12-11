package com.denalal.expensevision.feature.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.designsystem.button.CircleBackButton
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.designsystem.receipt.ReceiptIcon
import com.denalal.expensevision.core.designsystem.text.formatMoney
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import com.denalal.expensevision.feature.details.component.ReceiptDateField
import com.denalal.expensevision.feature.details.component.ReceiptImagePreview
import java.math.BigDecimal
import java.time.format.DateTimeFormatter
import com.denalal.expensevision.core.designsystem.R as RD

private val DetailsDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@Composable
fun ReceiptDetailsScreen(
    onNavigateBack: () -> Unit,
    topPadding: Dp,
    bottomBarPadding: Dp,
    viewModel: ReceiptDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            onNavigateBack()
        }
    }

    BackHandler(enabled = state.isEditing) {
        viewModel.cancelEditing()
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.details_delete_title)) },
            text = { Text(stringResource(R.string.details_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                ) {
                    Text(stringResource(R.string.details_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.details_cancel))
                }
            },
        )
    }

    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.receipt == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        if (state.error == ReceiptDetailsError.NOT_FOUND) {
                            R.string.details_not_found
                        } else {
                            R.string.details_error
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        else -> {
            DetailsContent(
                state = state,
                viewModel = viewModel,
                onBack = {
                    if (state.isEditing) viewModel.cancelEditing()
                    else onNavigateBack()
                },
                onDelete = { showDeleteDialog = true },
                topPadding = topPadding,
                bottomBarPadding = bottomBarPadding,
            )
        }
    }
}

@Composable
private fun DetailsContent(
    state: ReceiptDetailsUiState,
    viewModel: ReceiptDetailsViewModel,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    topPadding: Dp,
    bottomBarPadding: Dp,
) {
    val receipt = state.receipt ?: return
    val draft = state.draft ?: receipt

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topPadding + 8.dp,
            bottom = bottomBarPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DetailsHeader(
                isEditing = state.isEditing,
                isSaving = state.isSaving,
                isDeleting = state.isDeleting,
                onBack = onBack,
                onDelete = onDelete,
                onSaveOrEdit = {
                    if (state.isEditing) viewModel.save()
                    else viewModel.startEditing()
                },
            )
        }

        if (state.error != null) {
            item {
                Text(
                    text = detailsErrorText(state.error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (state.isEditing) {
            item {
                EditReceiptFields(
                    draft = draft,
                    viewModel = viewModel,
                )
            }
            item {
                ItemsEditor(
                    items = draft.items,
                    onItemsChanged = viewModel::onItemsChange,
                )
            }
        } else {
            item { ViewReceiptFields(receipt) }
            item { ItemsList(receipt.items) }
        }
    }
}

@Composable
private fun DetailsHeader(
    isEditing: Boolean,
    isSaving: Boolean,
    isDeleting: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSaveOrEdit: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleBackButton(onClick = onBack)

        Spacer(Modifier.width(12.dp))

        Text(
            text = stringResource(R.string.details_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        IconButton(
            onClick = onDelete,
            enabled = !isSaving && !isDeleting,
        ) {
            if (isDeleting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.details_delete),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }

        IconButton(
            onClick = onSaveOrEdit,
            enabled = !isSaving && !isDeleting,
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                    contentDescription = stringResource(
                        if (isEditing) R.string.details_save else R.string.details_edit
                    ),
                )
            }
        }
    }
}

@Composable
private fun EditReceiptFields(
    draft: ReceiptModel,
    viewModel: ReceiptDetailsViewModel,
) {
    var sumText by remember(draft.id) { mutableStateOf(formatRub(draft.sum)) }
    var categoryExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ReceiptImagePreview(
            imagePath = draft.imagePath,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            fallback = {
                ReceiptIcon(draft.category, 64.dp)
            },
        )

        OutlinedTextField(
            value = draft.storeName.orEmpty(),
            onValueChange = viewModel::onStoreNameChange,
            label = { Text(stringResource(R.string.details_store)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = sumText,
            onValueChange = {
                sumText = it
                viewModel.onSumChange(parseRub(it) ?: 0L)
            },
            label = { Text(stringResource(R.string.details_sum)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        ReceiptDateField(
            date = draft.date,
            onDateSelected = viewModel::onDateChange,
        )

        Box {
            OutlinedButton(
                onClick = { categoryExpanded = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(
                        R.string.details_category,
                        stringResource(draft.category.labelRes()),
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
                            viewModel.onCategoryChange(category)
                            categoryExpanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewReceiptFields(receipt: ReceiptModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ReceiptImagePreview(
            imagePath = receipt.imagePath,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            fallback = {
                ReceiptIcon(receipt.category, 72.dp)
            },
        )

        Text(
            text = receipt.storeName.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    R.string.details_category,
                    stringResource(receipt.category.labelRes()),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = receipt.date.format(DetailsDateFormatter),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = stringResource(
                RD.string.receipt_amount_rub,
                formatMoney(receipt.sum),
            ),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ItemsEditor(
    items: List<ReceiptItemModel>,
    onItemsChanged: (List<ReceiptItemModel>) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.details_items),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        items.forEachIndexed { index, item ->
            ItemEditRow(
                item = item,
                onChange = { updated ->
                    onItemsChanged(
                        items.toMutableList().also { it[index] = updated }
                    )
                },
                onDelete = {
                    onItemsChanged(
                        items.filterIndexed { i, _ -> i != index }
                    )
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.details_add_item))
        }
    }
}

@Composable
private fun ItemEditRow(
    item: ReceiptItemModel,
    onChange: (ReceiptItemModel) -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp),
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = item.name,
                onValueChange = { onChange(item.copy(name = it)) },
                label = { Text(stringResource(R.string.details_item_name)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.details_delete_item),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = item.qty.toString(),
                onValueChange = {
                    onChange(item.copy(qty = it.toIntOrNull() ?: 1))
                },
                label = { Text(stringResource(R.string.details_item_qty)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.7f),
            )
            OutlinedTextField(
                value = formatRub(item.unitPrice),
                onValueChange = { onChange(item.copy(unitPrice = parseRub(it))) },
                label = { Text(stringResource(R.string.details_item_price)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = formatRub(item.total),
                onValueChange = { onChange(item.copy(total = parseRub(it))) },
                label = { Text(stringResource(R.string.details_item_total)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ItemsList(items: List<ReceiptItemModel>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.details_items),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.details_no_items),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        item.unitPrice?.let { unitPrice ->
                            Text(
                                text = stringResource(
                                    R.string.details_qty_price,
                                    item.qty,
                                    stringResource(
                                        RD.string.receipt_amount_rub,
                                        formatMoney(unitPrice),
                                    ),
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            RD.string.receipt_amount_rub,
                            formatMoney(item.total ?: 0L),
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun detailsErrorText(error: ReceiptDetailsError): String = when (error) {
    ReceiptDetailsError.LOAD -> stringResource(R.string.details_error)
    ReceiptDetailsError.SAVE -> stringResource(R.string.details_save_error)
    ReceiptDetailsError.DELETE -> stringResource(R.string.details_delete_error)
    ReceiptDetailsError.NOT_FOUND -> stringResource(R.string.details_not_found)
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
        ?.multiply(BigDecimal(100))
        ?.toLong()
}
