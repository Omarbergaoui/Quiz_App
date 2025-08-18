package com.InternshipProject.QuizApp.Reponse;

import com.InternshipProject.QuizApp.Question.QuestionEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "app_quiz_question_reponse")
public class ReponseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private QuestionEntity question;

    @Column(nullable = false)
    private String texte;

    @Column(nullable = false)
    private Boolean isCorrect;
}

