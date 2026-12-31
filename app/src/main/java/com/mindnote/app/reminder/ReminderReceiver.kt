package com.mindnote.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mindnote.app.MainActivity
import com.mindnote.app.MindNoteApplication
import com.mindnote.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1)
        if (noteId <= 0) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as MindNoteApplication
                val note = app.repository.get(noteId) ?: return@launch
                if (!note.isScheduled || note.reminderDelivered) return@launch
                val reminderText = app.repository.linesFor(noteId)
                    .joinToString("\n") { it.text }
                    .ifBlank { context.getString(R.string.reminder_body) }
                createChannel(context)
                val openIntent = Intent(context, MainActivity::class.java)
                    .putExtra(EXTRA_NOTE_ID, noteId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    noteId.hashCode(),
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(note.title.ifBlank { context.getString(R.string.reminder_title) })
                    .setContentText(reminderText)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(reminderText))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .build()
                if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    NotificationManagerCompat.from(context).notify(noteId.toInt(), notification)
                }
                app.repository.markReminderDelivered(noteId)
                val next = RepeatRule.nextOccurrence(
                    note.repeatRule,
                    System.currentTimeMillis(),
                    note.scheduledZoneId
                )?.takeIf { next ->
                    note.repeatUntil == null || next <= note.repeatUntil
                }
                if (next != null) {
                    val repeated = note.copy(
                        scheduledAt = next,
                        reminderDelivered = false,
                        updatedAt = System.currentTimeMillis()
                    )
                    app.repository.save(repeated)
                    ReminderScheduler.schedule(context, repeated)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminders_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.reminders_channel_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
        const val CHANNEL_ID = "note_reminders"
    }
}
