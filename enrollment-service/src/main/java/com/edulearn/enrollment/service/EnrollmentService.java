package com.edulearn.enrollment.service;

import com.edulearn.enrollment.dto.EnrollmentRequest;
import com.edulearn.enrollment.entity.Enrollment;

import java.util.List;

public interface EnrollmentService {

    Enrollment enroll(EnrollmentRequest request, String studentEmail, Long studentId);

    void unenroll(Long enrollmentId, String studentEmail);

    List<Enrollment> getEnrollmentsByStudent(Long studentId, Long callerUserId);

    List<Enrollment> getEnrollmentsByCourse(Long courseId, String callerEmail);

    void updateProgress(Long enrollmentId, Integer progressPercent, String studentEmail);

    void markComplete(Long enrollmentId, String studentEmail);

    boolean isEnrolled(Long callerUserId, Long courseId);

    void issueCertificate(Long enrollmentId, String studentEmail);

    long getEnrollmentCount(Long courseId);
}