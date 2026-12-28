package com.monetcarlos.monetsu.manager.freeze

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.DeadObjectException
import android.os.IBinder
import android.os.Parcel
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.MonetSUApiConstants
import androidx.annotation.StringRes
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.authorization.isManagerRejection
import com.monetcarlos.monetsu.server.ServerConstants
import rikka.parcelablelist.ParcelableListSlice

internal data class FreezeApp(
    val name: String,
    val info: ApplicationInfo,
    val installedAt: Long,
    val enabledState: Int,
    val selectable: Boolean,
    val compat: Boolean,
) {
    val pkg get() = info.packageName
    val system get() = info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
    val frozen get() = compat || enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
    val preferenceKey get() = "${info.uid}/$pkg/$installedAt"
}

internal class FreezeServiceOutdated : IllegalStateException()

internal data class FreezeFailure(val app: FreezeApp, @param:StringRes val reason: Int)

internal data class FreezeResult(val failures: List<FreezeFailure>, val compatCount: Int)

internal object FreezeManager {
    fun list(context: Context, binder: IBinder): List<FreezeApp> =
        request(binder, ServerConstants.BINDER_TRANSACTION_FREEZE_APPS, {}, { reply ->
            @Suppress("UNCHECKED_CAST")
            val apps = (ParcelableListSlice.CREATOR.createFromParcel(reply) as ParcelableListSlice<PackageInfo>).list.orEmpty()
            val states = checkNotNull(reply.createIntArray())
            val available = checkNotNull(reply.createIntArray())
            check(states.size == apps.size && available.size == apps.size)
            apps.mapIndexedNotNull { index, app ->
                val info = app.applicationInfo ?: return@mapIndexedNotNull null
                val name = runCatching { info.loadLabel(context.packageManager).toString() }.getOrDefault(info.packageName)
                FreezeApp(name, info, app.firstInstallTime, states[index], available[index] != 0,
                    available[index] == ServerConstants.FREEZE_ROW_COMPAT)
            }.sortedBy { it.name.lowercase() }
        })

    @Synchronized
    fun change(
        context: Context, binder: IBinder, apps: List<FreezeApp>, freeze: Boolean,
        approvedSystemApps: Set<String> = emptySet(),
    ): FreezeResult {
        if (freeze && apps.any { it.system && it.preferenceKey !in approvedSystemApps }) {
            return FreezeResult(apps.map { FreezeFailure(it, R.string.ms_freeze_unavailable) }, 0)
        }
        val previous = context.createDeviceProtectedStorageContext()
            .getSharedPreferences("frozen_app_states", Context.MODE_PRIVATE)
        var compatCount = 0
        val failures = apps.distinctBy { it.pkg }.mapNotNull { app ->
            if (!app.selectable || app.frozen == freeze) {
                return@mapNotNull FreezeFailure(app, R.string.ms_freeze_unavailable)
            }
            if (!binder.isBinderAlive || MonetSU.getBinder() != binder) {
                return@mapNotNull FreezeFailure(app, R.string.ms_freeze_restart)
            }
            if (freeze && !previous.edit().putInt(app.preferenceKey, app.enabledState).commit()) {
                return@mapNotNull FreezeFailure(app, R.string.ms_freeze_save_failed)
            }
            val restore = previous.getInt(app.preferenceKey, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            val reason = try {
                request(binder, ServerConstants.BINDER_TRANSACTION_SET_APP_FROZEN, { data ->
                    data.writeString(app.pkg)
                    data.writeInt(app.info.uid)
                    data.writeLong(app.installedAt)
                    data.writeBoolean(freeze)
                    data.writeInt(app.enabledState)
                    data.writeInt(restore)
                    val accepted = freeze && app.system && app.preferenceKey in approvedSystemApps
                    data.writeBoolean(accepted)
                    data.writeInt(when {
                        accepted -> ServerConstants.FREEZE_ALLOW_COMPAT
                        !freeze && app.compat -> ServerConstants.FREEZE_RESTORE_COMPAT
                        else -> 0
                    })
                }) { reply ->
                    // Older services return just the boolean, with no failure details.
                    when {
                        reply.readBoolean() -> {
                            if (reply.dataAvail() >= Int.SIZE_BYTES && reply.readInt() == ServerConstants.FREEZE_COMPAT_OK) {
                                compatCount++
                            }
                            null
                        }
                        reply.dataAvail() < Int.SIZE_BYTES -> R.string.ms_freeze_restart
                        else -> when (reply.readInt()) {
                            ServerConstants.FREEZE_ADB_SYSTEM_DENIED -> R.string.ms_freeze_adb_denied
                            ServerConstants.FREEZE_ROOT_DROPPED -> R.string.ms_root_drop_hint
                            ServerConstants.FREEZE_COMPAT_FAILED -> R.string.ms_freeze_compat_failed
                            ServerConstants.FREEZE_DENIED -> R.string.ms_freeze_denied
                            ServerConstants.FREEZE_UNAVAILABLE -> R.string.ms_freeze_unavailable
                            else -> R.string.ms_freeze_unconfirmed
                        }
                    }
                }
            } catch (failure: Exception) {
                if (failure is FreezeServiceOutdated || failure is DeadObjectException || failure.isManagerRejection()) {
                    R.string.ms_freeze_restart
                } else R.string.ms_freeze_unconfirmed
            }
            if (reason == null && !freeze) previous.edit().remove(app.preferenceKey).apply()
            reason?.let { FreezeFailure(app, it) }
        }
        return FreezeResult(failures, compatCount)
    }

    private fun <T> request(binder: IBinder, transaction: Int, write: (Parcel) -> Unit, read: (Parcel) -> T): T {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(MonetSUApiConstants.BINDER_DESCRIPTOR)
            write(data)
            if (!binder.transact(transaction, data, reply, 0)) throw FreezeServiceOutdated()
            reply.readException()
            read(reply)
        } finally {
            reply.recycle()
            data.recycle()
        }
    }
}
