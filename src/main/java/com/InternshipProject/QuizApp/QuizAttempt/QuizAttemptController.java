package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Dto.*;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.Quiz.QuizRepository;
import com.InternshipProject.QuizApp.User.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz-attempts")
@AllArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizRepository quizRepository;

    @PostMapping("/start/{quizId}")
    public ResponseEntity<QuizAttemptDto> startAttempt(
            @PathVariable int quizId,
            @AuthenticationPrincipal UserEntity user) {

        QuizEntity quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        QuizAttemptDto attemptDto = quizAttemptService.createAttempt(user, quiz);
        return ResponseEntity.ok(attemptDto);
    }


    @GetMapping("/{attemptId}/current-question")
    public ResponseEntity<QuestionDto> getCurrentQuestion(
            @PathVariable int attemptId,
            @AuthenticationPrincipal UserEntity user) {

        QuizAttemptEntity attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        QuestionDto questionDto = quizAttemptService.getCurrentQuestion(user, attempt);
        return ResponseEntity.ok(questionDto);
    }

    @GetMapping("/{attemptId}/next-question")
    public ResponseEntity<QuestionDto> getNextQuestion(
            @PathVariable int attemptId,
            @AuthenticationPrincipal UserEntity user) {

        QuizAttemptEntity attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        QuestionDto nextQuestion = quizAttemptService.getNextQuestion(user, attempt);
        if (nextQuestion == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(nextQuestion);
    }

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<QuestionDto> submitAnswer(
            @PathVariable int attemptId,
            @RequestBody ReponsesDto reponsesDto,
            @AuthenticationPrincipal UserEntity user) {

        QuizAttemptEntity attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        QuestionDto nextQuestion = quizAttemptService.submitAnswer(user, attempt, reponsesDto);
        if (nextQuestion == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(nextQuestion);
    }

    @PostMapping("/{attemptId}/time-left")
    public ResponseEntity<Void> markPassedTime(
            @PathVariable int attemptId,
            @RequestBody TimePassedDto timePassedDto,
            @AuthenticationPrincipal UserEntity user) {

        QuizAttemptEntity attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        quizAttemptService.markPassedTime(user, attempt, timePassedDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{attemptId}/abandon")
    public ResponseEntity<Void> markAbandoned(
            @PathVariable int attemptId,
            @RequestBody TimePassedDto timePassedDto,
            @AuthenticationPrincipal UserEntity user) {

        QuizAttemptEntity attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        quizAttemptService.markAbandoned(user, attempt, timePassedDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/quiz/{id}/attempts")
    public ResponseEntity<List<QuizAttemptDto>> getQuizAttemptsByUser(@PathVariable int id,@AuthenticationPrincipal UserEntity user) {
        QuizEntity quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        List<QuizAttemptDto> attempts = quizAttemptService.getQuizAttemptsByUser(user, quiz);
        return ResponseEntity.ok(attempts);
    }

    @GetMapping("/userquiz")
    public ResponseEntity<List<QuizDto>> getQuizzesByUser(@AuthenticationPrincipal UserEntity user) {
        List<QuizDto> quizzes = quizAttemptService.getQuizzesByUser(user);
        return ResponseEntity.ok(quizzes);
    }
}


