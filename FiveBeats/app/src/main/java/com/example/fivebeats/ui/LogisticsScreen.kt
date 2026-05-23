package com.example.fivebeats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.data.local.entity.LogisticsItemEntity
import com.example.fivebeats.ui.viewmodel.LogisticsViewModel
import com.example.fivebeats.ui.viewmodel.originFromStrings
import com.example.fivebeats.ui.viewmodel.toSourceString
import com.example.fivebeats.ui.viewmodel.toTypeString
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce

// ─── Domain model ─────────────────────────────────────────────────────────────

internal val LOGISTICS_CATEGORIES = listOf("Technical", "Set Design", "Outfit", "Make-up")

internal sealed class ItemOrigin {
    object NotYetFound                          : ItemOrigin()
    data class BorrowedFrom(val source: String) : ItemOrigin()
    data class BroughtFrom(val source: String)  : ItemOrigin()
}

internal fun ItemOrigin.label(): String = when (this) {
    is ItemOrigin.NotYetFound  -> "Not yet found"
    is ItemOrigin.BorrowedFrom -> "Borrowed From: $source"
    is ItemOrigin.BroughtFrom  -> "Brought From: $source"
}

// ─── Entity ↔ UI helpers ──────────────────────────────────────────────────────

private fun LogisticsItemEntity.toOrigin(): ItemOrigin =
    originFromStrings(originType, originSource)

// ─── Column widths ────────────────────────────────────────────────────────────

private val COL_QTY      = 64.dp
private val COL_UNIT     = 72.dp
private val COL_NAME     = 180.dp
private val COL_CATEGORY = 140.dp
private val COL_ORIGIN   = 210.dp
private val COL_DELETE   = 44.dp

