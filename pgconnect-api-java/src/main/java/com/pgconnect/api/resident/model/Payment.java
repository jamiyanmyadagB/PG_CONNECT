package com.pgconnect.api.resident.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Embeddable;
import jakarta.persistence.OrderColumn;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String residentId;
    private String pgId;
    private String allocationId;
    private String period; // e.g., "2024-01", "January 2024"
    @ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @CollectionTable(name = "payment_items", joinColumns = @JoinColumn(name = "payment_id"))
    @OrderColumn(name = "item_order")
    private List<PaymentItem> items; // type, amountPaise
    private long totalPaise;
    private String status; // pending, paid, overdue
    private String method; // razorpay, cash, etc.
    private String orderId;
    private String paymentId;
    private boolean signatureVerified;
    private Instant dueDate;
    private Instant paidAt;
    private String receiptNumber;
    private Instant createdAt;
    private Instant updatedAt;

    public Payment() {}

    public Payment(String residentId, String pgId, String allocationId, String period,
                   List<PaymentItem> items, long totalPaise, String status) {
        this.residentId = residentId;
        this.pgId = pgId;
        this.allocationId = allocationId;
        this.period = period;
        this.items = items;
        this.totalPaise = totalPaise;
        this.status = status;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getResidentId() { return residentId; }
    public void setResidentId(String residentId) { this.residentId = residentId; }
    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public List<PaymentItem> getItems() { return items; }
    public void setItems(List<PaymentItem> items) { this.items = items; }
    public long getTotalPaise() { return totalPaise; }
    public void setTotalPaise(long totalPaise) { this.totalPaise = totalPaise; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public boolean isSignatureVerified() { return signatureVerified; }
    public void setSignatureVerified(boolean signatureVerified) { this.signatureVerified = signatureVerified; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public Instant getPaidAt() { return paidAt; }
    public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    @Embeddable
    public static class PaymentItem {
        private String type; // rent, electricity, maintenance, deposit, other
        private long amountPaise;

        public PaymentItem() {}

        public PaymentItem(String type, long amountPaise) {
            this.type = type;
            this.amountPaise = amountPaise;
        }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public long getAmountPaise() { return amountPaise; }
        public void setAmountPaise(long amountPaise) { this.amountPaise = amountPaise; }
    }
}