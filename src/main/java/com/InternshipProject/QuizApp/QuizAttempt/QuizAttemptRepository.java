package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.User.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuizAttemptRepository extends JpaRepository<QuizAttemptEntity,Integer> {
    QuizAttemptEntity findByQuizIdAndUserId(QuizEntity quiz, UserEntity user);
    @Query("""
    SELECT DISTINCT q
    FROM QuizAttemptEntity qa
    JOIN qa.quizId q
    WHERE qa.userId = :user
    ORDER BY q.createdAt DESC
    """)
    Page<QuizEntity> findDistinctQuizzesByUser(@Param("user") UserEntity user, Pageable pageable);
    @Query("SELECT DISTINCT q FROM QuizAttemptEntity qa " +
            "JOIN qa.quizId q " +
            "WHERE qa.userId = :user " +
            "AND (LOWER(q.titre) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(q.description) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY q.createdAt DESC")
    Page<QuizEntity> findByUserAndQuizTitleOrDescription(
            @Param("user") UserEntity user,
            @Param("search") String search,
            Pageable pageable
    );
}
