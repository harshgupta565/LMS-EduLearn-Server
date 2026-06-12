package com.edulearn.assessment.controller;

import com.edulearn.assessment.dto.AttemptRequest;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attempts")
public class AttemptController {

    @Autowired
    private AssessmentService assessmentService;

    // POST /api/attempts/start — studentId and email from JWT
    @PostMapping("/start")
    public ResponseEntity<Attempt> startAttempt(
            @RequestParam Long quizId,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(assessmentService.startAttempt(quizId, email, studentId));
    }

    // POST /api/attempts/submit — studentId and email from JWT
    @PostMapping("/submit")
    public ResponseEntity<Attempt> submitAttempt(
            @Valid @RequestBody AttemptRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long studentId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(assessmentService.submitAttempt(request, email, studentId));
    }

    // GET /api/attempts/student/{studentId} — students can only view their own
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attempt>> getByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(assessmentService.getAttemptsByStudent(studentId, callerUserId));
    }

    // GET /api/attempts/quiz/{quizId} — Instructor/Admin only (enforced in SecurityConfig)
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<Attempt>> getByQuiz(
            @PathVariable Long quizId) {
        return ResponseEntity.ok(assessmentService.getAttemptsByQuiz(quizId));
    }

    // GET /api/attempts/count — student's own attempt count only
    @GetMapping("/count")
    public ResponseEntity<Long> getAttemptCount(
            @RequestParam Long quizId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(assessmentService.getAttemptCount(callerUserId, quizId));
    }
}