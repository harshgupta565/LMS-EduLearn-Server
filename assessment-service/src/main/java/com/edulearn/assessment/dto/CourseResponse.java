package com.edulearn.assessment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CourseResponse {

    private Long courseId;
    private String title;
    private String instructorEmail;
}