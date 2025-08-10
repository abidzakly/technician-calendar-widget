package com.abidzakly.techinician_calendar_widget

import android.annotation.TargetApi
import android.content.Context
import android.os.Build
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent

@TargetApi(Build.VERSION_CODES.S)
class CalendarWidgetProvider : GlanceAppWidget() {

    override val glanceAppWidget = CalendarGlanceWidget()

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            CalendarWidgetContent()
        }
    }
}