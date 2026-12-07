package com.pgconnect.app.resident.domain

import kotlinx.serialization.Serializable

@Serializable
data class DashboardResponse(
    val greeting: String = "",
    val pgName: String = "",
    val roomNumber: String = "",
    val bedLabel: String = "",
    val rentDuePaise: Long = 0,
    val paymentStatus: String = "none",
    val paymentPeriod: String = "",
    val allocationStatus: String = "PENDING_ALLOCATION",
)

@Serializable
data class RoomResponse(
    val hasAllocation: Boolean = false,
    val roomNumber: String = "",
    val floor: String = "",
    val type: String = "",
    val bedLabel: String = "",
    val amenities: List<String> = emptyList(),
    val roommates: List<String> = emptyList(),
    val rentPaise: Long = 0,
    val depositPaise: Long = 0,
    val startDate: String = "",
)

@Serializable
data class NotificationResponse(
    val id: String = "",
    val userId: String = "",
    val pgId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "",
    val read: Boolean = false,
    val createdAt: String = "",
    val readAt: String? = null,
)

@Serializable
data class CreateNoticeRequest(
    val title: String,
    val body: String,
    val type: String = "announcement",
    val audience: String = "all",
)

@Serializable
data class NoticeResponse(
    val id: String = "",
    val pgId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "",
    val createdBy: String = "",
    val audience: String = "",
    val publishedAt: String = "",
)