package id.siklusibu.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_entries")
data class CycleEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDate: String,
    val endDate: String? = null,
    val flow: Int? = null,
    val pain: Int? = null,
    val mood: String? = null,
    val energy: Int? = null,
    val sleepHours: Float? = null,
    val note: String? = null,
)
