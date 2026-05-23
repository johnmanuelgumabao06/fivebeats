package com.example.fivebeats.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.notifications.NotificationScheduler
import com.example.fivebeats.ui.viewmodel.EventReminderUiState
import com.example.fivebeats.ui.viewmodel.NotificationsViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─── Filter Options ───────────────────────────────────────────────────────────

enum class ReminderFilter(val label: String, val days: Int?) {
    ALL("All", null),
    TODAY("Today", 0),
    ONE_DAY("1 Day", 1),
    THREE_DAYS("3 Days", 3),
    ONE_WEEK("1 Week", 7),
    ONE_MONTH("1 Month", 30)
}

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onViewProject: (eventId: Long) -> Unit = {}
) {
    val events by viewModel.upcomingEvents.collectAsStateWithLifecycle()

    var searchQuery     by remember { mutableStateOf("") }
    var selectedFilter  by remember { mutableStateOf(ReminderFilter.ALL) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // ── Filter logic ──────────────────────────────────────────────────────────
    val today = remember { Calendar.getInstance() }

    val filteredEvents = remember(events, searchQuery, selectedFilter) {
        events.filter { item ->
            // Search match
            val matchesSearch = searchQuery.isBlank() ||
                    item.event.title.contains(searchQuery, ignoreCase = true)

            // Reminder-window match
            val matchesFilter = when (selectedFilter) {
                ReminderFilter.ALL -> true
                else -> {
                    val eventCal = Calendar.getInstance().apply {
                        set(item.event.year, item.event.month, item.event.dayOfMonth)
                    }
                    val diffMs   = eventCal.timeInMillis - today.timeInMillis
                    val diffDays = (diffMs / (1000 * 60 * 60 * 24)).toInt()
                    diffDays in 0..(selectedFilter.days ?: 0)
                }
            }

            matchesSearch && matchesFilter
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Search + Filter bar ───────────────────────────────────────────────
        Surface(
            color    = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {

                // Search field row
                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value         = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier      = Modifier.weight(1f),
                        placeholder   = { Text("Search reminders…", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon   = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon  = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        } else null,
                        singleLine    = true,
                        shape         = RoundedCornerShape(12.dp)
                    )

                    // Filter icon button
                    val filterActive = selectedFilter != ReminderFilter.ALL
                    FilledIconButton(
                        onClick  = { showFilterSheet = !showFilterSheet },
                        colors   = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (filterActive)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor   = if (filterActive)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                }

                // Filter chips (animated) — row 1: All / Today / 1 Day / 3 Days
                //                          row 2: 1 Week / 1 Month
                AnimatedVisibility(
                    visible = showFilterSheet,
                    enter   = expandVertically(),
                    exit    = shrinkVertically()
                ) {
                    val row1 = listOf(ReminderFilter.ALL, ReminderFilter.TODAY, ReminderFilter.ONE_DAY, ReminderFilter.THREE_DAYS)
                    val row2 = listOf(ReminderFilter.ONE_WEEK, ReminderFilter.ONE_MONTH)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(row1, row2).forEach { row ->
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { filter ->
                                    val selected = filter == selectedFilter
                                    FilterChip(
                                        selected = selected,
                                        onClick  = {
                                            selectedFilter  = filter
                                            showFilterSheet = false
                                        },
                                        label    = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                                        leadingIcon = if (selected) {
                                            {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null
                                    )
                                }
                            }
                        }
                    }
                }            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // ── List ──────────────────────────────────────────────────────────────
        if (filteredEvents.isEmpty()) {
            Box(
                modifier         = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.outlineVariant,
                        modifier           = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text  = if (searchQuery.isNotBlank() || selectedFilter != ReminderFilter.ALL)
                            "No reminders match your search or filter."
                        else
                            "No upcoming events in the next 30 days.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredEvents, key = { it.event.id }) { item ->
                    EventReminderCard(
                        item           = item,
                        onSchedule     = { viewModel.scheduleReminders(item.event) },
                        onCancel       = { viewModel.cancelReminders(item.event) },
                        onViewProject  = { onViewProject(item.event.id) }
                    )
                }
            }
        }
    }
}

// ─── Event Card ───────────────────────────────────────────────────────────────

@Composable
private fun EventReminderCard(
    item:          EventReminderUiState,
    onSchedule:    () -> Unit,
    onCancel:      () -> Unit,
    onViewProject: () -> Unit = {}
) {
    val event             = item.event
    val hasPending        = item.pendingReminders.isNotEmpty()
    var expanded          by remember { mutableStateOf(false) }
    var showConfirmCancel by remember { mutableStateOf(false) }

    val accentColor = remember(event.accentColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(event.accentColorHex)) }
            .getOrElse { Color(0xFF6200EE) }
    }

    // ── Cancel confirm dialog ─────────────────────────────────────────────────
    if (showConfirmCancel) {
        AlertDialog(
            onDismissRequest = { showConfirmCancel = false },
            title  = { Text("Cancel reminders?", fontWeight = FontWeight.Bold) },
            text   = { Text("All pending reminders for \"${event.title}\" will be removed.") },
            confirmButton = {
                Button(onClick = { onCancel(); showConfirmCancel = false }) {
                    Text("Remove")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmCancel = false }) { Text("Keep") }
            }
        )
    }

    Surface(
        shape          = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        modifier       = Modifier.fillMaxWidth()
    ) {
        Column {
            // ── Card header row ───────────────────────────────────────────────
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Accent dot
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )

                // Title + date
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = event.title,
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines   = 1,
                        overflow   = TextOverflow.Ellipsis,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text  = formatEventDate(event),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Active/inactive badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (hasPending)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (hasPending) Icons.Default.NotificationsActive
                            else Icons.Default.NotificationsOff,
                            contentDescription = null,
                            tint     = if (hasPending) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text  = if (hasPending) "Active" else "Off",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasPending) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // View icon — navigates to project details
                IconButton(
                    onClick  = onViewProject,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Visibility,
                        contentDescription = "View project",
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(20.dp)
                    )
                }

                // Expand / collapse chevron
                Icon(
                    imageVector        = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier           = Modifier.size(20.dp)
                )
            }

            // ── Expandable reminder details ───────────────────────────────────
            AnimatedVisibility(
                visible = expanded,
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(2.dp))

                    // Reminder pills
                    Text(
                        text  = "Scheduled reminders",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    NotificationScheduler.REMINDER_OFFSETS_DAYS.forEach { offsetDays ->
                        val label       = NotificationScheduler.REMINDER_LABELS[offsetDays] ?: ""
                        val pendingPair = item.pendingReminders.find { it.first == offsetDays }
                        val isPending   = pendingPair != null
                        val fireTimeStr = pendingPair?.let { formatEpoch(it.second) } ?: "Past / not set"

                        ReminderRow(
                            label       = label,
                            fireTime    = fireTimeStr,
                            isActive    = isPending,
                            accentColor = accentColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Action buttons
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick  = { showConfirmCancel = true },
                            modifier = Modifier.weight(1f),
                            enabled  = hasPending
                        ) {
                            Icon(
                                Icons.Default.NotificationsOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel all", fontSize = 12.sp)
                        }
                        Button(
                            onClick  = onSchedule,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (hasPending) "Re-schedule" else "Schedule",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Reminder Row ─────────────────────────────────────────────────────────────

@Composable
private fun ReminderRow(
    label:       String,
    fireTime:    String,
    isActive:    Boolean,
    accentColor: Color
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                color = if (isActive) accentColor.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Check / dot indicator
        Box(
            modifier         = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) accentColor.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isActive) {
                Icon(
                    imageVector        = Icons.Default.Check,
                    contentDescription = null,
                    tint               = accentColor,
                    modifier           = Modifier.size(12.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = label,
                style      = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color      = if (isActive) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = fireTime,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isActive) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = accentColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text     = "Pending",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = accentColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

private fun formatEventDate(event: com.example.fivebeats.data.local.entity.ScheduleEventEntity): String {
    val cal = Calendar.getInstance()
    cal.set(event.year, event.month, event.dayOfMonth)
    val sdf = SimpleDateFormat("EEE, MMM d yyyy", Locale.getDefault())
    val datePart = sdf.format(cal.time)
    return if (event.startHour >= 0) {
        val time = "%02d:%02d".format(event.startHour, event.startMinute)
        "$datePart · $time"
    } else datePart
}

private fun formatEpoch(epochMs: Long): String {
    val sdf = SimpleDateFormat("EEE, MMM d · hh:mm a", Locale.getDefault())
    return sdf.format(Date(epochMs))
}