package com.edulearn.lesson.controller;

import com.edulearn.lesson.dto.LessonRequest;
import com.edulearn.lesson.dto.ResourceRequest;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;
import com.edulearn.lesson.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @PostMapping
    public ResponseEntity<Lesson> addLesson(
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(lessonService.addLesson(request, email));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Lesson>> getLessonsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(lessonService.getLessonsByCourse(courseId));
    }

    @GetMapping("/{lessonId}")
    public ResponseEntity<Lesson> getLessonById(
            @PathVariable Long lessonId) {
        return ResponseEntity.ok(lessonService.getLessonById(lessonId));
    }

    @PutMapping("/{lessonId}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable Long lessonId,
            @Valid @RequestBody LessonRequest request,
            @AuthenticationPrincipal String email) {
        lessonService.verifyOwnership(lessonId, email);
        return ResponseEntity.ok(lessonService.updateLesson(lessonId, request));
    }

    @DeleteMapping("/{lessonId}")
    public ResponseEntity<String> deleteLesson(
            @PathVariable Long lessonId,
            @AuthenticationPrincipal String email) {
        lessonService.verifyOwnership(lessonId, email);
        lessonService.deleteLesson(lessonId);
        return ResponseEntity.ok("Lesson deleted successfully!");
    }

    @GetMapping("/course/{courseId}/preview")
    public ResponseEntity<List<Lesson>> getPreviewLessons(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(lessonService.getPreviewLessons(courseId));
    }

    @GetMapping("/course/{courseId}/count")
    public ResponseEntity<Long> countLessons(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(lessonService.countLessons(courseId));
    }

    // Ownership check is inside addResource — caller must own the parent lesson
    @PostMapping("/resources")
    public ResponseEntity<Resource> addResource(
            @Valid @RequestBody ResourceRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(lessonService.addResource(request, email));
    }

    @GetMapping("/{lessonId}/resources")
    public ResponseEntity<List<Resource>> getResources(
            @PathVariable Long lessonId) {
        return ResponseEntity.ok(lessonService.getResourcesByLesson(lessonId));
    }

    // Ownership check is inside removeResource — caller must own the parent lesson
    @DeleteMapping("/resources/{resourceId}")
    public ResponseEntity<String> removeResource(
            @PathVariable Long resourceId,
            @AuthenticationPrincipal String email) {
        lessonService.removeResource(resourceId, email);
        return ResponseEntity.ok("Resource removed successfully!");
    }
}