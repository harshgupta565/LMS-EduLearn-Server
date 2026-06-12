package com.edulearn.enrollment.client;

import com.edulearn.enrollment.dto.CourseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CourseClient {

    @Autowired
    private WebClient courseWebClient;

    /**
     * Verifies the course exists in course-service.
     * Throws 404 if not found, 503 if course-service is unreachable.
     */
    public void verifyCourseExists(Long courseId) {
        try {
            courseWebClient.get()
                    .uri("/api/courses/{courseId}", courseId)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Course not found with id: " + courseId);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reach course-service. Please try again later.");
        }
    }

    /**
     * Fetches the course and verifies the caller is the owner.
     * Throws 404 if not found, 403 if caller doesn't own it, 503 if unreachable.
     */
    public void verifyCourseOwnership(Long courseId, String instructorEmail) {
        CourseResponse course;

        try {
            course = courseWebClient.get()
                    .uri("/api/courses/{courseId}", courseId)
                    .retrieve()
                    .bodyToMono(CourseResponse.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Course not found with id: " + courseId);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reach course-service. Please try again later.");
        }

        if (course == null || course.getInstructorEmail() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Course not found with id: " + courseId);
        }

        if (!course.getInstructorEmail().equals(instructorEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not own this course");
        }
    }
}