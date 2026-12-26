package id.siklusibu.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.room.Room
import id.siklusibu.app.MainActivity
import id.siklusibu.app.R
import id.siklusibu.app.data.AppDatabase
import id.siklusibu.app.security.DatabaseKeyStore
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import net.sqlcipher.database.SupportFactory

class CycleCoverWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context.applicationContext, manager, appWidgetIds)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CycleCoverWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                updateWidgets(context.applicationContext, manager, ids)
            }
        }

        private suspend fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            var database: AppDatabase? = null
            try {
                database = Room.databaseBuilder(context, AppDatabase::class.java, "siklusibu.db")
                    .openHelperFactory(SupportFactory(DatabaseKeyStore(context).passphrase()))
                    .addMigrations(AppDatabase.MIGRATION_1_2)
                    .build()
                val active = database.cycleDao().getAll().firstOrNull { it.endDate == null }
                val label = if (active == null) context.getString(R.string.no_active_period) else {
                    val day = ChronoUnit.DAYS.between(LocalDate.parse(active.startDate), LocalDate.now()).toInt() + 1
                    context.getString(R.string.period_day, day)
                }
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_cycle_cover)
                    views.setTextViewText(R.id.widget_status, label)
                    val intent = Intent(context, MainActivity::class.java)
                        .putExtra(MainActivity.EXTRA_COVER_ACTION, true)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    val action = PendingIntent.getActivity(
                        context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    views.setOnClickPendingIntent(R.id.widget_action, action)
                    manager.updateAppWidget(id, views)
                }
            } catch (_: Exception) {
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_cycle_cover)
                    views.setTextViewText(R.id.widget_status, context.getString(R.string.widget_unlock_hint))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                database?.close()
            }
        }
    }
}