private val TABLE_WIDTH  = COL_QTY + COL_UNIT + COL_NAME + COL_CATEGORY + COL_ORIGIN + COL_DELETE

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogisticsScreen(viewModel: LogisticsViewModel) {
    val entities by viewModel.items.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Title bar ─────────────────────────────────────────────────────────
        Surface(
            modifier        = Modifier.fillMaxWidth(),
            color           = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text       = "Logistics",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledIconButton(
                    onClick = { viewModel.addItem() },
                    shape   = RoundedCornerShape(10.dp),
                    colors  = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add row", tint = Color.White)
                }
            }
        }

        // ── Table ─────────────────────────────────────────────────────────────
        val hScroll = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(hScroll)
        ) {
            // Header
            LogisticsHeaderRow()

            HorizontalDivider(
                modifier  = Modifier.width(TABLE_WIDTH),
                thickness = 1.dp,
                color     = MaterialTheme.colorScheme.outlineVariant
            )

            // Rows
            if (entities.isEmpty()) {
                Box(
                    modifier         = Modifier
                        .width(TABLE_WIDTH)
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text  = "No items yet. Tap + to add a row.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.width(TABLE_WIDTH)) {
                    itemsIndexed(entities, key = { _, it -> it.id }) { index, entity ->
                        LogisticsItemRow(
                            entity   = entity,
                            isEven   = index % 2 == 0,
                            onChange = { viewModel.updateItem(it) },
                            onDelete = { viewModel.deleteItem(entity) }
                        )
                        HorizontalDivider(
                            modifier  = Modifier.width(TABLE_WIDTH),
                            thickness = 0.5.dp,
                            color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

// ─── Header row ───────────────────────────────────────────────────────────────

@Composable
private fun LogisticsHeaderRow() {
    Row(
        modifier          = Modifier
            .width(TABLE_WIDTH)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell("Qty",          COL_QTY)
        HeaderCell("Unit",         COL_UNIT)
        HeaderCell("Name of Item", COL_NAME)
        HeaderCell("Category",     COL_CATEGORY)
        HeaderCell("Origin",       COL_ORIGIN)
        Spacer(modifier = Modifier.width(COL_DELETE))
    }
}

@Composable
private fun HeaderCell(text: String, width: Dp) {
    Text(
        text       = text,
        modifier   = Modifier
            .width(width)
            .padding(horizontal = 8.dp),
        style      = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color      = MaterialTheme.colorScheme.primary,
        maxLines   = 1,
        overflow   = TextOverflow.Ellipsis
    )
}

// ─── Data row ─────────────────────────────────────────────────────────────────

@OptIn(FlowPreview::class)
@Composable
private fun LogisticsItemRow(
    entity:   LogisticsItemEntity,
    isEven:   Boolean,
    onChange: (LogisticsItemEntity) -> Unit,
    onDelete: () -> Unit
) {
    // Local draft — UI updates instantly, DB write is debounced 300ms
    var draft by remember(entity.id) { mutableStateOf(entity) }

    val dbWriter = remember(entity.id) {
        MutableSharedFlow<LogisticsItemEntity>(extraBufferCapacity = 1)
    }

    LaunchedEffect(entity.id) {
        dbWriter.debounce(300).collect { onChange(it) }
    }

    // Sync external changes (e.g. dropdown selections that write directly)
    LaunchedEffect(entity) {
        if (entity != draft) draft = entity
    }

    fun push(updated: LogisticsItemEntity) {
        draft = updated
        dbWriter.tryEmit(updated)
    }

    val rowBg = if (isEven) Color.Transparent
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Row(
        modifier          = Modifier
            .width(TABLE_WIDTH)
            .background(rowBg)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InlineCell(
            width         = COL_QTY,
            value         = draft.quantity,
            placeholder   = "0",
            keyboardType  = KeyboardType.Number,
            onValueChange = { push(draft.copy(quantity = it)) }
        )
        InlineCell(
            width         = COL_UNIT,
            value         = draft.unit,
            placeholder   = "pcs",
            onValueChange = { push(draft.copy(unit = it)) }
        )
        InlineCell(
            width         = COL_NAME,
            value         = draft.name,
            placeholder   = "Item name",
            onValueChange = { push(draft.copy(name = it)) }
        )
        CategoryDropdown(
            width    = COL_CATEGORY,
            selected = draft.category,
            options  = LOGISTICS_CATEGORIES,
            onSelect = { onChange(draft.copy(category = it)) }
        )
        OriginDropdown(
            width    = COL_ORIGIN,
            origin   = draft.toOrigin(),
            onSelect = { newOrigin ->
                onChange(
                    draft.copy(
                        originType   = newOrigin.toTypeString(),
                        originSource = newOrigin.toSourceString()
                    )
                )
            }
        )
        IconButton(
            onClick  = onDelete,
            modifier = Modifier
                .width(COL_DELETE)
                .size(36.dp)
        ) {
            Icon(
                imageVector        = Icons.Filled.Delete,
                contentDescription = "Delete row",
                tint               = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                modifier           = Modifier.size(16.dp)
            )
        }
    }
}

// ─── Inline editable cell ─────────────────────────────────────────────────────

@Composable
private fun InlineCell(
    width: Dp,
    value: String,
    placeholder: String        = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    // No key on remember — recreating TextFieldValue on every recomposition resets
    // the cursor to 0, causing characters to appear in reverse order.
    var fieldValue by remember { mutableStateOf(TextFieldValue(value)) }

    // Sync only when the backing value changes externally (db round-trip, row switch, etc.)
    LaunchedEffect(value) {
        if (value != fieldValue.text) {
            fieldValue = TextFieldValue(value)
        }
    }

    BasicTextField(
        value           = fieldValue,
        onValueChange   = { new ->
            fieldValue = new
            onValueChange(new.text)
        },
        singleLine      = true,
        textStyle       = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        decorationBox   = { inner ->
            Box(
                modifier = Modifier
                    .width(width)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                if (fieldValue.text.isEmpty()) {
                    Text(
                        text  = placeholder,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    )
                }
                inner()
            }
        }
    )
}

// ─── Category dropdown ────────────────────────────────────────────────────────

@Composable
private fun CategoryDropdown(
    width: Dp,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.width(width)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text     = selected,
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector        = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                modifier           = Modifier.size(16.dp),
                tint               = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text    = { Text(opt, style = MaterialTheme.typography.bodySmall) },
                    onClick = { onSelect(opt); expanded = false }
                )
            }
        }
    }
}

// ─── Origin dropdown ──────────────────────────────────────────────────────────

private val ORIGIN_TYPES = listOf("Not yet found", "Borrowed From:", "Brought From:")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OriginDropdown(
    width: Dp,
    origin: ItemOrigin,
    onSelect: (ItemOrigin) -> Unit
) {
    var expanded     by remember { mutableStateOf(false) }
    var showSubInput by remember { mutableStateOf(false) }
    var pendingType  by remember { mutableStateOf("") }
    var sourceText   by remember { mutableStateOf("") }

    LaunchedEffect(origin) {
        sourceText = when (origin) {
            is ItemOrigin.BorrowedFrom -> origin.source
            is ItemOrigin.BroughtFrom  -> origin.source
            else                       -> ""
        }
    }

    Box(modifier = Modifier.width(width)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text     = origin.label(),
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector        = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                modifier           = Modifier.size(16.dp),
                tint               = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ORIGIN_TYPES.forEach { type ->
                DropdownMenuItem(
                    text    = { Text(type, style = MaterialTheme.typography.bodySmall) },
                    onClick = {
                        expanded = false
                        when (type) {
                            "Not yet found" -> onSelect(ItemOrigin.NotYetFound)
                            else -> {
                                pendingType  = type
                                sourceText   = when (origin) {
                                    is ItemOrigin.BorrowedFrom -> origin.source
                                    is ItemOrigin.BroughtFrom  -> origin.source
                                    else                       -> ""
                                }
                                showSubInput = true
                            }
                        }
                    }
                )
            }
        }
    }

    // Sub-dialog: enter source name for Borrowed/Brought
    if (showSubInput) {
        AlertDialog(
            onDismissRequest = { showSubInput = false },
            title = {
                Text(pendingType, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value         = sourceText,
                    onValueChange = { sourceText = it },
                    label         = { Text("Source") },
                    singleLine    = true,
                    shape         = RoundedCornerShape(10.dp),
                    modifier      = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val newOrigin = if (pendingType == "Borrowed From:")
                        ItemOrigin.BorrowedFrom(sourceText.trim())
                    else
                        ItemOrigin.BroughtFrom(sourceText.trim())
                    onSelect(newOrigin)
                    showSubInput = false
                }) { Text("OK") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showSubInput = false }) { Text("Cancel") }
            }
        )
    }
}