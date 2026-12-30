package com.monetcarlos.monetsu.manager.shell

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.UserManager
import android.util.Log
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.AppLanguage
import com.monetcarlos.monetsu.manager.MainActivity
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.R

/**
 * Optional, visible manager-process lifetime support for already-authorized legacy rish
 * clients. Inspired by the Shizuku+ legacy rish keep-alive feature; this implementation
 * does not change the Binder request protocol, identities or permission decisions.
 *
 * In particular, we start only from an explicit foreground UI entry point, never use
 * startForegroundService (and its mandatory promotion deadline), and never restart a
 * killed manager/service from a client request, boot event or background alarm.
 */
class LegacyRishKeepAliveService : Service() {
    private var promoted = false
    private var receiverRegistered = false
    private val preferences get() = MonetSUSettings.getPreferences()
    private val deadListener = MonetSU.OnBinderDeadListener { stopSelf() }
    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if ((key == KEY || key == null) && !enabled()) stopSelf()
    }
    private val notificationStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!eligible(this@LegacyRishKeepAliveService)) stopSelf()
        }
    }

    override fun onCreate() {
        super.onCreate()
        MonetSU.addBinderDeadListener(deadListener)
        preferences.registerOnSharedPreferenceChangeListener(preferenceListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Re-check after the asynchronous start, including a blocked notification
        // channel, manual stop or binder death between the UI check and this callback.
        try {
            if (!eligible(this)) {
                stopSelf()
                return START_NOT_STICKY
            }

            if (!promoted) {
                val localized = AppLanguage.localizedContext(this)
                val notification = Notification.Builder(localized, CHANNEL)
                    .setSmallIcon(R.drawable.ic_system_icon)
                    .setContentTitle(localized.getString(R.string.ms_legacy_rish_keepalive_active))
                    .setContentText(localized.getString(R.string.ms_legacy_rish_keepalive_notification))
                    .setContentIntent(PendingIntent.getActivity(this, ID,
                        Intent(this, MainActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                        PendingIntent.FLAG_IMMUTABLE))
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setVisibility(Notification.VISIBILITY_PRIVATE)
                    .build()
                if (Build.VERSION.SDK_INT >= 34) {
                    startForeground(ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
                } else {
                    startForeground(ID, notification)
                }
                promoted = true

                val filter = IntentFilter(NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED).apply {
                    addAction(NotificationManager.ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED)
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    registerReceiver(notificationStateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    @Suppress("UnspecifiedRegisterReceiverFlag")
                    registerReceiver(notificationStateReceiver, filter)
                }
                receiverRegistered = true
            }
            if (!eligible(this)) stopSelf()
        } catch (error: RuntimeException) {
            // The activity may have left the foreground, or the ROM may refuse
            // promotion. Because the UI used startService, it is safe to stop here.
            Log.w(TAG, "Legacy rish keep-alive unavailable: ${error.javaClass.simpleName}")
            stopSelf()
        } catch (error: LinkageError) {
            Log.w(TAG, "Legacy rish keep-alive unavailable: ${error.javaClass.simpleName}")
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        MonetSU.removeBinderDeadListener(deadListener)
        preferences.unregisterOnSharedPreferenceChangeListener(preferenceListener)
        if (receiverRegistered) unregisterReceiver(notificationStateReceiver)
        if (promoted) stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val KEY = LegacyRishKeepAlivePolicy.KEY
        const val DEFAULT_ENABLED = LegacyRishKeepAlivePolicy.DEFAULT_ENABLED
        private const val TAG = "MonetSULegacyRish"
        private const val CHANNEL = "monetsu_legacy_rish_keepalive"
        private const val ID = 0x4d535a

        fun enabled(): Boolean = runCatching {
            MonetSUSettings.getPreferences().getBoolean(KEY, DEFAULT_ENABLED)
        }.getOrDefault(DEFAULT_ENABLED)

        private fun eligible(context: Context): Boolean {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return false
            val unlocked = context.getSystemService(UserManager::class.java)?.isUserUnlocked == true
            return LegacyRishKeepAlivePolicy.allowed(enabled(), unlocked, MonetSU.pingBinder(),
                manager.areNotificationsEnabled(),
                manager.getNotificationChannel(CHANNEL)?.importance?.let {
                    it != NotificationManager.IMPORTANCE_NONE
                } == true)
        }

        /** Only call from resumed UI or a user gesture in the foreground. */
        fun syncFromForeground(context: Context) {
            val intent = Intent(context, LegacyRishKeepAliveService::class.java)
            try {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                if (enabled() && manager.areNotificationsEnabled()) {
                    val localized = AppLanguage.localizedContext(context)
                    manager.createNotificationChannel(NotificationChannel(CHANNEL,
                        localized.getString(R.string.ms_legacy_rish_keepalive),
                        NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) })
                }
                if (eligible(context)) context.startService(intent)
                else context.stopService(intent)
            } catch (error: RuntimeException) {
                Log.w(TAG, "Legacy rish keep-alive unavailable: ${error.javaClass.simpleName}")
            } catch (error: LinkageError) {
                Log.w(TAG, "Legacy rish keep-alive unavailable: ${error.javaClass.simpleName}")
            }
        }
    }
}
