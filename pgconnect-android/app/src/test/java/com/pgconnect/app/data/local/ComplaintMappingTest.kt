package com.pgconnect.app.data.local

import com.pgconnect.app.resident.domain.ComplaintResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class ComplaintMappingTest {

    @Test
    fun entityRoundTripPreservesFields() {
        val original = ComplaintResponse(
            id = "c1",
            complaintId = "c1",
            residentId = "r1",
            description = "Leaky tap",
            status = "open",
            priority = "high",
            category = "room_issue",
            cloudinaryImageUrl = "https://example.com/x.jpg",
            createdAt = "2026-01-01",
            updatedAt = "2026-01-02",
        )

        val restored = original.toEntity().toDomain()

        assertEquals(original, restored)
    }

    @Test
    fun blankIdFallsBackToComplaintId() {
        val original = ComplaintResponse(id = "", complaintId = "c2", description = "Noise")
        val entity = original.toEntity()
        assertEquals("c2", entity.id)
        assertEquals("c2", entity.toDomain().id)
    }
}