package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Dynamically switches the Android home-screen launcher icon between the dark gray
 * inactive icon (streak not lit yet today) and the vibrant orange active icon
 * (all daily tasks completed today) using manifest activity-aliases.
 */
object LauncherIconManager {
    private const val ALIAS_INACTIVE = "com.example.LauncherInactive"
    private const val ALIAS_ACTIVE = "com.example.LauncherActive"

    fun sync(context: Context, isStreakLit: Boolean) {
        val pm = context.packageManager
        val pkg = context.packageName

        val activeComponent = ComponentName(pkg, ALIAS_ACTIVE)
        val inactiveComponent = ComponentName(pkg, ALIAS_INACTIVE)

        val currentActiveState = pm.getComponentEnabledSetting(activeComponent)
        val currentInactiveState = pm.getComponentEnabledSetting(inactiveComponent)

        val isAlreadyActive = currentActiveState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED &&
            currentInactiveState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED

        val isAlreadyInactive =
            (currentInactiveState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                currentInactiveState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) &&
                (currentActiveState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                    currentActiveState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)

        if (isStreakLit && isAlreadyActive) return
        if (!isStreakLit && isAlreadyInactive) return

        // Enable target alias first so there is never a moment with zero enabled launcher aliases.
        val enableTarget = if (isStreakLit) activeComponent else inactiveComponent
        val disableTarget = if (isStreakLit) inactiveComponent else activeComponent

        pm.setComponentEnabledSetting(
            enableTarget,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        pm.setComponentEnabledSetting(
            disableTarget,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }

    fun isActiveIconEnabled(context: Context): Boolean {
        val pm = context.packageManager
        val activeComponent = ComponentName(context.packageName, ALIAS_ACTIVE)
        return pm.getComponentEnabledSetting(activeComponent) ==
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }
}
