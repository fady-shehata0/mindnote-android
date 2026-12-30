package com.mindnote.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindnote.app.MindNoteApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (
            intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            intent.action != Intent.ACTION_TIME_CHANGED &&
            intent.action != Intent.ACTION_TIMEZONE_CHANGED &&
            intent.action != ACTION_QUICKBOOT_POWERON
        ) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as MindNoteApplication
                ReminderScheduler.scheduleAll(
                    context,
                    app.repository.pendingReminders(System.currentTimeMillis())
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_QUICKBOOT_POWERON =
            "android.intent.action.QUICKBOOT_POWERON"
    }
}
