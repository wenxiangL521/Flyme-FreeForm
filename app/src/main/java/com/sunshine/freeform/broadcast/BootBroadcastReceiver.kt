package com.sunshine.freeform.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * @author sunshine
 * @date 2021/3/8
 */
class BootBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Legacy floating sidebar ForegroundService has been removed in favor of AviumSmartSidebar.
    }

    companion object {
        const val action_boot = "android.intent.action.BOOT_COMPLETED"
    }
}
