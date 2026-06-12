package com.edulearn.assessment.dto;

import com.edulearn.assessment.entity.Question;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class QuestionResponse {

    private Long questionId;
    private Long quizId;
    private String text;
    private String type;
    private List<String> options;
    private Integer marks;
    private Integer orderIndex;
    private String correctAnswer; // null for students, populated for instructors/admins

    public static QuestionResponse from(Question question) {
        QuestionResponse dto = new QuestionResponse();
        dto.setQuestionId(question.getQuestionId());
        dto.setQuizId(question.getQuizId());
        dto.setText(question.getText());
        dto.setType(question.getType());
        dto.setOptions(question.getOptions());
        dto.setMarks(question.getMarks());
        dto.setOrderIndex(question.getOrderIndex());
        // correctAnswer deliberately not set here — caller sets it if role permits
        return dto;
    }
}