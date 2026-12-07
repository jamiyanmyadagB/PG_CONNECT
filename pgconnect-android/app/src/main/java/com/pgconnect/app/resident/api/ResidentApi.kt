package com.pgconnect.app.resident.api

import com.pgconnect.app.resident.domain.AllocationDto
import com.pgconnect.app.resident.domain.BillResponse
import com.pgconnect.app.resident.domain.CategorizeResponse
import com.pgconnect.app.resident.domain.ComplaintCommentResponse
import com.pgconnect.app.resident.domain.ComplaintDetailResponse
import com.pgconnect.app.resident.domain.ComplaintResponse
import com.pgconnect.app.resident.domain.CreateNoticeRequest
import com.pgconnect.app.resident.domain.DashboardResponse
import com.pgconnect.app.resident.domain.FeedbackResponse
import com.pgconnect.app.resident.domain.MediaSignResponse
import com.pgconnect.app.resident.domain.NoticeResponse
import com.pgconnect.app.resident.domain.NotificationResponse
import com.pgconnect.app.resident.domain.PaymentHistoryResponse
import com.pgconnect.app.resident.domain.PgPaymentDto
import com.pgconnect.app.resident.domain.RoomDto
import com.pgconnect.app.resident.domain.RoomResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ResidentApi {
    @GET("dashboard/resident")
    suspend fun getDashboard(): DashboardResponse

    @GET("me/room")
    suspend fun getMyRoom(): RoomResponse

    @GET("notifications")
    suspend fun getNotifications(): List<NotificationResponse>

    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): retrofit2.Response<Unit>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): retrofit2.Response<Unit>

    @GET("notices")
    suspend fun getNotices(): List<NoticeResponse>

    /** Caretaker/owner: broadcast a notice to the PG. */
    @POST("notices")
    suspend fun createNotice(
        @Body body: CreateNoticeRequest,
    ): NoticeResponse

    @POST("complaints")
    suspend fun raiseComplaint(
        @Query("description") description: String,
        @Query("priority") priority: String,
        @Query("mediaUrl") mediaUrl: String?,
    ): ComplaintResponse

    @GET("complaints")
    suspend fun getComplaints(): List<ComplaintResponse>

    /** Caretaker/owner: complaints across the PG(s) the signed-in user manages. */
    @GET("complaints/pg")
    suspend fun getManagedComplaints(): List<ComplaintResponse>

    /** Caretaker: assign the priority and/or advance the status of a resident complaint. */
    @PATCH("complaints/{complaintId}/manage")
    suspend fun manageComplaint(
        @Path("complaintId") complaintId: String,
        @Query("priority") priority: String? = null,
        @Query("status") status: String? = null,
    ): ComplaintResponse

    @GET("complaints/{complaintId}")
    suspend fun getComplaintDetail(@Path("complaintId") complaintId: String): ComplaintDetailResponse

    @POST("complaints/{complaintId}/read")
    suspend fun markComplaintRead(@Path("complaintId") complaintId: String): retrofit2.Response<Unit>

    @POST("complaints/{complaintId}/comments")
    suspend fun addComment(
        @Path("complaintId") complaintId: String,
        @Query("comment") comment: String,
    ): ComplaintCommentResponse

    @POST("ai/categorize")
    suspend fun categorize(@Query("description") description: String): CategorizeResponse

    @POST("media/sign")
    suspend fun getMediaSign(): MediaSignResponse

    @GET("bills")
    suspend fun getBills(): List<BillResponse>

    @GET("payments/me")
    suspend fun getPayments(): List<PaymentHistoryResponse>

    @POST("payments/order")
    suspend fun createPaymentOrder(@Query("billId") billId: String): Map<String, Any>

    @POST("payments/verify")
    suspend fun verifyPayment(
        @Query("paymentId") paymentId: String,
        @Query("razorpayPaymentId") razorpayPaymentId: String,
    ): Map<String, Any>

    @POST("feedback")
    suspend fun submitFeedback(
        @Query("kind") kind: String,
        @Query("rating") rating: Int,
        @Query("message") message: String?,
    ): FeedbackResponse

    @GET("feedback/my")
    suspend fun getMyFeedback(): List<FeedbackResponse>

    @GET("pgs/{pgId}/rooms")
    suspend fun getRooms(@Path("pgId") pgId: String): List<RoomDto>

    @GET("pgs/{pgId}/allocations")
    suspend fun getAllocations(@Path("pgId") pgId: String): List<AllocationDto>

    @GET("pgs/{pgId}/payments")
    suspend fun getPgPayments(@Path("pgId") pgId: String): List<PgPaymentDto>
}
