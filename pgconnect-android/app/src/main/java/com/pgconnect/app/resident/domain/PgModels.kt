package com.pgconnect.app.resident.domain

import kotlinx.serialization.Serializable

@Serializable
data class FeedbackResponse(
    val id: String = "",
    val kind: String = "",
    val rating: Int = 0,
    val message: String? = null,
    val createdAt: String = "",
)

@Serializable
data class RoomDto(
    val id: String = "",
    val roomNumber: String = "",
    val floor: String = "",
    val type: String = "",
    val amenities: List<String> = emptyList(),
    val beds: List<BedDto> = emptyList(),
)

@Serializable
data class BedDto(
    val label: String = "",
    val status: String = "",
    val residentId: String? = null,
)

@Serializable
data class AllocationDto(
    val id: String = "",
    val residentId: String = "",
    val pgId: String = "",
    val roomId: String = "",
    val bedLabel: String = "",
    val rentPaise: Long = 0,
    val depositPaise: Long = 0,
    val status: String = "",
    val startDate: String = "",
)

@Serializable
data class PgPaymentDto(
    val id: String = "",
    val residentId: String = "",
    val period: String = "",
    val totalPaise: Long = 0,
    val status: String = "",
    val method: String? = null,
    val paidAt: String? = null,
    val createdAt: String = "",
)
