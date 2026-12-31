package com.monetcarlos.monetsu.manager.diagnostics

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Process
import android.util.Log
import com.monetcarlos.monetsu.manager.glass.GlassCompatibility
import com.monetcarlos.monetsu.manager.diagnostics.StartupCrashPolicy.confirmedStartupCrash

/**
 * Store a small, non-portable marker before composing the launcher UI. On the
 * next process, require a matching actual crash; background eviction, a force
 * stop or a stale marker are not evidence of a renderer crash.
 */
internal object StartupCrashRecovery {
    private const val PREFS = "monet-startup-recovery"
    private const val STARTED = "started_at"
    private const val PID = "pid"
    private var beganInProcess = false
    private var pending = false

    @Synchronized
    fun begin(context: Context): Boolean {
        if (beganInProcess) return false
        beganInProcess = true
        val prefs = preferences(context)
        val now = System.currentTimeMillis()
        val currentPid = Process.myPid()
        val previousPid = prefs.getInt(PID, 0)
        val previousStart = prefs.getLong(STARTED, 0L)
        val confirmed = if (previousStart > 0L && previousPid > 0 && previousPid != currentPid) {
            val exits = runCatching {
                context.getSystemService(ActivityManager::class.java)
                    .getHistoricalProcessExitReasons(context.packageName, previousPid, 8)
            }.getOrDefault(emptyList())
            // Exit info can be delayed. The installed uncaught handler writes
            // a private timestamp/PID synchronously before the process exits.
            val crashTimestamp = CrashJournal.recordedCrashTimestamp(context, previousPid)
            exits.any { exit ->
                confirmedStartupCrash(
                    previousStart, previousPid, currentPid, exit.timestamp, exit.pid,
                    exit.reason == ApplicationExitInfo.REASON_CRASH ||
                        exit.reason == ApplicationExitInfo.REASON_CRASH_NATIVE,
                )
            } || confirmedStartupCrash(previousStart, previousPid, currentPid,
                crashTimestamp, previousPid, crashTimestamp != null)
        } else false
        val recovery = confirmed && !GlassCompatibility.enabled
        if (recovery) {
            GlassCompatibility.update(true)
            Log.w("StartupRecovery", "Confirmed prior startup crash; enabling glass compatibility")
        }
        // Persist before drawing; avoid starting the UI with an unconfirmed
        // asynchronous write. The marker is consumed by this process.
        pending = prefs.edit().putLong(STARTED, now).putInt(PID, currentPid).commit()
        return recovery
    }

    @Synchronized
    fun healthyOrStopped(context: Context) {
        if (!pending) return
        val prefs = preferences(context)
        if (prefs.getInt(PID, 0) == Process.myPid()) {
            prefs.edit().remove(STARTED).remove(PID).commit()
        }
        pending = false
    }

    private fun preferences(context: Context) =
        context.createDeviceProtectedStorageContext().getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE,
        )
}
