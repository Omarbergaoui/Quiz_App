package com.InternshipProject.QuizApp.Quiz;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "app_quiz")
public class QuizEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String titre;

    private String description;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private int tempsParQuestion;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
