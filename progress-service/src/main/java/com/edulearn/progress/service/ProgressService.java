package com.edulearn.progress.service;

import com.edulearn.progress.dto.CertificateResponse;
import com.edulearn.progress.dto.ProgressRequest;
import com.edulearn.progress.entity.Certificate;
import com.edulearn.progress.entity.Progress;

import java.util.List;
import java.util.Optional;

public interface ProgressService {

    Progress trackProgress(ProgressRequest request, String studentEmail, Long studentId);

    Progress markLessonComplete(Long lessonId, String studentEmail, Long studentId);

    int getCourseProgress(Long studentId, Long courseId, int totalLessons, Long callerUserId);

    Optional<Progress> getLessonProgress(Long lessonId, Long callerUserId);

    Certificate issueCertificate(Long courseId, String studentEmail, Long studentId,
                                 String courseName, String instructorName);

    CertificateResponse getCertificate(Long courseId, Long callerUserId);

    Certificate verifyCertificate(String verificationCode);

    List<Progress> getAllProgressByStudent(Long studentId, Long callerUserId);

    List<Certificate> getCertificatesByStudent(Long studentId, Long callerUserId);
}