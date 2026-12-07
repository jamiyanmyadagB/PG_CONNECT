package com.pgconnect.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.pgconnect.app.resident.domain.ComplaintResponse
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val complaintId: String,
    val residentId: String,
    val description: String,
    val status: String,
    val priority: String,
    val category: String,
    val cloudinaryImageUrl: String?,
    val createdAt: String,
    val updatedAt: String,
)

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ComplaintEntity>)

    @Query("DELETE FROM complaints")
    suspend fun clear()
}

fun ComplaintResponse.toEntity(): ComplaintEntity = ComplaintEntity(
    id = id.ifBlank { complaintId },
    complaintId = complaintId,
    residentId = residentId,
    description = description,
    status = status,
    priority = priority,
    category = category,
    cloudinaryImageUrl = cloudinaryImageUrl,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ComplaintEntity.toDomain(): ComplaintResponse = ComplaintResponse(
    id = id,
    complaintId = complaintId,
    residentId = residentId,
    description = description,
    status = status,
    priority = priority,
    category = category,
    cloudinaryImageUrl = cloudinaryImageUrl,
    createdAt = createdAt,
    updatedAt = updatedAt,
)