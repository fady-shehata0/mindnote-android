package com.mindnote.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.mindnote.app.data.Note

object ReminderScheduler {
    fun schedule(context: Context, note: Note) {
        val triggerAt = note.scheduledAt ?: return
        if (!note.isScheduled || note.reminderDelivered || triggerAt <= System.currentTimeMillis()) return
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = reminderIntent(context, note)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancel(context: Context, noteId: Long) {
        val pendingIntent = reminderIntent(context, noteId)
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent)
    }

    fun scheduleAll(context: Context, notes: List<Note>) {
        notes.forEach { schedule(context, it) }
    }

    fun reminderIntent(context: Context, note: Note): PendingIntent =
        reminderIntent(context, note.id)

    private fun reminderIntent(context: Context, noteId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(ReminderReceiver.EXTRA_NOTE_ID, noteId)
        return PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
