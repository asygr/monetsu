package com.monetcarlos.monetsu.manager.starter

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.AppLanguage
import com.monetcarlos.monetsu.manager.MainActivity
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.R

/**
 * Status-only UI, not a foreground service. Posting a notification must never
 * trigger Android's foreground-service promotion deadline or kill the manager.
 * Update on binder connection/disconnection and explicit foreground refresh.
 * If the manager is killed, the notification shows the last confirmed status
 * with its timestamp rather than claiming a live service monitor.
 */
internal object ServiceStatusNotification {
    const val KEY = "ongoing_service_status"
    const val DEFAULT_ENABLED = false
    const val ACTION_OPEN_CONTROLS = "com.monetcarlos.monetsu.action.SHOW_STARTUP_OPTIONS"
    private const val CHANNEL = "monetsu_service_status"
    private const val ID = 0x4d5359

    fun enabled(): Boolean = MonetSUSettings.getPreferences().getBoolean(KEY, DEFAULT_ENABLED)

    fun syncFromForeground(context: Context) = refresh(context)

    fun refresh(context: Context) {
        try {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (!enabled() || !manager.areNotificationsEnabled()) {
                manager.cancel(ID)
                return
            }
            val localized = AppLanguage.localizedContext(context)
            val channel = NotificationChannel(CHANNEL, localized.getString(R.string.ms_service_status_notification),
                NotificationManager.IMPORTANCE_LOW)
            channel.setShowBadge(false)
            manager.createNotificationChannel(channel)
            if (manager.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) {
                manager.cancel(ID)
                return
            }
            val running = MonetSU.pingBinder()
            val controls = PendingIntent.getActivity(context, 2,
                Intent(context, MainActivity::class.java).setAction(ACTION_OPEN_CONTROLS)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE)
            val home = PendingIntent.getActivity(context, 1, Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
            manager.notify(ID, Notification.Builder(localized, CHANNEL)
                .setSmallIcon(R.drawable.ic_system_icon)
                .setContentTitle(localized.getString(if (running) R.string.ms_status_running_title else R.string.ms_status_stopped_title))
                .setContentText(localized.getString(R.string.ms_status_notification_text))
                .setContentIntent(home)
                .addAction(Notification.Action.Builder(null,
                    localized.getString(if (running) R.string.ms_start_methods else R.string.ms_start_service), controls).build())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(true)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .build())
        } catch (e: RuntimeException) {
            Log.w("MonetSUStatus", "Status notification unavailable: ${e.javaClass.simpleName}")
        } catch (e: LinkageError) {
            Log.w("MonetSUStatus", "Status notification unavailable: ${e.javaClass.simpleName}")
        }
    }
}
