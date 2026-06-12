package com.edulearn.enrollment.service;

import com.edulearn.enrollment.client.CourseClient;
import com.edulearn.enrollment.dto.EnrollmentRequest;
import com.edulearn.enrollment.entity.Enrollment;
import com.edulearn.enrollment.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseClient courseClient;

    @Override
    public Enrollment enroll(EnrollmentRequest request, String studentEmail, Long studentId) {
        courseClient.verifyCourseExists(request.getCourseId());

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, request.getCourseId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Student already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(request.getCourseId());
        enrollment.setStudentEmail(studentEmail);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public void unenroll(Long enrollmentId, String studentEmail) {
        Enrollment enrollment = getEnrollmentAndVerifyOwner(enrollmentId, studentEmail);
        enrollment.setStatus("Cancelled");
        enrollmentRepository.save(enrollment);
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(Long studentId, Long callerUserId) {
        // Students can only view their own enrollments
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own enrollments");
        }
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourse(Long courseId, String callerEmail) {
        // Verify the caller owns the course before exposing student data
        courseClient.verifyCourseOwnership(courseId, callerEmail);
        return enrollmentRepository.findByCourseId(courseId);
    }

    @Override
    public void updateProgress(Long enrollmentId, Integer progressPercent, String studentEmail) {
        if (progressPercent < 0 || progressPercent > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Progress must be between 0 and 100");
        }
        Enrollment enrollment = getEnrollmentAndVerifyOwner(enrollmentId, studentEmail);
        enrollment.setProgressPercent(progressPercent);

        if (progressPercent >= 100) {
            enrollment.setStatus("Completed");
            enrollment.setCompletedAt(LocalDate.now());
        }
        enrollmentRepository.save(enrollment);
    }

    @Override
    public void markComplete(Long enrollmentId, String studentEmail) {
        Enrollment enrollment = getEnrollmentAndVerifyOwner(enrollmentId, studentEmail);
        enrollment.setStatus("Completed");
        enrollment.setProgressPercent(100);
        enrollment.setCompletedAt(LocalDate.now());
        enrollmentRepository.save(enrollment);
    }

    @Override
    public boolean isEnrolled(Long callerUserId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(callerUserId, courseId);
    }

    @Override
    public void issueCertificate(Long enrollmentId, String studentEmail) {
        Enrollment enrollment = getEnrollmentAndVerifyOwner(enrollmentId, studentEmail);

        if (!enrollment.getStatus().equals("Completed")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Course must be completed before a certificate can be issued");
        }
        if (enrollment.getCertificateIssued()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Certificate already issued for this enrollment");
        }
        enrollment.setCertificateIssued(true);
        enrollmentRepository.save(enrollment);
    }

    @Override
    public long getEnrollmentCount(Long courseId) {
        return enrollmentRepository.countByCourseId(courseId);
    }

    private Enrollment getEnrollmentAndVerifyOwner(Long enrollmentId, String studentEmail) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Enrollment not found"));

        if (!enrollment.getStudentEmail().equals(studentEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have permission to modify this enrollment");
        }
        return enrollment;
    }
}