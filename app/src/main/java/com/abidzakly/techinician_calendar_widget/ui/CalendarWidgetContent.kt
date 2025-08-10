package com.abidzakly.techinician_calendar_widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.abidzakly.techinician_calendar_widget.models.Task
import com.abidzakly.techinician_calendar_widget.models.TaskType
import com.abidzakly.techinician_calendar_widget.models.getTasksForDate
import com.abidzakly.techinician_calendar_widget.models.getTasksForMonth
import com.abidzakly.techinician_calendar_widget.models.isSameDay
import com.abidzakly.techinician_calendar_widget.models.openFlutterApp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarWidgetContent() {
    val context = LocalContext.current
    val currentDate = remember { Calendar.getInstance() }
    val today = remember { Calendar.getInstance() }

    // Get tasks for current month (you'll need to implement data fetching)
    val tasks = remember { getTasksForMonth(currentDate) }

    GlanceTheme {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .padding(8.dp)
        ) {
            // Header with month/year
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        .format(currentDate.time),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(Color(0xFF0D0000))
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Weekday headers
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = ColorProvider(Color(0xFF6E6666))
                            )
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            // Calendar grid
            CalendarGrid(
                currentDate = currentDate,
                today = today,
                tasks = tasks,
                onDateClick = { date ->
                    openFlutterApp(context, date)
                }
            )
        }
    }
}

@Composable
fun CalendarGrid(
    currentDate: Calendar,
    today: Calendar,
    tasks: List<Task>,
    onDateClick: (Calendar) -> Unit
) {
    val startOfMonth = Calendar.getInstance().apply {
        time = currentDate.time
        set(Calendar.DAY_OF_MONTH, 1)
    }

    val firstDayOfWeek = (startOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Adjust for Monday start
    val daysInMonth = currentDate.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Create weeks
    val weeks = mutableListOf<List<Calendar?>>()
    var currentWeek = mutableListOf<Calendar?>()

    // Add empty cells for days before month starts
    repeat(firstDayOfWeek) {
        currentWeek.add(null)
    }

    // Add all days of the month
    for (day in 1..daysInMonth) {
        if (currentWeek.size == 7) {
            weeks.add(currentWeek.toList())
            currentWeek.clear()
        }

        val dayCalendar = Calendar.getInstance().apply {
            time = currentDate.time
            set(Calendar.DAY_OF_MONTH, day)
        }
        currentWeek.add(dayCalendar)
    }

    // Fill remaining cells
    while (currentWeek.size < 7) {
        currentWeek.add(null)
    }
    weeks.add(currentWeek.toList())

    Column {
        weeks.take(6).forEach { week -> // Limit to 6 weeks max for widget space
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                week.forEach { date ->
                    CalendarDay(
                        date = date,
                        isToday = date?.isSameDay(today) == true,
                        tasks = if (date != null) getTasksForDate(tasks, date) else emptyList(),
                        onClick = { date?.let { onDateClick(it) } }
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarDay(
    date: Calendar?,
    isToday: Boolean,
    tasks: List<Task>,
    onClick: Action,
) {
    val hasMaintenanceTask = tasks.any { it.type == TaskType.MAINTENANCE }
    val hasInstallationTask = tasks.any { it.type == TaskType.INSTALLATION }

    Box(
        modifier = GlanceModifier
            .height(40.dp)
            .clickable(onClick = onClick)
//            .defaultWeight()
            .then(
                if (isToday) {
                    GlanceModifier.background(Color(0xFFEF3434))
                } else {
                    GlanceModifier.background(Color.Transparent)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (date != null) {
                Text(
                    text = date.get(Calendar.DAY_OF_MONTH).toString(),
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = if (isToday) {
                            ColorProvider(Color.White)
                        } else {
                            ColorProvider(Color(0xFF0D0000))
                        }
                    )
                )

                // Task indicators
                Row {
                    if (hasMaintenanceTask) {
                        Box(
                            modifier = GlanceModifier
                                .size(4.dp)
                                .background(Color(0xFF0E9384)),
                            content = {}
                        )
                    }
                    if (hasMaintenanceTask && hasInstallationTask) {
                        Spacer(modifier = GlanceModifier.width(2.dp))
                    }
                    if (hasInstallationTask) {
                        Box(
                            modifier = GlanceModifier
                                .size(4.dp)
                                .background(Color(0xFF0094BC)),
                            content = {},
                        )
                    }
                }
            }
        }
    }
}