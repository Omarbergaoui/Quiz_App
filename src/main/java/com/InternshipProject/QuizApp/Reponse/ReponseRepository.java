package com.InternshipProject.QuizApp.Reponse;

import com.InternshipProject.QuizApp.Question.QuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface ReponseRepository extends JpaRepository<ReponseEntity,Integer> {
    List<ReponseEntity> findByQuestion(QuestionEntity question);
}
