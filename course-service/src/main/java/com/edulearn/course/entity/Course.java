package com.edulearn.course.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private String category;

    private String level; // Beginner, Intermediate, Advanced

    private Double price;

    private Long instructorId;

    // Stored at creation time from the JWT — used for ownership checks
    @Column(nullable = false)
    private String instructorEmail;

    private String thumbnailUrl;

    private Integer totalDuration; // minutes mein

    private Boolean isPublished = false;

    private String language;

    private LocalDate createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDate.now();
    }
}