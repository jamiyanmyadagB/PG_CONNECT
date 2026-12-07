package com.pgconnect.app.resident.api

import com.pgconnect.app.resident.domain.NoticeResponse
import retrofit2.http.GET

interface NoticeApi {
    @GET("notices")
    suspend fun getNotices(): List<NoticeResponse>
}