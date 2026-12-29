package io.github.miyukiru.octonya.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** 4 种软件图标预设：通过 activity-alias 启停切换桌面图标，默认第 4 个。 */
object IconSwitcher {
    private const val PKG = "io.github.miyukiru.octonya"
    private fun alias(n: Int) = ComponentName(PKG, "$PKG.Icon$n")

    fun apply(context: Context, preset: Int) {
        runCatching {
            val pm = context.packageManager
            for (i in 1..4) {
                pm.setComponentEnabledSetting(alias(i),
                    if (i == preset) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP)
            }
        }
    }
}
