package com.edulearn.assessment.service;

import com.edulearn.assessment.client.CourseClient;
import com.edulearn.assessment.dto.AttemptRequest;
import com.edulearn.assessment.dto.QuestionRequest;
import com.edulearn.assessment.dto.QuestionResponse;
import com.edulearn.assessment.dto.QuizRequest;
import com.edulearn.assessment.entity.Attempt;
import com.edulearn.assessment.entity.Question;
import com.edulearn.assessment.entity.Quiz;
import com.edulearn.assessment.repository.AttemptRepository;
import com.edulearn.assessment.repository.QuestionRepository;
import com.edulearn.assessment.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AssessmentServiceImpl implements AssessmentService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private CourseClient courseClient;

    @Override
    public Quiz createQuiz(QuizRequest request, String instructorEmail) {
        // Verify instructor owns the course before creating a quiz for it
        courseClient.verifyInstructorOwnership(request.getCourseId(), instructorEmail);

        Quiz quiz = new Quiz();
        quiz.setCourseId(request.getCourseId());
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());
        quiz.setPassingScore(request.getPassingScore());
        quiz.setMaxAttempts(request.getMaxAttempts());
        quiz.setIsPublished(false);
        quiz.setInstructorEmail(instructorEmail);
        return quizRepository.save(quiz);
    }

    @Override
    public Question addQuestion(QuestionRequest request, String instructorEmail) {
        // Verify the caller owns the quiz before adding a question
        verifyQuizOwnership(request.getQuizId(), instructorEmail);

        Question question = new Question();
        question.setQuizId(request.getQuizId());
        question.setText(request.getText());
        question.setType(request.getType());
        question.setOptions(request.getOptions());
        question.setCorrectAnswer(request.getCorrectAnswer());
        question.setMarks(request.getMarks());
        question.setOrderIndex(request.getOrderIndex());
        return questionRepository.save(question);
    }

    @Override
    public Attempt startAttempt(Long quizId, String studentEmail, Long studentId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        if (!quiz.getIsPublished()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Quiz is not published yet");
        }

        long attemptCount = attemptRepository.countByStudentIdAndQuizId(studentId, quizId);
        if (quiz.getMaxAttempts() != null && attemptCount >= quiz.getMaxAttempts()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Maximum attempts reached for this quiz");
        }

        Attempt attempt = new Attempt();
        attempt.setQuizId(quizId);
        attempt.setStudentId(studentId);
        attempt.setStudentEmail(studentEmail);
        attempt.setStartedAt(LocalDateTime.now());
        return attemptRepository.save(attempt);
    }

    @Override
    public Attempt submitAttempt(AttemptRequest request, String studentEmail, Long studentId) {
        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        List<Question> questions = questionRepository
                .findByQuizIdOrderByOrderIndex(request.getQuizId());

        int totalMarks = 0;
        int earnedMarks = 0;
        Map<Long, String> answers = request.getAnswers();

        for (Question q : questions) {
            totalMarks += (q.getMarks() != null ? q.getMarks() : 1);
            String studentAnswer = answers != null ? answers.get(q.getQuestionId()) : null;
            if (studentAnswer != null &&
                    studentAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                earnedMarks += (q.getMarks() != null ? q.getMarks() : 1);
            }
        }

        int scorePercent = totalMarks > 0 ? (earnedMarks * 100) / totalMarks : 0;
        boolean passed = scorePercent >= (quiz.getPassingScore() != null ? quiz.getPassingScore() : 50);

        Attempt attempt = new Attempt();
        attempt.setQuizId(request.getQuizId());
        attempt.setStudentId(studentId);
        attempt.setStudentEmail(studentEmail);
        attempt.setAnswers(request.getAnswers());
        attempt.setScore(scorePercent);
        attempt.setPassed(passed);
        attempt.setSubmittedAt(LocalDateTime.now());
        return attemptRepository.save(attempt);
    }

    @Override
    public List<Quiz> getQuizzesByCourse(Long courseId) {
        return quizRepository.findByCourseId(courseId);
    }

    @Override
    public List<QuestionResponse> getQuestionsByQuiz(Long quizId, String role) {
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndex(quizId);

        // Instructors and Admins see full questions including correctAnswer
        if ("Instructor".equals(role) || "Admin".equals(role)) {
            return questions.stream()
                    .map(q -> {
                        QuestionResponse r = QuestionResponse.from(q);
                        r.setCorrectAnswer(q.getCorrectAnswer());
                        return r;
                    })
                    .collect(Collectors.toList());
        }

        // Students get questions without correctAnswer
        return questions.stream()
                .map(QuestionResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<Attempt> getAttemptsByStudent(Long studentId, Long callerUserId) {
        if (!studentId.equals(callerUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own attempts");
        }
        return attemptRepository.findByStudentId(studentId);
    }

    @Override
    public List<Attempt> getAttemptsByQuiz(Long quizId) {
        return attemptRepository.findByQuizId(quizId);
    }

    @Override
    public Quiz updateQuiz(Long quizId, QuizRequest request, String instructorEmail) {
        verifyQuizOwnership(quizId, instructorEmail);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());
        quiz.setPassingScore(request.getPassingScore());
        quiz.setMaxAttempts(request.getMaxAttempts());
        return quizRepository.save(quiz);
    }

    @Override
    public void deleteQuiz(Long quizId, String instructorEmail) {
        verifyQuizOwnership(quizId, instructorEmail);
        questionRepository.deleteByQuizId(quizId);
        quizRepository.deleteById(quizId);
    }

    @Override
    public void publishQuiz(Long quizId, String instructorEmail) {
        verifyQuizOwnership(quizId, instructorEmail);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        if (questionRepository.countByQuizId(quizId) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot publish a quiz with no questions");
        }

        quiz.setIsPublished(true);
        quizRepository.save(quiz);
    }

    @Override
    public long getAttemptCount(Long callerUserId, Long quizId) {
        return attemptRepository.countByStudentIdAndQuizId(callerUserId, quizId);
    }

    @Override
    public void verifyQuizOwnership(Long quizId, String instructorEmail) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));
        if (!quiz.getInstructorEmail().equals(instructorEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have permission to modify this quiz");
        }
    }
}