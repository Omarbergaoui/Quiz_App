package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.User.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttemptEntity,Integer> {
    List<QuizAttemptEntity> findByQuizIdAndUserId(QuizEntity quiz, UserEntity user);

    List<QuizAttemptEntity> findByUserId(UserEntity user);
}
