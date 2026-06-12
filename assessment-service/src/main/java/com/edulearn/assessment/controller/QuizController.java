package com.edulearn.assessment.controller;

import com.edulearn.assessment.dto.QuestionRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizRequest;
import com.edulearn.assessment.entity.Quiz;
import com.edulearn.assessment.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    @Autowired
    private AssessmentService assessmentService;

    // POST /api/quizzes — instructor must own the course
    @PostMapping
    public ResponseEntity<Quiz> createQuiz(
            @Valid @RequestBody QuizRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(assessmentService.createQuiz(request, email));
    }

    // POST /api/quizzes/questions — instructor must own the quiz
    @PostMapping("/questions")
    public ResponseEntity<com.edulearn.assessment.entity.Question> addQuestion(
            @Valid @RequestBody QuestionRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(assessmentService.addQuestion(request, email));
    }

    // GET /api/quizzes/course/{courseId} — any authenticated user
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Quiz>> getQuizzesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(assessmentService.getQuizzesByCourse(courseId));
    }

    // GET /api/quizzes/{quizId}/questions — correctAnswer stripped for students
    @GetMapping("/{quizId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestions(
            @PathVariable Long quizId,
            Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
        return ResponseEntity.ok(assessmentService.getQuestionsByQuiz(quizId, role));
    }

    // PUT /api/quizzes/{quizId} — only quiz owner
    @PutMapping("/{quizId}")
    public ResponseEntity<Quiz> updateQuiz(
            @PathVariable Long quizId,
            @Valid @RequestBody QuizRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(assessmentService.updateQuiz(quizId, request, email));
    }

    // PUT /api/quizzes/{quizId}/publish — only quiz owner, must have questions
    @PutMapping("/{quizId}/publish")
    public ResponseEntity<String> publishQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal String email) {
        assessmentService.publishQuiz(quizId, email);
        return ResponseEntity.ok("Quiz published successfully!");
    }

    // DELETE /api/quizzes/{quizId} — only quiz owner, cascades to questions
    @DeleteMapping("/{quizId}")
    public ResponseEntity<String> deleteQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal String email) {
        assessmentService.deleteQuiz(quizId, email);
        return ResponseEntity.ok("Quiz deleted successfully!");
    }
}