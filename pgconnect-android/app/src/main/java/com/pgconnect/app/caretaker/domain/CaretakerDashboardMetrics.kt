package com.pgconnect.app.caretaker.domain

import kotlinx.serialization.Serializable

@Serializable
data class CaretakerDashboardMetrics(
    val residentsCount: Int = 0,
    val occupiedRooms: Int = 0,
    val vacantBeds: Int = 0,
    val pendingComplaints: Int = 0,
    val overduePayments: Int = 0,
    val cleaningTasks: Int = 0,
    val todayPriority: List<PriorityItem> = emptyList(),
)

@Serializable
data class PriorityItem(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val reason: String = "",
    val urgency: String = "medium",
    val createdAt: String = "",
)