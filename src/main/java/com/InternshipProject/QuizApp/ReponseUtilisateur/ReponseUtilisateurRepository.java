package com.InternshipProject.QuizApp.ReponseUtilisateur;

import com.InternshipProject.QuizApp.Question.QuestionEntity;
import com.InternshipProject.QuizApp.QuizAttempt.QuizAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReponseUtilisateurRepository extends JpaRepository<ReponseUtilisateurEntity,Integer> {
    List<ReponseUtilisateurEntity> findByAttemptAndQuestion(QuizAttemptEntity quizAttemptEntity, QuestionEntity questionEntity);

    void deleteByAttempt(QuizAttemptEntity quizAttemptEntity);
}
