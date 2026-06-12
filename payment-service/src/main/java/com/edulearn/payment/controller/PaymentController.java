package com.edulearn.payment.controller;

import com.edulearn.payment.dto.PaymentRequest;
import com.edulearn.payment.dto.SubscriptionRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import com.edulearn.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // POST /api/payments/process — studentId and email from JWT
    @PostMapping("/process")
    public ResponseEntity<Payment> processPayment(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(paymentService.processPayment(request, email, studentId));
    }

    // GET /api/payments/student/{studentId} — own records only
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Payment>> getByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(paymentService.getPaymentsByStudent(studentId, callerUserId));
    }

    // GET /api/payments/course/{courseId} — Instructor/Admin only (enforced in SecurityConfig)
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Payment>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(paymentService.getPaymentsByCourse(courseId));
    }

    // PUT /api/payments/{paymentId}/refund — own payment only
    @PutMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> refundPayment(
            @PathVariable Long paymentId,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId, email));
    }

    // GET /api/payments/revenue — Admin only (enforced in SecurityConfig)
    @GetMapping("/revenue")
    public ResponseEntity<Double> getTotalRevenue() {
        return ResponseEntity.ok(paymentService.getTotalRevenue());
    }

    // POST /api/payments/subscribe — studentId and email from JWT
    @PostMapping("/subscribe")
    public ResponseEntity<Subscription> subscribe(
            @Valid @RequestBody SubscriptionRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(paymentService.subscribe(request, email, studentId));
    }

    // PUT /api/payments/subscriptions/{subscriptionId}/cancel — own subscription only
    @PutMapping("/subscriptions/{subscriptionId}/cancel")
    public ResponseEntity<String> cancelSubscription(
            @PathVariable Long subscriptionId,
            @AuthenticationPrincipal String email) {
        paymentService.cancelSubscription(subscriptionId, email);
        return ResponseEntity.ok("Subscription cancelled successfully!");
    }

    // GET /api/payments/subscriptions/student/{studentId} — own subscription only
    @GetMapping("/subscriptions/student/{studentId}")
    public ResponseEntity<Subscription> getSubscription(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(paymentService.getSubscriptionByStudent(studentId, callerUserId));
    }

    // GET /api/payments/subscriptions/active/{studentId} — own status only
    @GetMapping("/subscriptions/active/{studentId}")
    public ResponseEntity<Boolean> isActive(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(paymentService.isSubscriptionActive(studentId, callerUserId));
    }

    // GET /api/payments/subscriptions/all — Admin only (enforced in SecurityConfig)
    @GetMapping("/subscriptions/all")
    public ResponseEntity<List<Subscription>> getAllActive() {
        return ResponseEntity.ok(paymentService.getAllActiveSubscriptions());
    }
}