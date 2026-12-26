package id.siklusibu.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs", indices = [Index(value = ["date"], unique = true)])
data class DailyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val flow: Int? = null,
    val pain: Int? = null,
    val mood: String? = null,
    val energy: Int? = null,
    val sleepHours: Float? = null,
    val note: String? = null,
)
