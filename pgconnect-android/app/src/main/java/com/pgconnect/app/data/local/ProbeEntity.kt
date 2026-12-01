package com.pgconnect.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "probe_results")
data class ProbeEntity(
    @PrimaryKey val id: Long = 1,
    val status: String,
    val checkedAtEpochMs: Long,
)

@Dao
interface ProbeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProbeEntity)

    @Query("SELECT * FROM probe_results WHERE id = 1")
    fun latest(): Flow<ProbeEntity?>
}
