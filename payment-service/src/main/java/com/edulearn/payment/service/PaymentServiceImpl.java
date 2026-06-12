package com.edulearn.payment.service;

import com.edulearn.payment.dto.PaymentRequest;
import com.edulearn.payment.dto.SubscriptionRequest;
import com.edulearn.payment.entity.Payment;
import com.edulearn.payment.entity.Subscription;
import com.edulearn.payment.repository.PaymentRepository;
import com.edulearn.payment.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Override
    public Payment processPayment(PaymentRequest request, String studentEmail, Long studentId) {
        Payment payment = new Payment();
        payment.setStudentId(studentId);
        payment.setStudentEmail(studentEmail);
        payment.setCourseId(request.getCourseId());
        payment.setAmount(request.getAmount());
        payment.setMode(request.getMode());
        payment.setCurrency(request.getCurrency() != null ? request.getCurrency() : "INR");
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.setStatus("Success");
        return paymentRepository.save(payment);
    }

    @Override
    public List<Payment> getPaymentsByStudent(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own payment history");
        }
        return paymentRepository.findByStudentId(studentId);
    }

    @Override
    public List<Payment> getPaymentsByCourse(Long courseId) {
        return paymentRepository.findByCourseId(courseId);
    }

    @Override
    public Payment refundPayment(Long paymentId, String callerEmail) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Payment not found"));

        if (!payment.getStudentEmail().equals(callerEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only refund your own payments");
        }
        if (payment.getStatus().equals("Refunded")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Payment has already been refunded");
        }

        payment.setStatus("Refunded");
        return paymentRepository.save(payment);
    }

    @Override
    public Subscription subscribe(SubscriptionRequest request, String studentEmail, Long studentId) {
        subscriptionRepository
                .findByStudentIdAndStatus(studentId, "Active")
                .ifPresent(s -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "An active subscription already exists");
                });

        Subscription subscription = new Subscription();
        subscription.setStudentId(studentId);
        subscription.setStudentEmail(studentEmail);
        subscription.setPlan(request.getPlan());
        subscription.setAmountPaid(request.getAmountPaid());
        subscription.setAutoRenew(request.getAutoRenew());
        return subscriptionRepository.save(subscription);
    }

    @Override
    public void cancelSubscription(Long subscriptionId, String callerEmail) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Subscription not found"));

        if (!subscription.getStudentEmail().equals(callerEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only cancel your own subscription");
        }

        if (subscription.getStatus().equals("Cancelled")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Subscription is already cancelled");
        }

        subscription.setStatus("Cancelled");
        subscriptionRepository.save(subscription);
    }

    @Override
    public Subscription getSubscriptionByStudent(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own subscription");
        }
        return subscriptionRepository.findByStudentIdAndStatus(studentId, "Active")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No active subscription found"));
    }

    @Override
    public boolean isSubscriptionActive(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only check your own subscription status");
        }
        return subscriptionRepository.findByStudentIdAndStatus(studentId, "Active").isPresent();
    }

    @Override
    public Double getTotalRevenue() {
        Double revenue = paymentRepository.getTotalRevenue();
        return revenue != null ? revenue : 0.0;
    }

    @Override
    public List<Subscription> getAllActiveSubscriptions() {
        return subscriptionRepository.findByStatus("Active");
    }
}