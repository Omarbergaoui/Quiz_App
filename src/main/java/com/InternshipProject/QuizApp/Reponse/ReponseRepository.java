package com.InternshipProject.QuizApp.Reponse;

import com.InternshipProject.QuizApp.Question.QuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface ReponseRepository extends JpaRepository<ReponseEntity,Integer> {
    List<ReponseEntity> findByQuestion(QuestionEntity question);
    @Query("SELECT COUNT(r) FROM ReponseEntity r WHERE r.question.quiz.id = :quizId AND r.isCorrect = true")
    int countCorrectAnswersByQuizId(@Param("quizId") int quizId);
    void deleteByQuestion(QuestionEntity q);
}
