package com.pgconnect.app.resident.data

import com.pgconnect.app.data.local.ComplaintDao
import com.pgconnect.app.data.local.toDomain
import com.pgconnect.app.data.local.toEntity
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.domain.ComplaintResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComplaintsRepository @Inject constructor(
    private val residentApi: ResidentApi,
    private val complaintDao: ComplaintDao,
) {
    fun observeComplaints(): Flow<List<ComplaintResponse>> =
        complaintDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun refresh() {
        val remote = residentApi.getComplaints()
        complaintDao.clear()
        complaintDao.upsertAll(remote.map { it.toEntity() })
    }

    suspend fun raiseComplaint(description: String, priority: String, mediaUrl: String?): ComplaintResponse {
        val created = residentApi.raiseComplaint(description, priority, mediaUrl)
        complaintDao.upsertAll(listOf(created.toEntity()))
        return created
    }
}