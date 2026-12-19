package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Triggered when the 4-hour free pack cooldown finishes to alert the player.
 */
class FreePackAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        FreePackNotificationHelper.showReadyNotification(context)
    }
}
