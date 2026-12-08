package com.timeshift.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.RemoteViews
import androidx.core.content.edit
import androidx.core.net.toUri
import com.timeshift.app.R

class TimeoutWidgetProvider : AppWidgetProvider() {

    data class TimeoutPreset(
        val label: String,
        val timeoutMs: Int
    )

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CYCLE_TIMEOUT) {
            handleWidgetClick(context)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    private fun handleWidgetClick(context: Context) {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsScreen(context)
            return
        }

        val currentTimeoutMs = resolveCurrentTimeoutMs(context)
        val currentIndex = TIMEOUT_PRESETS.indexOfFirst { it.timeoutMs == currentTimeoutMs }
        val nextPreset = TIMEOUT_PRESETS[(currentIndex + 1) % TIMEOUT_PRESETS.size]

        val updated = Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_OFF_TIMEOUT,
            nextPreset.timeoutMs
        )
        if (updated) {
            saveTimeoutMs(context, nextPreset.timeoutMs)
        }
        refreshAllWidgets(context)
    }

    private fun openWriteSettingsScreen(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            "package:${context.packageName}".toUri()
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    companion object {
        const val ACTION_CYCLE_TIMEOUT = "com.timeshift.app.action.CYCLE_TIMEOUT"
        private const val PREFS_NAME = "timeout_widget_prefs"
        private const val KEY_LAST_TIMEOUT_MS = "last_timeout_ms"
        private const val INVALID_TIMEOUT_MS = -1

        val TIMEOUT_PRESETS = listOf(
            TimeoutPreset(label = "30mp", timeoutMs = 30_000),
            TimeoutPreset(label = "1p", timeoutMs = 60_000),
            TimeoutPreset(label = "5p", timeoutMs = 300_000),
            TimeoutPreset(label = "10p", timeoutMs = 600_000)
        )

        fun refreshAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, TimeoutWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateWidget(context, appWidgetManager, appWidgetId)
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val label = resolveDisplayLabel(context)
            val views = RemoteViews(context.packageName, R.layout.widget_screen_timeout)
            views.setTextViewText(R.id.widget_timeout_value, label)

            val clickIntent = Intent(context, TimeoutWidgetProvider::class.java).apply {
                action = ACTION_CYCLE_TIMEOUT
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun getSystemTimeoutMs(context: Context): Int {
            return try {
                Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_OFF_TIMEOUT
                )
            } catch (_: Settings.SettingNotFoundException) {
                INVALID_TIMEOUT_MS
            }
        }

        fun getSavedTimeoutMs(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getInt(KEY_LAST_TIMEOUT_MS, INVALID_TIMEOUT_MS)
        }

        fun saveTimeoutMs(context: Context, timeoutMs: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                putInt(KEY_LAST_TIMEOUT_MS, timeoutMs)
            }
        }

        fun resolveCurrentTimeoutMs(context: Context): Int {
            val systemTimeoutMs = getSystemTimeoutMs(context)
            val savedTimeoutMs = getSavedTimeoutMs(context)

            return when {
                systemTimeoutMs > 0 -> {
                    if (systemTimeoutMs != savedTimeoutMs) {
                        saveTimeoutMs(context, systemTimeoutMs)
                    }
                    systemTimeoutMs
                }
                savedTimeoutMs > 0 -> savedTimeoutMs
                else -> TIMEOUT_PRESETS.first().timeoutMs
            }
        }

        fun resolveDisplayLabel(context: Context): String {
            return formatTimeoutLabel(resolveCurrentTimeoutMs(context))
        }

        fun formatTimeoutLabel(timeoutMs: Int): String {
            TIMEOUT_PRESETS.firstOrNull { it.timeoutMs == timeoutMs }?.let {
                return it.label
            }
            val totalSeconds = timeoutMs / 1000
            return if (totalSeconds < 60) {
                "${totalSeconds}mp"
            } else {
                val minutes = totalSeconds / 60
                "${minutes}p"
            }
        }
    }
}
