package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Dto.*;
import com.InternshipProject.QuizApp.Exception.QuizNotFoundException;
import com.InternshipProject.QuizApp.Exception.UserNotFoundException;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.Quiz.QuizRepository;
import com.InternshipProject.QuizApp.User.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/quiz-attempts")
@AllArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizRepository quizRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final String fastApiUrl = "http://localhost:8000/generate_quiz";

    @GetMapping("/{quizId}/current-question")
    public ResponseEntity<QuestionDto> getCurrentQuestion(
            @PathVariable int quizId,
            @AuthenticationPrincipal UserEntity user) {
        QuizEntity quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        QuizAttemptEntity attempt = quizAttemptRepository.findByQuizIdAndUserId(quiz, user);
        QuestionDto questionDto = quizAttemptService.getCurrentQuestion(user, attempt);
        return ResponseEntity.ok(questionDto);
    }

    @GetMapping("/{quizId}/next-question")
    public ResponseEntity<QuestionDto> getNextQuestion(
            @PathVariable int quizId,
            @AuthenticationPrincipal UserEntity user) {

        QuizEntity quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        QuizAttemptEntity attempt = quizAttemptRepository.findByQuizIdAndUserId(quiz, user);
        QuestionDto nextQuestion = quizAttemptService.getNextQuestion(user, attempt);
        if (nextQuestion == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(nextQuestion);
    }

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<QuestionDto> submitAnswer(
            @PathVariable int quizId,
            @RequestBody ReponsesDto reponsesDto,
            @AuthenticationPrincipal UserEntity user) {
        QuizEntity quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        QuizAttemptEntity attempt = quizAttemptRepository.findByQuizIdAndUserId(quiz, user);
        QuestionDto nextQuestion = quizAttemptService.submitAnswer(user, attempt, reponsesDto);
        if (nextQuestion == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(nextQuestion);
    }


    @GetMapping("/userquiz")
    public Page<QuizDto> getUserQuizzes(@AuthenticationPrincipal UserEntity user,@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return quizAttemptService.getQuizzesByUser(user, pageable);
    }

    @GetMapping("/{quizId}/result")
    public ResponseEntity<QuizResultDto> getQuizResult(@PathVariable int quizId, @AuthenticationPrincipal UserEntity user, @RequestParam(defaultValue = "1") int order
    ) {
        QuizEntity quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new QuizNotFoundException("Quiz not found"));
        QuizAttemptEntity quizAttempt = quizAttemptRepository.findByQuizIdAndUserId(quiz, user);
        QuizResultDto result = quizAttemptService.getResult(user, quizAttempt, order);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/generate")
    public QuizDto generateQuiz(@AuthenticationPrincipal UserEntity user,@RequestBody TextQuizDto textQuizDto) {
        if (user==null) {
            throw new UserNotFoundException("User not found");
        }
        String text = textQuizDto.texte();
        Map<String, String> fastApiRequest = Map.of("text", text);
        Map<String, Object> fastApiResponse = restTemplate.postForObject(fastApiUrl, fastApiRequest, Map.class);
        return quizAttemptService.saveQuizFromJson(user,fastApiResponse,text);
    }

    @GetMapping("/searchByUser")
    public Page<QuizEntity> searchByUser(@AuthenticationPrincipal UserEntity user, @RequestParam String keyword, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return quizAttemptService.searchQuizzes(user, keyword, pageable);
    }

    @DeleteMapping("/delete")
    public void deleteQuiz(@AuthenticationPrincipal UserEntity user,@RequestParam int quizId){
        if (user==null) {
            throw new UserNotFoundException("User not found");
        }
        if (quizRepository.findById(quizId).isEmpty()){
            throw new QuizNotFoundException("Quiz not found");
        }
        quizAttemptService.deleteQuiz(user,quizRepository.findById(quizId).get());
    }

    @PostMapping("/generate/pdf")
    public QuizDto uploadPdf(@AuthenticationPrincipal UserEntity user,@RequestParam("file") MultipartFile file) {
        if (user==null) {
            throw new UserNotFoundException("User not found");
        }
        String text = quizAttemptService.extractTextFromPdf(file);
        Map<String, String> fastApiRequest = Map.of("text", text);
        Map<String, Object> fastApiResponse = restTemplate.postForObject(fastApiUrl, fastApiRequest, Map.class);
        return quizAttemptService.saveQuizFromJson(user,fastApiResponse,text);
    }

}


