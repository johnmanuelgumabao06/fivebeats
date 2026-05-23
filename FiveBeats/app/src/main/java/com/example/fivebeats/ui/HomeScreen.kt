package com.example.fivebeats.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fivebeats.ui.viewmodel.ProfileViewModel
import com.example.fivebeats.ui.viewmodel.ProjectsViewModel
import com.example.fivebeats.ui.viewmodel.ScheduleViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─── Home Screen ─────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    profileViewModel:  ProfileViewModel,
    projectsViewModel: ProjectsViewModel,
    scheduleViewModel: ScheduleViewModel
) {
    val profile     by profileViewModel.uiState.collectAsStateWithLifecycle()
    val projects    by projectsViewModel.projects.collectAsStateWithLifecycle()
    val selectedDay by scheduleViewModel.selectedDay.collectAsStateWithLifecycle()
    val tasksForDay by scheduleViewModel.eventsForSelectedDay.collectAsStateWithLifecycle()

    // Three days: yesterday, selected, tomorrow
    val threeDays = remember(selectedDay) {
        val days = mutableListOf<Triple<Int, Int, Int>>()
        val cal  = Calendar.getInstance().apply {
            set(selectedDay.year, selectedDay.month, selectedDay.day)
            add(Calendar.DAY_OF_MONTH, -1)
        }
        repeat(3) {
            days.add(Triple(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        days
    }

    val dayLabels  = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
                            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── Welcome Panel ────────────────────────────────────────────────────
        val greeting = profile.firstName.ifBlank { "there" }
        Surface(
            shape    = RoundedCornerShape(16.dp),
            color    = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text  = "Welcome back,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text       = greeting,
                        style      = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Person,
                        contentDescription = null,
                        tint               = Color.White,
                        modifier           = Modifier.size(28.dp)
                    )
                }
            }
        }

        // ── Row: Panel 1 (Projects) + Panel 2 (Date strip) ──────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Top
        ) {
            // Panel 1 — Total Projects
            Surface(
                shape    = RoundedCornerShape(16.dp),
                color    = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .weight(0.9f)
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    modifier            = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Work,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.secondary,
                        modifier           = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text       = "${projects.size}",
                        style      = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text  = "Projects",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }

            // Panel 2 — Three-day date strip
            Surface(
                shape    = RoundedCornerShape(16.dp),
                color    = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1.6f)
            ) {
                Row(
                    modifier              = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    threeDays.forEach { (y, m, d) ->
                        val isSelected = y == selectedDay.year &&
                                         m == selectedDay.month &&
                                         d == selectedDay.day
                        val dayCal    = Calendar.getInstance().apply { set(y, m, d) }
                        val dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun

                        Surface(
                            shape    = RoundedCornerShape(12.dp),
                            color    = if (isSelected) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { scheduleViewModel.selectDay(y, m, d) }
                        ) {
                            Column(
                                modifier            = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text       = dayLabels[dayOfWeek],
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color      = if (isSelected) Color.White.copy(alpha = 0.8f)
                                                 else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text       = "$d",
                                    style      = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = if (isSelected) Color.White
                                                 else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text  = monthNames[m],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.8f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Panel 3 — Tasks for selected date (max 3) ────────────────────────
        val selectedDateLabel = remember(selectedDay) {
            val cal = Calendar.getInstance().apply {
                set(selectedDay.year, selectedDay.month, selectedDay.day)
            }
            SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(cal.time)
        }

        Surface(
            shape          = RoundedCornerShape(16.dp),
            color          = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier       = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier              = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text       = "Schedule",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text  = selectedDateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (tasksForDay.isEmpty()) {
                    Text(
                        text     = "No events scheduled for this day.",
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    val displayTasks = tasksForDay.take(3)
                    displayTasks.forEachIndexed { index, event ->
                        val accentColor = runCatching {
                            Color(android.graphics.Color.parseColor(event.accentColorHex))
                        }.getOrElse { MaterialTheme.colorScheme.primary }

                        Row(
                            modifier              = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Accent bar
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(accentColor)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text       = event.title,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines   = 1,
                                    overflow   = TextOverflow.Ellipsis,
                                    color      = MaterialTheme.colorScheme.onSurface
                                )
                                if (event.startHour >= 0) {
                                    val startStr = "%02d:%02d".format(event.startHour, event.startMinute)
                                    val timeStr  = if (event.endHour >= 0)
                                        "$startStr – %02d:%02d".format(event.endHour, event.endMinute)
                                    else startStr
                                    Text(
                                        text  = timeStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (index < displayTasks.lastIndex) {
                            HorizontalDivider(
                                modifier  = Modifier.padding(start = 16.dp),
                                thickness = 0.5.dp,
                                color     = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }

                    if (tasksForDay.size > 3) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text     = "+${tasksForDay.size - 3} more events",
                            style    = MaterialTheme.typography.labelSmall,
                            color    = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }
    }
}
