package com.pgconnect.app.data.remote

import retrofit2.Response
import retrofit2.http.GET

/** Shape of the Spring Boot health endpoint response. */
data class HealthResponse(
    val status: String = "",
)

/** Retrofit interface for the backend readiness probe. */
interface HealthApi {
    @GET("actuator/health/readiness")
    suspend fun readiness(): Response<HealthResponse>
}
