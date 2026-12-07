package com.pgconnect.app.resident.domain

import kotlinx.serialization.Serializable

@Serializable
data class ComplaintResponse(
    val id: String = "",
    val complaintId: String = "",
    val residentId: String = "",
    val description: String = "",
    val status: String = "open",
    val priority: String = "medium",
    val category: String = "",
    val cloudinaryImageUrl: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
    val resolvedAt: String? = null,
)

@Serializable
data class ComplaintDetailResponse(
    val complaint: ComplaintResponse = ComplaintResponse(),
    val comments: List<ComplaintCommentResponse> = emptyList(),
)

@Serializable
data class ComplaintCommentResponse(
    val id: String = "",
    val comment: String = "",
    val createdBy: String = "",
    val createdAt: String = "",
)

@Serializable
data class CategorizeResponse(
    val category: String = "",
    val priority: String = "",
    val confidence: Double = 0.0,
    val reason: String = "",
)

@Serializable
data class MediaSignResponse(
    val signUrl: String = "",
)