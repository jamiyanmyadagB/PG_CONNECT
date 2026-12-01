package com.pgconnect.app.data

import com.pgconnect.app.data.local.ProbeDao
import com.pgconnect.app.data.local.ProbeEntity
import com.pgconnect.app.data.remote.HealthApi
import com.pgconnect.app.data.remote.HealthResponse
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerStatusRepository
    @Inject
    constructor(
        private val healthApi: HealthApi,
        private val probeDao: ProbeDao,
    ) {
        fun cached(): Flow<ProbeEntity?> = probeDao.latest()

        suspend fun probe(): Result<HealthResponse> =
            runCatching {
                val response = healthApi.readiness()
                val body = response.body() ?: HealthResponse("UNKNOWN")
                probeDao.upsert(
                    ProbeEntity(
                        status = body.status,
                        checkedAtEpochMs = System.currentTimeMillis(),
                    ),
                )
                body
            }
    }
