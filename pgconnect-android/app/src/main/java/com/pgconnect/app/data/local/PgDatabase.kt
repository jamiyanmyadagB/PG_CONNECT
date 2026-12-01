package com.pgconnect.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ProbeEntity::class], version = 1, exportSchema = false)
abstract class PgDatabase : RoomDatabase() {
    abstract fun probeDao(): ProbeDao
}
