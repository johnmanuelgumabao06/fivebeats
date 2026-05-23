package com.example.fivebeats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import com.example.fivebeats.ui.viewmodel.ScheduleViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─── Constants ────────────────────────────────────────────────────────────────

private val HOUR_HEIGHT: Dp = 80.dp
private val TIME_LABEL_WIDTH: Dp = 52.dp

// Minimum column width when events overlap side-by-side
private val EVENT_COLUMN_MIN_WIDTH: Dp = 160.dp

/**
 * Assigns each event a (columnIndex, totalColumns) so overlapping events
 * are placed side-by-side. Two events overlap when their time intervals
 * intersect (exclusive of touching endpoints).
 */
private data class EventLayout(
    val entity: ScheduleEventEntity,
    val columnIndex: Int,
    val totalColumns: Int
)

private fun layoutEvents(events: List<ScheduleEventEntity>): List<EventLayout> {
    if (events.isEmpty()) return emptyList()

    fun startMin(e: ScheduleEventEntity) = e.startHour * 60 + e.startMinute
    fun endMin(e: ScheduleEventEntity): Int {
        val hasEnd = e.endHour >= 0
        return if (hasEnd) e.endHour * 60 + e.endMinute
        else startMin(e) + 60  // no end → 1 hour slot
    }

    // Sort by start time
    val sorted = events.sortedWith(compareBy({ startMin(it) }, { it.id }))

    // Group events into overlap clusters
    val clusters = mutableListOf<MutableList<ScheduleEventEntity>>()
    for (event in sorted) {
        val placed = clusters.any { cluster ->
            cluster.any { other ->
                startMin(event) < endMin(other) && endMin(event) > startMin(other)
            }
        }
        if (placed) {
            val target = clusters.first { cluster ->
                cluster.any { other ->
                    startMin(event) < endMin(other) && endMin(event) > startMin(other)
                }
            }
            target.add(event)
        } else {
            clusters.add(mutableListOf(event))
        }
    }

    val result = mutableListOf<EventLayout>()
    for (cluster in clusters) {
        val cols = cluster.size
        cluster.forEachIndexed { idx, event ->
            result.add(EventLayout(event, idx, cols))
        }
    }
    return result
}

// Rainbow palette for the accent colour picker
private val RainbowColors = listOf(
    Color(0xFFE53935), // Red
    Color(0xFFFF7043), // Deep Orange
    Color(0xFFFFA726), // Orange
    Color(0xFFFFD600), // Yellow
    Color(0xFF66BB6A), // Green
    Color(0xFF26C6DA), // Cyan
    Color(0xFF42A5F5), // Blue
    Color(0xFF5C6BC0), // Indigo
    Color(0xFFAB47BC), // Purple
    Color(0xFFEC407A), // Pink
)

private fun Color.toHex(): String =
    "#%06X".format(0xFFFFFF and this.toArgb())

private fun String.toComposeColor(): Color = try {
    Color(android.graphics.Color.parseColor(this))
} catch (e: Exception) {
    Color(0xFFFF5722)
}

