package com.sunshine.freeform.utils

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import com.sunshine.freeform.app.MiFreeform

object PreferenceHelper {
    private const val TAG = "PreferenceHelper"
    private const val POPUP_VIEW_MODE_PROPERTY = "persist.avium.popup_view"
    private const val BUBBLE_MODE = "bubble"

    const val SYS_PROP_SMART_SIDEBAR = "persist.avium.smart_sidebar"
    private const val KEY_SMART_SIDEBAR_FALLBACK = "smart_sidebar_fallback"

    const val PACKAGE_SMART_SIDEBAR = "org.avium.smartsidebar"
    const val ACTION_OPEN_SIDEBAR = "org.avium.smartsidebar.DEBUG_OPEN"
    val COMPONENT_APP_PICKER = ComponentName(
        PACKAGE_SMART_SIDEBAR,
        "org.avium.smartsidebar.AppPickerActivity"
    )
    val COMPONENT_SIDEBAR_SETTINGS = ComponentName(
        PACKAGE_SMART_SIDEBAR,
        "org.avium.smartsidebar.SidebarSettingsActivity"
    )

    fun getPopupViewMode(context: Context, default: Boolean = false): Boolean {
        val mode = getSystemProperty(POPUP_VIEW_MODE_PROPERTY, "")
        return mode == BUBBLE_MODE
    }

    fun isSmartSidebarEnabled(context: Context, defaultValue: Boolean = false): Boolean {
        val sp = context.getSharedPreferences(MiFreeform.APP_SETTINGS_NAME, Context.MODE_PRIVATE)
        return try {
            val prop = getSystemProperty(
                SYS_PROP_SMART_SIDEBAR,
                if (defaultValue) "1" else "0"
            )
            when (prop) {
                "1", "true", "TRUE" -> true
                "0", "false", "FALSE" -> false
                else -> sp.getBoolean(KEY_SMART_SIDEBAR_FALLBACK, defaultValue)
            }
        } catch (e: Exception) {
            sp.getBoolean(KEY_SMART_SIDEBAR_FALLBACK, defaultValue)
        }
    }

    fun setSmartSidebarEnabled(context: Context, enabled: Boolean) {
        val value = if (enabled) "1" else "0"
        val sp = context.getSharedPreferences(MiFreeform.APP_SETTINGS_NAME, Context.MODE_PRIVATE)
        try {
            setSystemProperty(SYS_PROP_SMART_SIDEBAR, value)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to set $SYS_PROP_SMART_SIDEBAR=$value", e)
        }
        sp.edit().putBoolean(KEY_SMART_SIDEBAR_FALLBACK, enabled).apply()
    }

    fun createSmartSidebarAppPickerIntent(blacklist: Boolean = false): Intent {
        return Intent().apply {
            component = COMPONENT_APP_PICKER
            putExtra("blacklist", blacklist)
        }
    }

    fun createSmartSidebarSettingsIntent(): Intent {
        return Intent().apply {
            component = COMPONENT_SIDEBAR_SETTINGS
        }
    }

    private fun getSystemProperty(key: String, def: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, def) as? String) ?: def
        } catch (e: Exception) {
            def
        }
    }

    private fun setSystemProperty(key: String, value: String) {
        val clazz = Class.forName("android.os.SystemProperties")
        val method = clazz.getMethod("set", String::class.java, String::class.java)
        method.invoke(null, key, value)
    }
}
