package com.edulearn.progress.service;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressRequest;
import com.edulearn.progress.entity.Certificate;
import com.edulearn.progress.entity.Progress;
import com.edulearn.progress.repository.CertificateRepository;
import com.edulearn.progress.repository.ProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProgressServiceImpl implements ProgressService {

    @Autowired
    private ProgressRepository progressRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Override
    public Progress trackProgress(ProgressRequest request, String studentEmail, Long studentId) {
        Optional<Progress> existing = progressRepository
                .findByStudentIdAndLessonId(studentId, request.getLessonId());

        Progress progress;
        if (existing.isPresent()) {
            progress = existing.get();
            progress.setWatchedSeconds(request.getWatchedSeconds());
            if (request.getIsCompleted()) {
                progress.setIsCompleted(true);
                progress.setCompletedAt(LocalDateTime.now());
            }
        } else {
            progress = new Progress();
            progress.setStudentId(studentId);
            progress.setStudentEmail(studentEmail);
            progress.setCourseId(request.getCourseId());
            progress.setLessonId(request.getLessonId());
            progress.setWatchedSeconds(request.getWatchedSeconds());
            progress.setIsCompleted(request.getIsCompleted());
            if (request.getIsCompleted()) {
                progress.setCompletedAt(LocalDateTime.now());
            }
        }
        return progressRepository.save(progress);
    }

    @Override
    public Progress markLessonComplete(Long lessonId, String studentEmail, Long studentId) {
        Optional<Progress> existing = progressRepository
                .findByStudentIdAndLessonId(studentId, lessonId);

        Progress progress;
        if (existing.isPresent()) {
            progress = existing.get();
        } else {
            progress = new Progress();
            progress.setStudentId(studentId);
            progress.setStudentEmail(studentEmail);
            progress.setLessonId(lessonId);
        }
        progress.setIsCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        return progressRepository.save(progress);
    }

    @Override
    public int getCourseProgress(Long studentId, Long courseId,
                                 int totalLessons, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own progress");
        }
        if (totalLessons == 0) return 0;
        long completed = progressRepository
                .countCompletedByStudentIdAndCourseId(studentId, courseId);
        return (int) ((completed * 100) / totalLessons);
    }

    @Override
    public Optional<Progress> getLessonProgress(Long lessonId, Long callerUserId) {
        return progressRepository.findByStudentIdAndLessonId(callerUserId, lessonId);
    }

    @Override
    public Certificate issueCertificate(Long courseId, String studentEmail,
                                        Long studentId, String courseName,
                                        String instructorName) {
        // Idempotent — return existing certificate if already issued
        if (certificateRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            return certificateRepository
                    .findByStudentIdAndCourseId(studentId, courseId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Certificate not found"));
        }

        Certificate certificate = new Certificate();
        certificate.setStudentId(studentId);
        certificate.setStudentEmail(studentEmail);
        certificate.setCourseId(courseId);
        // studentName derived from email — no client-supplied name trusted
        certificate.setStudentName(studentEmail);
        certificate.setCourseName(courseName);
        certificate.setInstructorName(instructorName);
        certificate.setCertificateUrl("/certificates/" + studentId + "/" + courseId);
        return certificateRepository.save(certificate);
    }

    @Override
    public CertificateResponse getCertificate(Long courseId, Long callerUserId) {
        Certificate cert = certificateRepository
                .findByStudentIdAndCourseId(callerUserId, courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Certificate not found"));

        return new CertificateResponse(
                cert.getCertificateId(),
                cert.getStudentId(),
                cert.getCourseId(),
                cert.getStudentName(),
                cert.getCourseName(),
                cert.getInstructorName(),
                cert.getIssuedAt(),
                cert.getVerificationCode(),
                cert.getCertificateUrl()
        );
    }

    @Override
    public Certificate verifyCertificate(String verificationCode) {
        return certificateRepository
                .findByVerificationCode(verificationCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Invalid verification code"));
    }

    @Override
    public List<Progress> getAllProgressByStudent(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own progress");
        }
        return progressRepository.findByStudentId(studentId);
    }

    @Override
    public List<Certificate> getCertificatesByStudent(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own certificates");
        }
        return certificateRepository.findByStudentId(studentId);
    }
}