// ─── Schedule Screen ──────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel) {

    val today = remember { Calendar.getInstance() }

    // ── Selected month / year / day ───────────────────────────────────────────
    var selectedYear  by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }

    val daysInMonth by remember(selectedYear, selectedMonth) {
        derivedStateOf {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR,         selectedYear)
                set(Calendar.MONTH,        selectedMonth)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val count = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            (1..count).map { day ->
                Calendar.getInstance().apply {
                    set(Calendar.YEAR,         selectedYear)
                    set(Calendar.MONTH,        selectedMonth)
                    set(Calendar.DAY_OF_MONTH, day)
                }
            }
        }
    }

    var selectedDayIndex by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH) - 1) }

    LaunchedEffect(selectedYear, selectedMonth) {
        val isCurrentMonth = selectedYear == today.get(Calendar.YEAR) &&
                selectedMonth == today.get(Calendar.MONTH)
        selectedDayIndex = if (isCurrentMonth) today.get(Calendar.DAY_OF_MONTH) - 1 else 0
    }

    // Sync ViewModel when selection changes
    LaunchedEffect(selectedYear, selectedMonth, selectedDayIndex) {
        viewModel.selectDay(selectedYear, selectedMonth, selectedDayIndex + 1)
    }

    val selectedCal = daysInMonth.getOrNull(selectedDayIndex) ?: today

    val headerMonthYear = remember(selectedYear, selectedMonth) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(
            Calendar.getInstance().apply {
                set(Calendar.YEAR,  selectedYear)
                set(Calendar.MONTH, selectedMonth)
            }.time
        )
    }
    val headerDayLine = remember(selectedCal.time) {
        val day = selectedCal.get(Calendar.DAY_OF_MONTH)
        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else           -> "th"
        }
        SimpleDateFormat("EEEE", Locale.getDefault()).format(selectedCal.time) +
                ", $day$suffix $headerMonthYear"
    }

    // ── Events from DB ────────────────────────────────────────────────────────
    val events by viewModel.eventsForSelectedDay.collectAsStateWithLifecycle()

    // ── UI state ──────────────────────────────────────────────────────────────
    var showMonthYearPicker by remember { mutableStateOf(false) }
    var showAddEventSheet   by remember { mutableStateOf(false) }
    var eventToDelete       by remember { mutableStateOf<ScheduleEventEntity?>(null) }

    val nowHour   = remember { today.get(Calendar.HOUR_OF_DAY) }
    val nowMinute = remember { today.get(Calendar.MINUTE) }
    val isToday = remember(selectedYear, selectedMonth, selectedDayIndex) {
        selectedYear  == today.get(Calendar.YEAR)  &&
                selectedMonth == today.get(Calendar.MONTH) &&
                selectedDayIndex == today.get(Calendar.DAY_OF_MONTH) - 1
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) { scrollState.scrollTo((6 * HOUR_HEIGHT.value).toInt()) }

    // ── Dialogs ───────────────────────────────────────────────────────────────
    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialYear  = selectedYear,
            initialMonth = selectedMonth,
            onDismiss    = { showMonthYearPicker = false },
            onConfirm    = { year, month ->
                selectedYear  = year
                selectedMonth = month
                showMonthYearPicker = false
            }
        )
    }

    eventToDelete?.let { entity ->
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            icon = {
                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
            },
            title = {
                Text("Delete Event?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("\"${entity.title}\" will be permanently removed.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteEvent(entity); eventToDelete = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { eventToDelete = null }) { Text("Cancel") }
            }
        )
    }

    // ── Add Event Bottom Sheet ────────────────────────────────────────────────
    if (showAddEventSheet) {
        AddEventSheet(
            year       = selectedYear,
            month      = selectedMonth,
            day        = selectedDayIndex + 1,
            onDismiss  = { showAddEventSheet = false },
            onSave     = { entity ->
                viewModel.addEvent(entity)
                showAddEventSheet = false
            }
        )
    }

    // ── Main layout ───────────────────────────────────────────────────────────
    Column(modifier = Modifier.fillMaxSize()) {

        // Header
        Surface(
            modifier      = Modifier.fillMaxWidth(),
            color         = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {

                Row(
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp, bottom = 12.dp)
                        .clickable { showMonthYearPicker = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text       = headerDayLine,
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector     = Icons.Filled.ArrowDropDown,
                        contentDescription = "Pick month/year",
                        tint            = MaterialTheme.colorScheme.primary,
                        modifier        = Modifier.size(22.dp)
                    )
                }

                val rowState = rememberLazyListState(
                    initialFirstVisibleItemIndex = maxOf(0, selectedDayIndex - 2)
                )
                LaunchedEffect(selectedDayIndex) {
                    rowState.animateScrollToItem(maxOf(0, selectedDayIndex - 2))
                }

                LazyRow(
                    state              = rowState,
                    contentPadding     = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(daysInMonth) { index, cal ->
                        val isSelected = index == selectedDayIndex
                        val dayName = SimpleDateFormat("EEE", Locale.getDefault())
                            .format(cal.time).uppercase()
                        val dayNum  = cal.get(Calendar.DAY_OF_MONTH)
                        DayChip(
                            dayName    = dayName,
                            dayNumber  = dayNum,
                            isSelected = isSelected,
                            onClick    = { selectedDayIndex = index }
                        )
                    }
                }
            }
        }

        // Timeline
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            val eventLayouts = remember(events) { layoutEvents(events) }
            // Determine how many columns are needed at most for horizontal scroll width
            val maxCols = remember(eventLayouts) {
                eventLayouts.maxOfOrNull { it.totalColumns } ?: 1
            }
            // Width of the event area (right of the time label)
            // Each column gets at least EVENT_COLUMN_MIN_WIDTH; we use BoxWithConstraints below
            val hScrollState = rememberScrollState()

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val availableWidth = maxWidth - TIME_LABEL_WIDTH
                    // If overlapping events need more space than available, enable h-scroll
                    val eventAreaWidth = (EVENT_COLUMN_MIN_WIDTH * maxCols)
                        .coerceAtLeast(availableWidth)
                    val totalWidth = TIME_LABEL_WIDTH + eventAreaWidth

                    Box(
                        modifier = Modifier
                            .width(totalWidth)
                            .height(HOUR_HEIGHT * 24)
                            .horizontalScroll(hScrollState)
                    ) {
                        // Hour grid — always full width
                        Column(modifier = Modifier.width(totalWidth)) {
                            repeat(24) { hour ->
                                HourRow(hour = hour, totalWidth = totalWidth)
                            }
                        }

                        // Events placed side-by-side within their column slice
                        eventLayouts.forEach { layout ->
                            EventCard(
                                entity      = layout.entity,
                                columnIndex = layout.columnIndex,
                                totalColumns = layout.totalColumns,
                                eventAreaWidth = eventAreaWidth,
                                onDelete    = { eventToDelete = layout.entity }
                            )
                        }

                        if (isToday) NowIndicator(
                            hour       = nowHour,
                            minute     = nowMinute,
                            totalWidth = totalWidth
                        )
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
            }

            FloatingActionButton(
                onClick         = { showAddEventSheet = true },
                modifier        = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp),
                containerColor  = MaterialTheme.colorScheme.primary,
                contentColor    = Color.White,
                shape           = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add event")
            }
        }
    }
}

