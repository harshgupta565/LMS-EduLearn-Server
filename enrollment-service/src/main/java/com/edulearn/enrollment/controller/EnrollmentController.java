package com.edulearn.enrollment.controller;

import com.edulearn.enrollment.dto.EnrollmentRequest;
import com.edulearn.enrollment.entity.Enrollment;
import com.edulearn.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<Enrollment> enroll(
            @Valid @RequestBody EnrollmentRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(enrollmentService.enroll(request, email, studentId));
    }

    @PutMapping("/{enrollmentId}/unenroll")
    public ResponseEntity<String> unenroll(
            @PathVariable Long enrollmentId,
            @AuthenticationPrincipal String email) {
        enrollmentService.unenroll(enrollmentId, email);
        return ResponseEntity.ok("Unenrolled successfully!");
    }

    // Students can only view their own — enforced in service layer
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Enrollment>> getByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(studentId, callerUserId));
    }

    // Instructor/Admin only — enforced in SecurityConfig + service verifies course ownership
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Enrollment>> getByCourse(
            @PathVariable Long courseId,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByCourse(courseId, email));
    }

    @PutMapping("/{enrollmentId}/progress")
    public ResponseEntity<String> updateProgress(
            @PathVariable Long enrollmentId,
            @RequestParam Integer progressPercent,
            @AuthenticationPrincipal String email) {
        enrollmentService.updateProgress(enrollmentId, progressPercent, email);
        return ResponseEntity.ok("Progress updated to " + progressPercent + "%");
    }

    @PutMapping("/{enrollmentId}/complete")
    public ResponseEntity<String> markComplete(
            @PathVariable Long enrollmentId,
            @AuthenticationPrincipal String email) {
        enrollmentService.markComplete(enrollmentId, email);
        return ResponseEntity.ok("Course marked as completed!");
    }

    // Uses caller's JWT userId — studentId param cannot be spoofed
    @GetMapping("/check")
    public ResponseEntity<Boolean> isEnrolled(
            @RequestParam Long courseId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(enrollmentService.isEnrolled(callerUserId, courseId));
    }

    @PostMapping("/{enrollmentId}/certificate")
    public ResponseEntity<String> issueCertificate(
            @PathVariable Long enrollmentId,
            @AuthenticationPrincipal String email) {
        enrollmentService.issueCertificate(enrollmentId, email);
        return ResponseEntity.ok("Certificate issued successfully!");
    }

    @GetMapping("/course/{courseId}/count")
    public ResponseEntity<Long> getEnrollmentCount(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentCount(courseId));
    }
}