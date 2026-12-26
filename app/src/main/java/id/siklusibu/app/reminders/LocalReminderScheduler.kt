package id.siklusibu.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

object LocalReminderScheduler {
    private const val PREFS = "local_reminder_preferences"
    private const val ENABLED = "enabled"

    fun isEnabled(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(ENABLED, enabled).apply()
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (enabled) {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                nextReminderTime(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent(context),
            )
        } else {
            alarmManager.cancel(pendingIntent(context))
        }
    }

    fun rescheduleAfterBoot(context: Context) {
        if (isEnabled(context)) setEnabled(context, true)
    }

    private fun nextReminderTime(): Long {
        val now = LocalDateTime.now()
        var next = now.withHour(20).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        5001,
        Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_REMIND),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
