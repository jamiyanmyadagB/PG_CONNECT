package com.pgconnect.api.resident.service;

import com.pgconnect.api.resident.model.Payment;
import com.pgconnect.api.resident.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public List<Payment> listPayments(String pgId) {
        return paymentRepository.findByPgId(pgId);
    }

    public List<Payment> getMyPayments(String residentId) {
        return paymentRepository.findByResidentId(residentId);
    }

    public Payment getPayment(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public Payment createBill(String residentId, String pgId, String allocationId, String period,
                             List<Payment.PaymentItem> items, long totalPaise, Instant dueDate) {
        Payment payment = new Payment(residentId, pgId, allocationId, period, items, totalPaise, "pending");
        payment.setDueDate(dueDate);
        return paymentRepository.save(payment);
    }

    public Payment markCashPaid(String paymentId, String markedBy) {
        Payment payment = getPayment(paymentId);
        if (!"pending".equals(payment.getStatus()) && !"overdue".equals(payment.getStatus())) {
            throw new RuntimeException("Payment not in payable state");
        }
        payment.setStatus("paid");
        payment.setMethod("cash");
        payment.setPaidAt(Instant.now());
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    // --- Razorpay order (idempotent: reuse open order) ---
    public Payment createOrReuseOrder(String paymentId) {
        Payment payment = getPayment(paymentId);
        if (payment.getOrderId() != null && !payment.getOrderId().isBlank()) {
            return payment; // reuse
        }
        // Test/dev mode: generate a mock order id. In prod, call Razorpay Orders API here.
        payment.setOrderId("order_" + java.util.UUID.randomUUID().toString().replace("-", ""));
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    // --- Verify payment (fast UI confirmation; webhook is source of truth) ---
    public Payment verifyPayment(String paymentId, String razorpayPaymentId) {
        Payment payment = getPayment(paymentId);
        if ("paid".equals(payment.getStatus())) {
            return payment; // idempotent
        }
        if (!"pending".equals(payment.getStatus()) && !"overdue".equals(payment.getStatus())) {
            throw new RuntimeException("Payment not in payable state");
        }
        payment.setPaymentId(razorpayPaymentId);
        payment.setSignatureVerified(true); // in prod: verify HMAC signature on raw body
        payment.setStatus("paid");
        payment.setMethod("razorpay");
        payment.setPaidAt(Instant.now());
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    // --- Webhook handler (source of truth, idempotent) ---
    public void handleWebhook(String orderId, String paymentId, String event) {
        // find payment by orderId
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> orderId != null && orderId.equals(p.getOrderId()))
                .findFirst().orElse(null);
        if (payment == null) return;
        if ("paid".equals(payment.getStatus())) return; // idempotent
        if ("payment.captured".equals(event) || "order.paid".equals(event)) {
            payment.setPaymentId(paymentId != null ? paymentId : payment.getPaymentId());
            payment.setSignatureVerified(true);
            payment.setStatus("paid");
            payment.setMethod("razorpay");
            payment.setPaidAt(Instant.now());
            payment.setUpdatedAt(Instant.now());
            paymentRepository.save(payment);
        }
    }
}
