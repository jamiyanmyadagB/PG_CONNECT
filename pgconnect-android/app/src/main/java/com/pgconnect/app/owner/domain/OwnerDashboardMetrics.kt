package com.pgconnect.app.owner.domain

import kotlinx.serialization.Serializable

@Serializable
data class OwnerDashboardMetrics(
    val occupancyPct: Double = 0.0,
    val monthlyRevenuePaise: Long = 0,
    val monthlyRevenuePctChange: Double = 0.0,
    val pendingRentCount: Long = 0,
    val openComplaints: Long = 0,
    val caretakerActivityScore: Long = 0,
    val avgResponseTimeHours: Long = 0,
    val revenueSeries: List<RevenueSeriesEntry> = emptyList(),
)

@Serializable
data class RevenueSeriesEntry(
    val monthLabel: String = "",
    val revenuePaise: Long = 0,
    val pctChange: Double = 0.0,
)