package com.pgconnect.app.di

import android.content.Context
import androidx.room.Room
import com.pgconnect.app.data.local.PgDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(
        @ApplicationContext context: Context,
    ): PgDatabase =
        Room
            .databaseBuilder(context, PgDatabase::class.java, "pgconnect.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun probeDao(database: PgDatabase) = database.probeDao()

    @Provides
    fun complaintDao(database: PgDatabase) = database.complaintDao()
}
