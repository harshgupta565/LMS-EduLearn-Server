package com.edulearn.assessment.service;

import com.edulearn.assessment.dto.AttemptRequest;
import com.edulearn.assessment.dto.QuestionRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizRequest;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;

import java.util.List;

public interface AssessmentService {

    Quiz createQuiz(QuizRequest request, String instructorEmail);

    Question addQuestion(QuestionRequest request, String instructorEmail);

    Attempt startAttempt(Long quizId, String studentEmail, Long studentId);

    Attempt submitAttempt(AttemptRequest request, String studentEmail, Long studentId);

    List<Quiz> getQuizzesByCourse(Long courseId);

    List<QuestionResponse> getQuestionsByQuiz(Long quizId, String role);

    List<Attempt> getAttemptsByStudent(Long studentId, Long callerUserId);

    List<Attempt> getAttemptsByQuiz(Long quizId);

    Quiz updateQuiz(Long quizId, QuizRequest request, String instructorEmail);

    void deleteQuiz(Long quizId, String instructorEmail);

    void publishQuiz(Long quizId, String instructorEmail);

    long getAttemptCount(Long callerUserId, Long quizId);

    void verifyQuizOwnership(Long quizId, String instructorEmail);
}