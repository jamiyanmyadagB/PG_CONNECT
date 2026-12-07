package com.pgconnect.api.resident.controller;

import com.pgconnect.api.auth.service.JwtService;
import com.pgconnect.api.resident.model.Payment;
import com.pgconnect.api.resident.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PaymentController {

    private final JwtService jwtService;
    private final PaymentService paymentService;

    public PaymentController(JwtService jwtService, PaymentService paymentService) {
        this.jwtService = jwtService;
        this.paymentService = paymentService;
    }

    private String extractUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtService.parseAccessToken(token).getSubject();
    }

    @GetMapping("/pgs/{pgId}/payments")
    public ResponseEntity<?> listPayments(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable String pgId) {
        try {
            extractUserId(authHeader);
            return ResponseEntity.ok(paymentService.listPayments(pgId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    @PostMapping("/pgs/{pgId}/payments")
    public ResponseEntity<?> createBill(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable String pgId,
                                       @RequestBody CreateBillRequest req) {
        try {
            extractUserId(authHeader);
            Payment payment = paymentService.createBill(req.residentId(), pgId, req.allocationId(),
                    req.period(), req.items(), req.totalPaise(),
                    req.dueDate() != null ? Instant.parse(req.dueDate()) : null);
            return ResponseEntity.status(HttpStatus.CREATED).body(payment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @GetMapping("/bills")
    public ResponseEntity<?> myBills(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            return ResponseEntity.ok(paymentService.getMyPayments(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    @GetMapping("/payments/me")
    public ResponseEntity<?> myPayments(@RequestHeader("Authorization") String authHeader) {
        try {
            String userId = extractUserId(authHeader);
            // pgId derived from user? For simplicity, accept via query param not in spec; use user's pgId lookup skipped
            return ResponseEntity.ok(paymentService.getMyPayments(userId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", Map.of("code", "UNAUTHORIZED", "message", e.getMessage())));
        }
    }

    @GetMapping("/payments/{paymentId}")
    public ResponseEntity<?> getPayment(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable String paymentId) {
        try {
            extractUserId(authHeader);
            return ResponseEntity.ok(paymentService.getPayment(paymentId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", Map.of("code", "NOT_FOUND", "message", e.getMessage())));
        }
    }

    @PostMapping("/payments/order")
    public ResponseEntity<?> createOrder(@RequestHeader("Authorization") String authHeader,
                                         @RequestParam String billId) {
        try {
            extractUserId(authHeader);
            Payment payment = paymentService.createOrReuseOrder(billId);
            return ResponseEntity.ok(Map.of(
                    "orderId", payment.getOrderId(),
                    "amountPaise", payment.getTotalPaise(),
                    "currency", "INR",
                    "paymentId", payment.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @PostMapping("/payments/verify")
    public ResponseEntity<?> verifyPayment(@RequestHeader("Authorization") String authHeader,
                                           @RequestParam String paymentId,
                                           @RequestParam String razorpayPaymentId) {
        try {
            extractUserId(authHeader);
            Payment payment = paymentService.verifyPayment(paymentId, razorpayPaymentId);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @PostMapping("/webhooks/razorpay")
    public ResponseEntity<?> razorpayWebhook(@RequestBody(required = false) Map<String, Object> body) {
        try {
            // In prod: verify X-Razorpay-Signature on raw body with webhook secret (constant-time).
            String event = body != null ? String.valueOf(body.getOrDefault("event", "")) : "";
            String orderId = null;
            String paymentId = null;
            if (body != null && body.get("payload") instanceof Map) {
                Map<?, ?> payload = (Map<?, ?>) body.get("payload");
                if (payload.get("payment") instanceof Map) {
                    Map<?, ?> p = (Map<?, ?>) payload.get("payment");
                    if (p.get("entity") instanceof Map) {
                        Map<?, ?> e = (Map<?, ?>) p.get("entity");
                        Object oid = e.get("order_id");
                        Object pid = e.get("id");
                        orderId = oid == null ? null : String.valueOf(oid);
                        paymentId = pid == null ? null : String.valueOf(pid);
                    }
                }
            }
            paymentService.handleWebhook(orderId, paymentId, event);
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    @PostMapping("/payments/{paymentId}/cash")
    public ResponseEntity<?> markCashPaid(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable String paymentId) {
        try {
            String userId = extractUserId(authHeader);
            Payment payment = paymentService.markCashPaid(paymentId, userId);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", Map.of("code", "BAD_REQUEST", "message", e.getMessage())));
        }
    }

    public record CreateBillRequest(String residentId, String allocationId, String period,
                                   List<Payment.PaymentItem> items, long totalPaise, String dueDate) {}
}
