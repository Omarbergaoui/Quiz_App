package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.User.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "app_quiz_attempt")
public class QuizAttemptEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private QuizEntity quizId;

    private Integer questionActuelleId;

    private LocalDateTime tempsDebutQuestion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuizAttemptStatus statut;

    private int score=0;

    @CreationTimestamp
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}
