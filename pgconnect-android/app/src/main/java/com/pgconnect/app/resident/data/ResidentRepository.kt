package com.pgconnect.app.resident.data

import com.pgconnect.app.auth.api.AuthApi
import com.pgconnect.app.resident.api.NoticeApi
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.domain.DashboardResponse
import com.pgconnect.app.resident.domain.NotificationResponse
import com.pgconnect.app.resident.domain.NoticeResponse
import com.pgconnect.app.resident.domain.RoomResponse

import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class ResidentRepository @Inject constructor(
    private val authApi: AuthApi,
    private val residentApi: ResidentApi,
    private val noticeApi: NoticeApi,
) {

    suspend fun getDashboard(): DashboardResponse {
        return residentApi.getDashboard()
    }

    suspend fun getMyRoom(): RoomResponse {
        return residentApi.getMyRoom()
    }

    suspend fun getNotifications(): List<NotificationResponse> {
        return residentApi.getNotifications()
    }

    suspend fun markNotificationRead(id: String) {
        residentApi.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead() {
        residentApi.markAllNotificationsRead()
    }

    suspend fun getNotices(): List<NoticeResponse> {
        return noticeApi.getNotices()
    }
}