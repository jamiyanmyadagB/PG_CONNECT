package com.pgconnect.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ProbeEntity::class, ComplaintEntity::class], version = 2, exportSchema = false)
abstract class PgDatabase : RoomDatabase() {
    abstract fun probeDao(): ProbeDao
    abstract fun complaintDao(): ComplaintDao
}
