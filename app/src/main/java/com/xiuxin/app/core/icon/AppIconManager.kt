package com.xiuxin.app.core.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class DisguiseIcon(
    val id: String,
    val displayName: String,
    val aliasClassName: String
) {
    DEFAULT("default", "修心（默认）", "com.xiuxin.app.alias.DefaultAlias"),
    DIARY("diary", "修行日记", "com.xiuxin.app.alias.DiaryAlias"),
    HABIT("habit", "习惯打卡", "com.xiuxin.app.alias.HabitAlias"),
    NOTES("notes", "清风笔记", "com.xiuxin.app.alias.NotesAlias");

    companion object {
        fun fromId(id: String): DisguiseIcon = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

@Singleton
class AppIconManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun applyDisguiseIcon(target: DisguiseIcon) {
        val pm = context.packageManager
        DisguiseIcon.entries.forEach { entry ->
            val component = ComponentName(context, entry.aliasClassName)
            val newState = if (entry == target) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            val currentState = pm.getComponentEnabledSetting(component)
            if (currentState != newState) {
                pm.setComponentEnabledSetting(
                    component,
                    newState,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
