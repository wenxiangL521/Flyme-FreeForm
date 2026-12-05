package com.sunshine.freeform.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.preference.PreferenceManager
import com.sunshine.freeform.R
import com.sunshine.freeform.app.MiFreeform
import com.sunshine.freeform.utils.PreferenceHelper
import kotlinx.coroutines.DelicateCoroutinesApi
import java.lang.reflect.Method

/**
 * @author sunshine
 * @date 2021/2/27
 * 通知栏快捷磁贴服务
 */
@DelicateCoroutinesApi
class QuickStartTileService : TileService() {

    override fun onClick() {
        super.onClick()
        val intent = Intent(PreferenceHelper.ACTION_OPEN_SIDEBAR).apply {
            setPackage(PreferenceHelper.PACKAGE_SMART_SIDEBAR)
            putExtra("left", false)
            addFlags(FLAG_RECEIVER_INCLUDE_BACKGROUND)
        }
        sendBroadcast(intent)
        collapseStatusBar()
    }

    @SuppressLint("WrongConstant")
    private fun collapseStatusBar() {
        if (Build.VERSION.SDK_INT >= 31) {
            MiFreeform.me.execShell("cmd statusbar collapse", false)
        } else {
            val service = getSystemService("statusbar") ?: return
            try {
                val clazz = Class.forName("android.app.StatusBarManager")
                val collapse: Method? = clazz.getMethod("collapsePanels")
                collapse?.isAccessible = true
                collapse?.invoke(service)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    companion object {
        private const val FLAG_RECEIVER_INCLUDE_BACKGROUND = 0x01000000
    }
}