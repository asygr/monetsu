// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.manager.starter

import com.monetcarlos.monetsu.manager.application
import java.io.File

object Starter {

    private val starterFile = File(application.applicationInfo.nativeLibraryDir, "libmonetsu.so")

    val userCommand: String = starterFile.absolutePath

    val adbCommand = "adb shell $userCommand"

    /** Run only on an explicitly authorized USB/OTG ADB host. A prepared
     * helper remains bound to the current primary user and this boot. */
    fun caesarUsbCommand(): String = buildString {
        append(adbCommand).append(" --if-stopped")
        if (com.monetcarlos.monetsu.manager.utils.UserHandleCompat.myUserId() == 0 &&
            OfflineAccess.isEnabled()) append(" --prepare-offline=0")
    }

    val internalCommand = "$userCommand --apk=${application.applicationInfo.sourceDir}"
}
