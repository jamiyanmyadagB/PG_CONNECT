package com.pgconnect.app.owner.api

import com.pgconnect.app.owner.domain.OwnerDashboardMetrics
import retrofit2.http.GET
import retrofit2.http.Header

interface OwnerApi {
    @GET("dashboard/owner")
    suspend fun getDashboard(): OwnerDashboardMetrics
}