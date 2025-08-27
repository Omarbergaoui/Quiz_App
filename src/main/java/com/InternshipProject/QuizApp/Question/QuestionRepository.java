package com.InternshipProject.QuizApp.Question;

import org.springframework.data.jpa.repository.JpaRepository;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<QuestionEntity,Integer> {
    Optional<QuestionEntity> findFirstByQuizOrderByOrdreAsc(QuizEntity quiz);
    Optional<QuestionEntity> findFirstByQuizAndOrdreGreaterThanOrderByOrdreAsc(QuizEntity quiz, int ordre);
    Optional<QuestionEntity> findByQuizAndOrdre(QuizEntity quizId, Integer questionActuelleId);
    int countByQuiz(QuizEntity quiz);
    List<QuestionEntity> findByQuiz(QuizEntity quizEntity);
}
