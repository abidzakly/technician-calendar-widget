package com.abidzakly.techinician_calendar_widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import com.abidzakly.techinician_calendar_widget.models.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WidgetDataManager {
    companion object {
        private const val PREFS_NAME = "calendar_widget_data"
        private const val TASKS_KEY = "tasks_json"
        
        fun saveTasksData(context: Context, tasks: List<Task>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val gson = Gson()
            val tasksJson = gson.toJson(tasks)
            prefs.edit().putString(TASKS_KEY, tasksJson).apply()
            
            // Update widget
            updateWidget(context)
        }
        
        fun getTasksData(context: Context): List<Task> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val tasksJson = prefs.getString(TASKS_KEY, null)
            return if (tasksJson != null) {
                val gson = Gson()
                val type = object : TypeToken<List<Task>>() {}.type
                gson.fromJson(tasksJson, type)
            } else {
                emptyList()
            }
        }
        
        private fun updateWidget(context: Context) {
            val intent = Intent(context, CalendarWidgetReceiver::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            context.sendBroadcast(intent)
        }
    }
}