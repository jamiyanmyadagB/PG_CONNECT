package com.pgconnect.app.resident.domain

import kotlinx.serialization.Serializable

@Serializable
data class PaymentItemResponse(
    val type: String = "",
    val amountPaise: Long = 0,
)

@Serializable
data class BillResponse(
    val id: String = "",
    val period: String = "",
    val totalPaise: Long = 0,
    val items: List<PaymentItemResponse> = emptyList(),
    val status: String = "pending",
    val dueDate: String = "",
    val paidAt: String? = null,
) {
    val rentPaise: Long get() = items.firstOrNull { it.type.equals("rent", true) }?.amountPaise ?: 0L
    val electricityPaise: Long get() = items.firstOrNull { it.type.equals("electricity", true) }?.amountPaise ?: 0L
    val waterPaise: Long get() = items.firstOrNull { it.type.equals("water", true) }?.amountPaise ?: 0L
}

@Serializable
data class PaymentHistoryResponse(
    val id: String = "",
    val billId: String = "",
    val amountPaise: Long = 0,
    val status: String = "",
    val createdAt: String = "",
    val razorpayPaymentId: String? = null,
    val totalPaise: Long = 0,
    val period: String = "",
    val paidAt: String? = null,
    val method: String? = null,
) {
    /** The API returns Payment entities: totalPaise is the real amount, amountPaise is legacy. */
    val effectiveAmountPaise: Long get() = if (totalPaise > 0) totalPaise else amountPaise
    val effectiveDate: String get() = paidAt?.takeIf { it.isNotBlank() } ?: createdAt
}