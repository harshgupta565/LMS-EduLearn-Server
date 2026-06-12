package com.edulearn.payment.service;

import com.edulearn.payment.dto.PaymentRequest;
import com.edulearn.payment.dto.SubscriptionRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;

import java.util.List;

public interface PaymentService {

    Payment processPayment(PaymentRequest request, String studentEmail, Long studentId);

    List<Payment> getPaymentsByStudent(Long studentId, Long callerUserId);

    List<Payment> getPaymentsByCourse(Long courseId);

    Payment refundPayment(Long paymentId, String callerEmail);

    Subscription subscribe(SubscriptionRequest request, String studentEmail, Long studentId);

    void cancelSubscription(Long subscriptionId, String callerEmail);

    Subscription getSubscriptionByStudent(Long studentId, Long callerUserId);

    boolean isSubscriptionActive(Long studentId, Long callerUserId);

    Double getTotalRevenue();

    List<Subscription> getAllActiveSubscriptions();
}