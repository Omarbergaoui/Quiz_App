package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Dto.*;
import com.InternshipProject.QuizApp.Exception.UserNotFoundException;
import com.InternshipProject.QuizApp.Question.QuestionEntity;
import com.InternshipProject.QuizApp.Question.QuestionRepository;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.Reponse.ReponseEntity;
import com.InternshipProject.QuizApp.Reponse.ReponseRepository;
import com.InternshipProject.QuizApp.ReponseUtilisateur.ReponseUtilisateurEntity;
import com.InternshipProject.QuizApp.ReponseUtilisateur.ReponseUtilisateurRepository;
import com.InternshipProject.QuizApp.User.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class QuizAttemptService {
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuestionRepository questionRepository;
    private final ReponseRepository reponseRepository;
    private final ReponseUtilisateurRepository reponseUtilisateurRepository;

    public QuizAttemptDto createAttempt(UserEntity user, QuizEntity quiz) {
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        if(quiz==null){
            throw new RuntimeException("Quiz not found");
        }
        QuestionEntity premiereQuestion = questionRepository
                .findFirstByQuizOrderByOrdreAsc(quiz)
                .orElseThrow(() -> new RuntimeException("Le quiz n'a pas de question"));

        QuizAttemptEntity attempt = QuizAttemptEntity.builder()
                .userId(user)
                .quizId(quiz)
                .questionActuelleId(premiereQuestion.getOrdre())
                .tempsRestant(quiz.getTempsParQuestion())
                .statut(QuizAttemptStatus.NOTPASSED)
                .startedAt(LocalDateTime.now())
                .build();

        quizAttemptRepository.save(attempt);
        return new QuizAttemptDto(
                attempt.getId(),
                attempt.getStatut().name()
        );
    }

    public QuestionDto getCurrentQuestion(UserEntity user,QuizAttemptEntity attempt) {
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        if(attempt==null){
            throw new RuntimeException("QuizAttempt not found");
        }
        if (!(attempt.getUserId().getId()==user.getId())){
            throw new RuntimeException("Unauthorized access to this attempt");
        }
        if (attempt.getTempsRestant()<=0){
            return getNextQuestion(user,attempt);
        }
        QuestionEntity question = questionRepository.findByQuizAndOrdre(attempt.getQuizId(), attempt.getQuestionActuelleId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        List<ReponseDto> reponses = reponseRepository.findByQuestion(question).stream()
                .map(r -> new ReponseDto(r.getId(), r.getTexte()))
                .toList();
        return new QuestionDto(
                question.getId(),
                question.getTexte(),
                question.getOrdre(),
                reponses,
                attempt.getTempsRestant()
        );
    }

    public QuestionDto getNextQuestion(UserEntity user, QuizAttemptEntity attempt) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (attempt == null) {
            throw new RuntimeException("QuizAttempt not found");
        }
        if (!(attempt.getUserId().getId()==(user.getId()))) {
            throw new RuntimeException("Unauthorized access to this attempt");
        }

        QuestionEntity nextQuestion = questionRepository
                .findFirstByQuizAndOrdreGreaterThanOrderByOrdreAsc(attempt.getQuizId(), attempt.getQuestionActuelleId())
                .orElse(null);
        if (nextQuestion == null) {
            attempt.setStatut(QuizAttemptStatus.COMPLETED);
            attempt.setQuestionActuelleId(null);
            attempt.setEndedAt(LocalDateTime.now());
            attempt.setTempsRestant(0);
            quizAttemptRepository.save(attempt);
            return null;
        }

        attempt.setQuestionActuelleId(nextQuestion.getOrdre());
        attempt.setTempsRestant(attempt.getQuizId().getTempsParQuestion());
        quizAttemptRepository.save(attempt);

        List<ReponseDto> reponses = reponseRepository.findByQuestion(nextQuestion).stream()
                .map(r -> new ReponseDto(r.getId(), r.getTexte()))
                .toList();

        return new QuestionDto(
                nextQuestion.getId(),
                nextQuestion.getTexte(),
                nextQuestion.getOrdre(),
                reponses,
                attempt.getTempsRestant()
        );
    }

    public QuestionDto submitAnswer(UserEntity user, QuizAttemptEntity attempt, ReponsesDto reponsesDto) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (attempt == null) {
            throw new RuntimeException("QuizAttempt not found");
        }
        if (!(attempt.getUserId().getId()==(user.getId()))){
            throw new RuntimeException("Unauthorized access to this attempt");
        }
        if (attempt.getTempsRestant()<=0 || reponsesDto.tempsRestant()<=0) {
            return getNextQuestion(user,attempt);
        }

        for (UserResponseDto r : reponsesDto.reponses()) {
            ReponseUtilisateurEntity reponse = new ReponseUtilisateurEntity();
            QuestionEntity question = questionRepository
                    .findByQuizAndOrdre(attempt.getQuizId(), attempt.getQuestionActuelleId())
                    .orElseThrow(() -> new RuntimeException("Question not found"));

            ReponseEntity reponseChoisie = reponseRepository.findById(r.id())
                    .orElseThrow(() -> new RuntimeException("Response not found"));
            if (reponseChoisie.getIsCorrect()){
                attempt.setScore(attempt.getScore()+1);
            }
            reponse.setAttempt(attempt);
            reponse.setQuestion(question);
            reponse.setReponse(reponseChoisie);

            reponseUtilisateurRepository.save(reponse);
        }
        quizAttemptRepository.save(attempt);
        return getNextQuestion(user,attempt);
    }

    public void markPassedTime(UserEntity user, QuizAttemptEntity quizAttemptEntity, TimePassedDto timePassedDto){
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (quizAttemptEntity == null) {
            throw new RuntimeException("QuizAttempt not found");
        }
        if (!(quizAttemptEntity.getUserId().getId()==(user.getId()))){
            throw new RuntimeException("Unauthorized access to this attempt");
        }
        quizAttemptEntity.setTempsRestant(timePassedDto.timeLeft());
        quizAttemptRepository.save(quizAttemptEntity);
    }



    public void markAbandoned(UserEntity user,QuizAttemptEntity quizAttemptEntity,TimePassedDto timePassedDto){
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (quizAttemptEntity == null) {
            throw new RuntimeException("QuizAttempt not found");
        }
        if (!(quizAttemptEntity.getUserId().getId()==(user.getId()))){
            throw new RuntimeException("Unauthorized access to this attempt");
        }
        quizAttemptEntity.setStatut(QuizAttemptStatus.LEFT);
        quizAttemptEntity.setTempsRestant(timePassedDto.timeLeft());
        quizAttemptRepository.save(quizAttemptEntity);
    }



    public List<QuizAttemptDto> getQuizAttemptsByUser(UserEntity user, QuizEntity quiz) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (quiz == null) {
            throw new RuntimeException("Quiz not found");
        }

        return quizAttemptRepository.findByQuizIdAndUserId(quiz, user).stream()
                .map(qa -> new QuizAttemptDto(
                        qa.getId(),
                        qa.getStatut().name()
                ))
                .toList();
    }

    public List<QuizDto> getQuizzesByUser(UserEntity user) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        return quizAttemptRepository.findByUserId(user).stream()
                .map(qa -> new QuizDto(
                        qa.getQuizId().getId(),
                        qa.getQuizId().getTitre()
                ))
                .distinct()
                .toList();
    }





}
