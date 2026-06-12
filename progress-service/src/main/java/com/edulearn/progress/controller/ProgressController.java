package com.edulearn.progress.controller;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressRequest;
import com.edulearn.progress.entity.Certificate;
import com.edulearn.progress.entity.Progress;
import com.edulearn.progress.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    // POST /api/progress/track — studentId and email from JWT
    @PostMapping("/track")
    public ResponseEntity<Progress> trackProgress(
            @Valid @RequestBody ProgressRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(progressService.trackProgress(request, email, studentId));
    }

    // PUT /api/progress/complete — studentId from JWT, lessonId from param
    @PutMapping("/complete")
    public ResponseEntity<Progress> markComplete(
            @RequestParam Long lessonId,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(progressService.markLessonComplete(lessonId, email, studentId));
    }

    // GET /api/progress/course — studentId from JWT, spoofing check in service
    @GetMapping("/course")
    public ResponseEntity<Integer> getCourseProgress(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam int totalLessons,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(
                progressService.getCourseProgress(studentId, courseId, totalLessons, callerUserId));
    }

    // GET /api/progress/lesson — always returns caller's own progress for that lesson
    @GetMapping("/lesson")
    public ResponseEntity<Optional<Progress>> getLessonProgress(
            @RequestParam Long lessonId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(progressService.getLessonProgress(lessonId, callerUserId));
    }

    // GET /api/progress/student/{studentId} — spoofing check in service
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Progress>> getAllProgress(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(progressService.getAllProgressByStudent(studentId, callerUserId));
    }

    // POST /api/progress/certificates/issue — studentId/email from JWT
    // courseName and instructorName still accepted from client (no service to verify against)
    @PostMapping("/certificates/issue")
    public ResponseEntity<Certificate> issueCertificate(
            @RequestParam Long courseId,
            @RequestParam String courseName,
            @RequestParam String instructorName,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(
                progressService.issueCertificate(
                        courseId, email, studentId, courseName, instructorName));
    }

    // GET /api/progress/certificates — caller's own certificate for a course
    @GetMapping("/certificates")
    public ResponseEntity<CertificateResponse> getCertificate(
            @RequestParam Long courseId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(progressService.getCertificate(courseId, callerUserId));
    }

    // GET /api/progress/certificates/verify/{code} — public, no auth needed
    @GetMapping("/certificates/verify/{code}")
    public ResponseEntity<Certificate> verifyCertificate(
            @PathVariable String code) {
        return ResponseEntity.ok(progressService.verifyCertificate(code));
    }

    // GET /api/progress/certificates/student/{studentId} — spoofing check in service
    @GetMapping("/certificates/student/{studentId}")
    public ResponseEntity<List<Certificate>> getCertificatesByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(
                progressService.getCertificatesByStudent(studentId, callerUserId));
    }
}