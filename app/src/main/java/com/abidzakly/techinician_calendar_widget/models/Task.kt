package com.abidzakly.techinician_calendar_widget.models

import android.content.Context
import android.content.Intent
import com.abidzakly.techinician_calendar_widget.MainActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class TaskType {
    MAINTENANCE, INSTALLATION
}

data class Task(
    val id: String,
    val type: TaskType,
    val assignmentDate: String?,
    val title: String
)

fun Calendar.isSameDay(other: Calendar): Boolean {
    return get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)
}

fun getTasksForMonth(month: Calendar): List<Task> {
    // TODO: Implement your data fetching logic
    // This could read from SharedPreferences, local database, or API
    return emptyList()
}

fun getTasksForDate(tasks: List<Task>, date: Calendar): List<Task> {
    return tasks.filter { task ->
        task.assignmentDate?.let { dateString ->
            try {
                val taskDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
                val taskCalendar = Calendar.getInstance().apply { time = taskDate }
                taskCalendar.isSameDay(date)
            } catch (e: Exception) {
                false
            }
        } ?: false
    }
}

fun openFlutterApp(context: Context, date: Calendar) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("selected_date", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date.time))
    }
    context.startActivity(intent)
}