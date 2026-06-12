package com.edulearn.course.controller;

import com.edulearn.course.dto.CourseRequest;
import com.edulearn.course.entity.Course;
import com.edulearn.course.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(courseService.createCourse(request, email));
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<Course> getCourseById(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(courseService.getCourseById(courseId));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Course>> getCoursesByCategory(
            @PathVariable String category) {
        return ResponseEntity.ok(courseService.getCoursesByCategory(category));
    }

    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<Course>> getCoursesByInstructor(
            @PathVariable Long instructorId) {
        return ResponseEntity.ok(courseService.getCoursesByInstructor(instructorId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Course>> searchCourses(
            @RequestParam String keyword) {
        return ResponseEntity.ok(courseService.searchCourses(keyword));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<Course>> getFeaturedCourses() {
        return ResponseEntity.ok(courseService.getFeaturedCourses());
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseRequest request,
            @AuthenticationPrincipal String email) {
        courseService.verifyOwnership(courseId, email);
        return ResponseEntity.ok(courseService.updateCourse(courseId, request));
    }

    @PutMapping("/{courseId}/publish")
    public ResponseEntity<String> publishCourse(
            @PathVariable Long courseId,
            @AuthenticationPrincipal String email) {
        courseService.verifyOwnership(courseId, email);
        courseService.publishCourse(courseId);
        return ResponseEntity.ok("Course published successfully!");
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<String> deleteCourse(
            @PathVariable Long courseId,
            @AuthenticationPrincipal String email) {
        courseService.verifyOwnership(courseId, email);
        courseService.deleteCourse(courseId);
        return ResponseEntity.ok("Course deleted successfully!");
    }
}