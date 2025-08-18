package com.InternshipProject.QuizApp.Quiz;

import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface QuizRepository extends JpaRepository<QuizEntity,Integer> {
    Page<QuizEntity> findByCreatedAt(LocalDateTime date,Pageable pageable);

    Page<QuizEntity> findByDifficulty(Difficulty difficulty,Pageable pageable);
    Page<QuizEntity> findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String titre, String description, Pageable pageable);
}
