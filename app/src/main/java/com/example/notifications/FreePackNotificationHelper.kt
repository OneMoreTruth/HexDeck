package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Manages the 4-hour timed free pack countdown notification (live chronometer in shade)
 * and the "Free Pack Ready" alert scheduled via AlarmManager.setAndAllowWhileIdle
 * (Play-Policy compliant: no SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM needed).
 */
object FreePackNotificationHelper {
    private const val TAG = "FreePackNotify"
    private const val PREFS_NAME = "hexdeck_prefs"
    private const val KEY_NOTIFICATIONS_ENABLED = "timed_pack_notifications_enabled"
    private const val KEY_NEXT_READY_AT_MS = "timed_pack_next_ready_at_ms"

    const val CHANNEL_COUNTDOWN = "hexdeck_free_pack_countdown"
    const val CHANNEL_READY = "hexdeck_free_pack_ready"
    const val CHANNEL_TRADES = "hexdeck_trade_alerts"

    private const val NOTIFICATION_ID_COUNTDOWN = 4101
    private const val NOTIFICATION_ID_READY = 4102
    private const val NOTIFICATION_ID_TRADE = 4103
    private const val NOTIFICATION_ID_GIFT = 4104
    private const val REQUEST_CODE_ALARM = 4201
    private const val REQUEST_CODE_OPEN_APP = 4202

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val countdownChannel = NotificationChannel(
            CHANNEL_COUNTDOWN,
            "Free Pack Countdown",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows a live silent countdown until your next 4-hour free pack."
            setShowBadge(false)
        }

        val readyChannel = NotificationChannel(
            CHANNEL_READY,
            "Free Pack Ready Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifies you when your 4-hour free HexDeck pack is ready to claim."
            enableVibration(true)
        }

        val tradeChannel = NotificationChannel(
            CHANNEL_TRADES,
            "Trade & Gift Requests",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifies you when a friend sends you a trade request or gift."
            enableVibration(true)
        }

        manager.createNotificationChannel(countdownChannel)
        manager.createNotificationChannel(readyChannel)
        manager.createNotificationChannel(tradeChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun isNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFICATIONS_ENABLED, false)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)
            .apply()
        if (!enabled) {
            cancelAll(context)
        }
    }

    fun getStoredNextReadyAtMs(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_NEXT_READY_AT_MS, 0L)

    /**
     * Synchronizes the scheduled alarm and live countdown notification with the latest
     * cooldown target timestamp from Firestore.
     */
    fun syncCountdownNotification(context: Context, nextReadyAtMs: Long?) {
        ensureChannels(context)
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        if (nextReadyAtMs == null || nextReadyAtMs <= System.currentTimeMillis()) {
            prefs.edit().remove(KEY_NEXT_READY_AT_MS).apply()
            cancelScheduledAlarm(appContext)
            cancelCountdownNotification(appContext)
            return
        }

        prefs.edit().putLong(KEY_NEXT_READY_AT_MS, nextReadyAtMs).apply()

        if (!isNotificationsEnabled(appContext) || !hasNotificationPermission(appContext)) {
            cancelScheduledAlarm(appContext)
            cancelCountdownNotification(appContext)
            return
        }

        scheduleReadyAlarm(appContext, nextReadyAtMs)
        postCountdownNotification(appContext, nextReadyAtMs)
    }

    private fun scheduleReadyAlarm(context: Context, triggerAtMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context)
        alarmManager.cancel(pendingIntent)
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMs,
                pendingIntent
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "Unable to schedule free pack alarm", e)
        }
    }

    private fun cancelScheduledAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(context))
    }

    private fun postCountdownNotification(context: Context, nextReadyAtMs: Long) {
        if (!hasNotificationPermission(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_notification_pack)
            .setContentTitle("Free HexDeck Pack Charging")
            .setContentText("Your next booster unlocks when the timer reaches 00:00")
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setWhen(nextReadyAtMs)
            .setShowWhen(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(buildOpenAppPendingIntent(context))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_COUNTDOWN, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission missing when posting countdown", e)
        }
    }

    fun showReadyNotification(context: Context) {
        ensureChannels(context)
        val appContext = context.applicationContext
        cancelCountdownNotification(appContext)
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_NEXT_READY_AT_MS)
            .apply()

        if (!isNotificationsEnabled(appContext) || !hasNotificationPermission(appContext)) return

        val notification = NotificationCompat.Builder(appContext, CHANNEL_READY)
            .setSmallIcon(R.drawable.ic_notification_pack)
            .setContentTitle("Your Free Pack Is Ready!")
            .setContentText("A free HexDeck booster pack awaits in the Vault. Rip it open now.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(appContext))
            .build()

        try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_READY, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission missing when posting ready alert", e)
        }
    }

    fun showIncomingTradeNotification(context: Context, sellerName: String, summary: String) {
        ensureChannels(context)
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return

        val notification = NotificationCompat.Builder(appContext, CHANNEL_TRADES)
            .setSmallIcon(R.drawable.ic_notification_pack)
            .setContentTitle("New Trade Request from $sellerName")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(appContext))
            .build()

        try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_TRADE, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission missing when posting trade alert", e)
        }
    }

    fun showIncomingGiftNotification(context: Context, senderName: String, summary: String) {
        ensureChannels(context)
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return

        val notification = NotificationCompat.Builder(appContext, CHANNEL_TRADES)
            .setSmallIcon(R.drawable.ic_notification_pack)
            .setContentTitle("New Friend Gift from $senderName")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(appContext))
            .build()

        try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_GIFT, notification)
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission missing when posting gift alert", e)
        }
    }

    fun cancelCountdownNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_COUNTDOWN)
    }

    fun cancelReadyNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_READY)
    }

    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        cancelScheduledAlarm(appContext)
        cancelCountdownNotification(appContext)
        cancelReadyNotification(appContext)
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, FreePackAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildOpenAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_APP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
