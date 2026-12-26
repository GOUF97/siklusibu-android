package id.siklusibu.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC")
    fun observeEntries(): Flow<List<CycleEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: CycleEntry): Long

    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC")
    suspend fun getAll(): List<CycleEntry>

    @Query("DELETE FROM cycle_entries")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun restore(entries: List<CycleEntry>)

    @Query("UPDATE cycle_entries SET endDate = :endDate WHERE id = :id AND endDate IS NULL")
    suspend fun finishPeriod(id: Long, endDate: String): Int
}