// ─── Add Event Bottom Sheet ───────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEventSheet(
    year: Int,
    month: Int,
    day: Int,
    onDismiss: () -> Unit,
    onSave: (ScheduleEventEntity) -> Unit
) {
    var title        by remember { mutableStateOf("") }
    var description  by remember { mutableStateOf("") }
    var startHour    by remember { mutableIntStateOf(9) }
    var startMinute  by remember { mutableIntStateOf(0) }
    var endHour      by remember { mutableStateOf<Int?>(null) }   // null = not set
    var endMinute    by remember { mutableStateOf<Int?>(null) }
    var accentColor  by remember { mutableStateOf(RainbowColors[0]) }

    var titleError   by remember { mutableStateOf(false) }

    // Time picker dialog state
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker   by remember { mutableStateOf(false) }

    if (showStartTimePicker) {
        TimePickerDialog(
            initialHour   = startHour,
            initialMinute = startMinute,
            onDismiss     = { showStartTimePicker = false },
            onConfirm     = { h, m -> startHour = h; startMinute = m; showStartTimePicker = false }
        )
    }
    if (showEndTimePicker) {
        TimePickerDialog(
            initialHour   = endHour ?: (startHour + 1).coerceAtMost(23),
            initialMinute = endMinute ?: 0,
            onDismiss     = { showEndTimePicker = false },
            onConfirm     = { h, m -> endHour = h; endMinute = m; showEndTimePicker = false }
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "New Event",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // ── Task Name (required) ──────────────────────────────────────────
            OutlinedTextField(
                value         = title,
                onValueChange = { title = it; titleError = false },
                label         = { Text("Task Name *") },
                isError       = titleError,
                supportingText = if (titleError) ({ Text("Task name is required") }) else null,
                modifier      = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                singleLine    = true,
                shape         = RoundedCornerShape(12.dp)
            )

            // ── Description (optional) ────────────────────────────────────────
            OutlinedTextField(
                value         = description,
                onValueChange = { description = it },
                label         = { Text("Description (optional)") },
                modifier      = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                maxLines      = 4,
                shape         = RoundedCornerShape(12.dp)
            )

            // ── Time: Start (required) ────────────────────────────────────────
            Text(
                "Time",
                style      = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Start chip
                TimeChip(
                    label    = "Start *",
                    hour     = startHour,
                    minute   = startMinute,
                    hasValue = true,
                    modifier = Modifier.weight(1f),
                    onClick  = { showStartTimePicker = true }
                )

                Text("→", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                // End chip (optional)
                TimeChip(
                    label    = "End (opt.)",
                    hour     = endHour ?: 0,
                    minute   = endMinute ?: 0,
                    hasValue = endHour != null,
                    modifier = Modifier.weight(1f),
                    onClick  = { showEndTimePicker = true }
                )

                // Clear end time
                if (endHour != null) {
                    TextButton(onClick = { endHour = null; endMinute = null }) {
                        Text("Clear", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // ── Accent colour ─────────────────────────────────────────────────
            Text(
                "Highlight Color",
                style      = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                RainbowColors.forEach { color ->
                    val isSelected = color == accentColor
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 36.dp else 30.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable { accentColor = color },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            // Contrasting checkmark
                            val luminance = ColorUtils.calculateLuminance(color.toArgb())
                            Icon(
                                imageVector        = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint               = if (luminance > 0.5) Color.Black else Color.White,
                                modifier           = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Save button ───────────────────────────────────────────────────
            Button(
                onClick = {
                    if (title.isBlank()) { titleError = true; return@Button }
                    onSave(
                        ScheduleEventEntity(
                            title          = title.trim(),
                            description    = description.trim(),
                            year           = year,
                            month          = month,
                            dayOfMonth     = day,
                            startHour      = startHour,
                            startMinute    = startMinute,
                            endHour        = endHour ?: -1,
                            endMinute      = endMinute ?: -1,
                            accentColorHex = accentColor.toHex()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape    = MaterialTheme.shapes.medium
            ) {
                Text("Save Event", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── Time chip (tappable field showing h:mm AM/PM) ────────────────────────────

@Composable
private fun TimeChip(
    label: String,
    hour: Int,
    minute: Int,
    hasValue: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val timeText = if (hasValue) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    } else "—"

    OutlinedCard(
        modifier = modifier.clickable(onClick = onClick),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier              = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement   = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                timeText,
                style      = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color      = if (hasValue)
                    MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─── Time picker dialog ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour   = initialHour,
        initialMinute = initialMinute,
        is24Hour      = false
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape          = RoundedCornerShape(16.dp),
            color          = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier              = Modifier.padding(24.dp),
                verticalArrangement   = Arrangement.spacedBy(20.dp),
                horizontalAlignment   = Alignment.CenterHorizontally
            ) {
                Text(
                    "Select Time",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.align(Alignment.Start)
                )
                TimePicker(state = state)
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onConfirm(state.hour, state.minute) }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

// ─── Month / Year picker dialog ───────────────────────────────────────────────

@Composable
private fun MonthYearPickerDialog(
    initialYear: Int,
    initialMonth: Int,
    onDismiss: () -> Unit,
    onConfirm: (year: Int, month: Int) -> Unit
) {
    val months = remember {
        (0..11).map { m ->
            Calendar.getInstance().apply { set(Calendar.MONTH, m) }
                .let { SimpleDateFormat("MMMM", Locale.getDefault()).format(it.time) }
        }
    }
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = remember { (currentYear - 5..currentYear + 5).toList() }

    var pickedMonth by remember { mutableIntStateOf(initialMonth) }
    var pickedYear  by remember { mutableIntStateOf(initialYear) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape          = RoundedCornerShape(16.dp),
            color          = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier       = Modifier.fillMaxWidth().wrapContentHeight()
        ) {
            Column(
                modifier            = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Select Month & Year",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Month", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    state    = rememberLazyListState(maxOf(0, pickedMonth - 2))
                ) {
                    itemsIndexed(months) { index, name ->
                        val sel = index == pickedMonth
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { pickedMonth = index },
                            color    = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else Color.Transparent,
                            shape    = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text       = name,
                                modifier   = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color      = if (sel) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Text("Year", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    state    = rememberLazyListState(maxOf(0, years.indexOf(pickedYear) - 1))
                ) {
                    itemsIndexed(years) { _, year ->
                        val sel = year == pickedYear
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { pickedYear = year },
                            color    = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else Color.Transparent,
                            shape    = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text       = year.toString(),
                                modifier   = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color      = if (sel) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onConfirm(pickedYear, pickedMonth) }) { Text("Apply") }
                }
            }
        }
    }
}

// ─── Day chip ─────────────────────────────────────────────────────────────────

@Composable
private fun DayChip(
    dayName: String,
    dayNumber: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor   = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape    = RoundedCornerShape(16.dp),
        color    = bgColor
    ) {
        Column(
            modifier              = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment   = Alignment.CenterHorizontally,
            verticalArrangement   = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text        = dayName,
                fontSize    = 11.sp,
                fontWeight  = FontWeight.SemiBold,
                color       = textColor.copy(alpha = if (isSelected) 1f else 0.6f),
                letterSpacing = 0.8.sp
            )
            Box(modifier = Modifier.width(20.dp).height(1.dp)
                .background(textColor.copy(alpha = 0.3f)))
            Text(
                text       = dayNumber.toString(),
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold,
                color      = textColor
            )
        }
    }
}

// ─── Hour row ─────────────────────────────────────────────────────────────────

@Composable
private fun HourRow(hour: Int, totalWidth: Dp = Dp.Unspecified) {
    val label = when {
        hour == 0  -> "12 AM"
        hour < 12  -> "$hour AM"
        hour == 12 -> "12 PM"
        else       -> "${hour - 12} PM"
    }
    Row(
        modifier          = Modifier
            .then(if (totalWidth != Dp.Unspecified) Modifier.width(totalWidth) else Modifier.fillMaxWidth())
            .height(HOUR_HEIGHT),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text     = label,
            style    = MaterialTheme.typography.labelSmall,
            color    = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.width(TIME_LABEL_WIDTH).padding(top = 4.dp, start = 8.dp)
        )
        HorizontalDivider(
            modifier  = Modifier.weight(1f).padding(top = 10.dp, end = 8.dp),
            color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            thickness = 0.8.dp
        )
    }
}

// ─── Event card ───────────────────────────────────────────────────────────────

@Composable
private fun BoxScope.EventCard(
    entity: ScheduleEventEntity,
    columnIndex: Int,
    totalColumns: Int,
    eventAreaWidth: Dp,
    onDelete: () -> Unit
) {
    val accentColor = remember(entity.accentColorHex) { entity.accentColorHex.toComposeColor() }

    val startMinutesTotal = entity.startHour * 60 + entity.startMinute
    val topOffsetDp       = HOUR_HEIGHT * (startMinutesTotal / 60f)

    val hasEnd            = entity.endHour >= 0
    val endMinutesTotal   = if (hasEnd) entity.endHour * 60 + entity.endMinute
    else startMinutesTotal + 60   // no end → exactly 1 hour block
    val durationMin       = (endMinutesTotal - startMinutesTotal).coerceAtLeast(if (hasEnd) 30 else 60)
    val heightDp          = HOUR_HEIGHT * (durationMin / 60f)

    // Column position within the event area
    val colWidth   = eventAreaWidth / totalColumns
    val startX     = TIME_LABEL_WIDTH + colWidth * columnIndex

    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val startCal   = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, entity.startHour)
        set(Calendar.MINUTE, entity.startMinute)
    }
    val timeRange  = if (hasEnd) {
        val endCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, entity.endHour)
            set(Calendar.MINUTE, entity.endMinute)
        }
        "${timeFormat.format(startCal.time)} – ${timeFormat.format(endCal.time)}"
    } else timeFormat.format(startCal.time)

    Card(
        modifier = Modifier
            .padding(start = 2.dp, end = 2.dp)
            .offset(x = startX, y = topOffsetDp)
            .width(colWidth - 4.dp)
            .heightIn(min = heightDp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Coloured accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        accentColor,
                        RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                    )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text       = entity.title,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines   = 2,
                    overflow   = TextOverflow.Ellipsis
                )
                Text(
                    text  = timeRange,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entity.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text     = entity.description,
                            style    = MaterialTheme.typography.labelSmall,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            // Delete icon
            IconButton(
                onClick  = onDelete,
                modifier = Modifier.padding(top = 4.dp, end = 4.dp).size(32.dp)
            ) {
                Icon(
                    imageVector        = Icons.Filled.Delete,
                    contentDescription = "Delete event",
                    tint               = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                    modifier           = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─── Now indicator ────────────────────────────────────────────────────────────

@Composable
private fun BoxScope.NowIndicator(hour: Int, minute: Int, totalWidth: Dp = Dp.Unspecified) {
    val totalMinutes = hour * 60 + minute
    val topOffsetDp  = HOUR_HEIGHT * (totalMinutes / 60f)

    Row(
        modifier          = Modifier
            .then(if (totalWidth != Dp.Unspecified) Modifier.width(totalWidth) else Modifier.fillMaxWidth())
            .offset(y = topOffsetDp - 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape    = RoundedCornerShape(12.dp),
            color    = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Text(
                text       = "%02d:%02d".format(hour, minute),
                style      = MaterialTheme.typography.labelSmall,
                color      = Color.White,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        HorizontalDivider(
            modifier  = Modifier.weight(1f).padding(end = 8.dp),
            color     = MaterialTheme.colorScheme.primary,
            thickness = 1.5.dp
        )
    }
}