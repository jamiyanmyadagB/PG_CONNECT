package com.pgconnect.app.caretaker.api

import com.pgconnect.app.caretaker.domain.CaretakerDashboardMetrics
import com.pgconnect.app.caretaker.domain.PriorityItem
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface CaretakerApi {
    @GET("dashboard/caretaker")
    suspend fun getDashboard(): CaretakerDashboardMetrics

    @GET("ai/priorities")
    suspend fun getPriorities(): List<PriorityItem>
}