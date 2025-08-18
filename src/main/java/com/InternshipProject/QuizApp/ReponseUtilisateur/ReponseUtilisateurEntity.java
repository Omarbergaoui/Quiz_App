package com.InternshipProject.QuizApp.ReponseUtilisateur;

import com.InternshipProject.QuizApp.QuizAttempt.QuizAttemptEntity;
import com.InternshipProject.QuizApp.Question.QuestionEntity;
import com.InternshipProject.QuizApp.Reponse.ReponseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "app_reponse_utilisateur")
public class ReponseUtilisateurEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttemptEntity attempt;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private QuestionEntity question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reponse_id")
    private ReponseEntity reponse;

    @CreationTimestamp
    private LocalDateTime dateReponse;
}
