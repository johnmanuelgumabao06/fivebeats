package com.example.fivebeats.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.data.local.entity.ExpenseItemEntity
import com.example.fivebeats.data.local.entity.FundItemEntity
import com.example.fivebeats.ui.viewmodel.FinanceViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce

// ─── Table modes ──────────────────────────────────────────────────────────────

private enum class FinanceTable { FUNDS, EXPENSES }

// ─── Column widths — Funds ────────────────────────────────────────────────────

private val F_COL_FROM   = 160.dp
private val F_COL_AMOUNT = 120.dp
private val F_COL_DATE   = 140.dp
private val F_COL_DELETE = 44.dp
private val FUNDS_WIDTH  = F_COL_FROM + F_COL_AMOUNT + F_COL_DATE + F_COL_DELETE

// ─── Column widths — Expenses ─────────────────────────────────────────────────

private val E_COL_NAME   = 180.dp
private val E_COL_UNIT   = 80.dp
private val E_COL_CPU    = 110.dp
private val E_COL_QTY    = 80.dp
private val E_COL_BATCH  = 110.dp
private val E_COL_DATE   = 140.dp
private val E_COL_DELETE = 44.dp
private val EXPENSES_WIDTH =
    E_COL_NAME + E_COL_UNIT + E_COL_CPU + E_COL_QTY + E_COL_BATCH + E_COL_DATE + E_COL_DELETE

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun FinanceScreen(viewModel: FinanceViewModel) {
    val funds    by viewModel.funds.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()

    var activeTable by remember { mutableStateOf(FinanceTable.FUNDS) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Summary panels ────────────────────────────────────────────────────
        val totalFunds    = funds.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
        val totalExpenses = expenses.sumOf { it.batchCost.toDoubleOrNull() ?: 0.0 }
        val remaining     = totalFunds - totalExpenses

        Surface(
            modifier        = Modifier.fillMaxWidth(),
            color           = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top row: Funds + Expenses side by side
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FinSummaryPanel(
                        label    = "TOTAL FUNDS",
                        amount   = totalFunds,
                        color    = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    FinSummaryPanel(
                        label    = "TOTAL EXPENSES",
                        amount   = totalExpenses,
                        color    = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Bottom: Remaining funds full-width
                FinSummaryPanelLarge(
                    label    = "TOTAL REMAINING FUNDS",
                    amount   = remaining,
                    modifier = Modifier.fillMaxWidth()
                )

                // ── Dropdown switcher + Add button ────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box {
                        OutlinedButton(
                            onClick        = { dropdownExpanded = true },
                            shape          = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text       = if (activeTable == FinanceTable.FUNDS) "Funds" else "Expenses",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector        = Icons.Filled.ArrowDropDown,
                                contentDescription = "Switch table",
                                modifier           = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded         = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text    = { Text("Funds", style = MaterialTheme.typography.bodySmall) },
                                onClick = {
                                    activeTable      = FinanceTable.FUNDS
                                    dropdownExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text    = { Text("Expenses", style = MaterialTheme.typography.bodySmall) },
                                onClick = {
                                    activeTable      = FinanceTable.EXPENSES
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }

                    FilledIconButton(
                        onClick = {
                            if (activeTable == FinanceTable.FUNDS) viewModel.addFund()
                            else viewModel.addExpense()
                        },
                        shape  = RoundedCornerShape(10.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add row", tint = Color.White)
                    }
                }
            }
        }

        // ── Table area ────────────────────────────────────────────────────────
        val hScroll = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(hScroll)
        ) {
            if (activeTable == FinanceTable.FUNDS) {
                FundsTable(
                    funds    = funds,
                    onChange = { viewModel.updateFund(it) },
                    onDelete = { viewModel.deleteFund(it) }
                )
            } else {
                ExpensesTable(
                    expenses = expenses,
                    onChange = { viewModel.updateExpense(it) },
                    onDelete = { viewModel.deleteExpense(it) }
                )
            }
        }
    }
}

// ─── Funds table ──────────────────────────────────────────────────────────────

@Composable
private fun FundsTable(
    funds:    List<FundItemEntity>,
    onChange: (FundItemEntity) -> Unit,
    onDelete: (FundItemEntity) -> Unit
) {
    // Header
    Row(
        modifier          = Modifier
            .width(FUNDS_WIDTH)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FinHeaderCell("Amount From",   F_COL_FROM)
        FinHeaderCell("Amount",        F_COL_AMOUNT)
        FinHeaderCell("Date Received", F_COL_DATE)
        Spacer(modifier = Modifier.width(F_COL_DELETE))
    }

    HorizontalDivider(
        modifier  = Modifier.width(FUNDS_WIDTH),
        thickness = 1.dp,
        color     = MaterialTheme.colorScheme.outlineVariant
    )

    if (funds.isEmpty()) {
        FinEmptyHint(FUNDS_WIDTH)
    } else {
        LazyColumn(modifier = Modifier.width(FUNDS_WIDTH)) {
            itemsIndexed(funds, key = { _, it -> it.id }) { index, fund ->
                FundRow(
                    entity   = fund,
                    isEven   = index % 2 == 0,
                    onChange = onChange,
                    onDelete = { onDelete(fund) }
                )
                HorizontalDivider(
                    modifier  = Modifier.width(FUNDS_WIDTH),
                    thickness = 0.5.dp,
                    color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@OptIn(FlowPreview::class)
@Composable
private fun FundRow(
    entity:   FundItemEntity,
    isEven:   Boolean,
    onChange: (FundItemEntity) -> Unit,
    onDelete: () -> Unit
) {
    var draft by remember(entity.id) { mutableStateOf(entity) }
    val dbWriter = remember(entity.id) {
        MutableSharedFlow<FundItemEntity>(extraBufferCapacity = 1)
    }
    LaunchedEffect(entity.id) { dbWriter.debounce(300).collect { onChange(it) } }
    LaunchedEffect(entity)    { if (entity != draft) draft = entity }

    fun push(updated: FundItemEntity) {
        draft = updated
        dbWriter.tryEmit(updated)
    }

    val rowBg = if (isEven) Color.Transparent
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Row(
        modifier          = Modifier
            .width(FUNDS_WIDTH)
            .background(rowBg)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FinCell(
            width         = F_COL_FROM,
            value         = draft.amountFrom,
            placeholder   = "Source",
            onValueChange = { push(draft.copy(amountFrom = it)) }
        )
        FinCell(
            width         = F_COL_AMOUNT,
            value         = draft.amount,
            placeholder   = "0.00",
            keyboardType  = KeyboardType.Decimal,
            onValueChange = { push(draft.copy(amount = it)) }
        )
        FinCell(
            width         = F_COL_DATE,
            value         = draft.dateReceived,
            placeholder   = "MM/DD/YYYY",
            onValueChange = { push(draft.copy(dateReceived = it)) }
        )
        FinDeleteButton(onDelete)
    }
}

// ─── Expenses table ───────────────────────────────────────────────────────────

@Composable
private fun ExpensesTable(
    expenses: List<ExpenseItemEntity>,
    onChange: (ExpenseItemEntity) -> Unit,
    onDelete: (ExpenseItemEntity) -> Unit
) {
    // Header
    Row(
        modifier          = Modifier
            .width(EXPENSES_WIDTH)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FinHeaderCell("Name of Item",  E_COL_NAME)
        FinHeaderCell("Unit",          E_COL_UNIT)
        FinHeaderCell("Cost/Unit",     E_COL_CPU)
        FinHeaderCell("Qty",           E_COL_QTY)
        FinHeaderCell("Batch Cost",    E_COL_BATCH)
        FinHeaderCell("Date Bought",   E_COL_DATE)
        Spacer(modifier = Modifier.width(E_COL_DELETE))
    }

    HorizontalDivider(
        modifier  = Modifier.width(EXPENSES_WIDTH),
        thickness = 1.dp,
        color     = MaterialTheme.colorScheme.outlineVariant
    )

    if (expenses.isEmpty()) {
        FinEmptyHint(EXPENSES_WIDTH)
    } else {
        LazyColumn(modifier = Modifier.width(EXPENSES_WIDTH)) {
            itemsIndexed(expenses, key = { _, it -> it.id }) { index, expense ->
                ExpenseRow(
                    entity   = expense,
                    isEven   = index % 2 == 0,
                    onChange = onChange,
                    onDelete = { onDelete(expense) }
                )
                HorizontalDivider(
                    modifier  = Modifier.width(EXPENSES_WIDTH),
                    thickness = 0.5.dp,
                    color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@OptIn(FlowPreview::class)
@Composable
private fun ExpenseRow(
    entity:   ExpenseItemEntity,
    isEven:   Boolean,
    onChange: (ExpenseItemEntity) -> Unit,
    onDelete: () -> Unit
) {
    var draft by remember(entity.id) { mutableStateOf(entity) }
    val dbWriter = remember(entity.id) {
        MutableSharedFlow<ExpenseItemEntity>(extraBufferCapacity = 1)
    }
    LaunchedEffect(entity.id) { dbWriter.debounce(300).collect { onChange(it) } }
    LaunchedEffect(entity)    { if (entity != draft) draft = entity }

    fun push(updated: ExpenseItemEntity) {
        draft = updated
        dbWriter.tryEmit(updated)
    }

    // Auto-compute batch cost whenever cost/unit or qty changes
    fun pushAndCompute(updated: ExpenseItemEntity) {
        val cpu = updated.costPerUnit.toDoubleOrNull()
        val qty = updated.quantity.toDoubleOrNull()
        val computed = if (cpu != null && qty != null) {
            val result = cpu * qty
            // Format: drop unnecessary decimals
            if (result % 1.0 == 0.0) result.toLong().toString() else "%.2f".format(result)
        } else updated.batchCost
        push(updated.copy(batchCost = computed))
    }

    val rowBg = if (isEven) Color.Transparent
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Row(
        modifier          = Modifier
            .width(EXPENSES_WIDTH)
            .background(rowBg)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FinCell(
            width         = E_COL_NAME,
            value         = draft.name,
            placeholder   = "Item name",
            onValueChange = { push(draft.copy(name = it)) }
        )
        FinCell(
            width         = E_COL_UNIT,
            value         = draft.unit,
            placeholder   = "pcs",
            onValueChange = { push(draft.copy(unit = it)) }
        )
        FinCell(
            width         = E_COL_CPU,
            value         = draft.costPerUnit,
            placeholder   = "0.00",
            keyboardType  = KeyboardType.Decimal,
            onValueChange = { pushAndCompute(draft.copy(costPerUnit = it)) }
        )
        FinCell(
            width         = E_COL_QTY,
            value         = draft.quantity,
            placeholder   = "0",
            keyboardType  = KeyboardType.Decimal,
            onValueChange = { pushAndCompute(draft.copy(quantity = it)) }
        )
        // Batch cost — read-only, auto-computed
        FinCell(
            width         = E_COL_BATCH,
            value         = draft.batchCost,
            placeholder   = "0.00",
            readOnly      = true,
            onValueChange = {}
        )
        FinCell(
            width         = E_COL_DATE,
            value         = draft.dateBought,
            placeholder   = "MM/DD/YYYY",
            onValueChange = { push(draft.copy(dateBought = it)) }
        )
        FinDeleteButton(onDelete)
    }
}

// ─── Shared small composables ─────────────────────────────────────────────────

@Composable
private fun FinHeaderCell(text: String, width: Dp) {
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

@Composable
private fun FinEmptyHint(tableWidth: Dp) {
    Box(
        modifier         = Modifier
            .width(tableWidth)
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text  = "No entries yet. Tap + to add a row.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FinDeleteButton(onDelete: () -> Unit) {
    IconButton(
        onClick  = onDelete,
        modifier = Modifier
            .width(44.dp)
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

// ─── Summary panel composables ────────────────────────────────────────────────

private fun Double.toFinDisplay(): String =
    if (this % 1.0 == 0.0) "%,.0f".format(this) else "%,.2f".format(this)

@Composable
private fun FinSummaryPanel(
    label:    String,
    amount:   Double,
    color:    Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier      = modifier,
        shape         = RoundedCornerShape(12.dp),
        color         = color.copy(alpha = 0.08f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier              = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement   = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text      = label,
                style     = MaterialTheme.typography.labelSmall,
                color     = color,
                fontWeight = FontWeight.Bold,
                maxLines  = 1,
                overflow  = TextOverflow.Ellipsis
            )
            Text(
                text      = amount.toFinDisplay(),
                style     = MaterialTheme.typography.titleMedium,
                color     = color,
                fontWeight = FontWeight.ExtraBold,
                maxLines  = 1,
                overflow  = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FinSummaryPanelLarge(
    label:    String,
    amount:   Double,
    modifier: Modifier = Modifier
) {
    val isNegative  = amount < 0.0
    val bgColor     = when {
        isNegative -> MaterialTheme.colorScheme.error
        else       -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier      = modifier,
        shape         = RoundedCornerShape(12.dp),
        color         = bgColor,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text       = label,
                style      = MaterialTheme.typography.labelSmall,
                color      = Color.White.copy(alpha = 0.85f),
                fontWeight = FontWeight.Bold,
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis
            )
            Text(
                text       = amount.toFinDisplay(),
                fontSize   = 22.sp,
                color      = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FinCell(
    width: Dp,
    value: String,
    placeholder: String        = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean          = false,
    onValueChange: (String) -> Unit
) {
    // No key on remember — recreating TextFieldValue on every recomposition resets
    // the cursor to 0, causing characters to appear in reverse order.
    var fieldValue by remember { mutableStateOf(TextFieldValue(value)) }

    LaunchedEffect(value) {
        if (value != fieldValue.text) fieldValue = TextFieldValue(value)
    }

    BasicTextField(
        value           = fieldValue,
        onValueChange   = { new ->
            if (!readOnly) {
                fieldValue = new
                onValueChange(new.text)
            }
        },
        readOnly        = readOnly,
        singleLine      = true,
        textStyle       = MaterialTheme.typography.bodySmall.copy(
            color = if (readOnly)
                MaterialTheme.colorScheme.onSurfaceVariant
            else
                MaterialTheme.colorScheme.onSurface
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