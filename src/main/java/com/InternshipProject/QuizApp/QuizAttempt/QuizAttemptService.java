package com.InternshipProject.QuizApp.QuizAttempt;

import com.InternshipProject.QuizApp.Exception.*;
import com.InternshipProject.QuizApp.Dto.*;
import com.InternshipProject.QuizApp.Question.QuestionEntity;
import com.InternshipProject.QuizApp.Question.QuestionRepository;
import com.InternshipProject.QuizApp.Quiz.Difficulty;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.Quiz.QuizRepository;
import com.InternshipProject.QuizApp.Reponse.ReponseEntity;
import com.InternshipProject.QuizApp.Reponse.ReponseRepository;
import com.InternshipProject.QuizApp.ReponseUtilisateur.ReponseUtilisateurEntity;
import com.InternshipProject.QuizApp.ReponseUtilisateur.ReponseUtilisateurRepository;
import com.InternshipProject.QuizApp.User.UserEntity;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@Service
@AllArgsConstructor
public class QuizAttemptService {
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final ReponseRepository reponseRepository;
    private final ReponseUtilisateurRepository reponseUtilisateurRepository;

    public void createAttempt(UserEntity user, QuizEntity quiz) {
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        if(quiz==null){
            throw new QuizNotFoundException("Quiz not found");
        }
        if (quizAttemptRepository.findByQuizIdAndUserId(quiz,user)!=null){
            throw new AlreadyQuizAttemptException("User has already attempted this quiz!");
        }
        QuestionEntity premiereQuestion = questionRepository
                .findFirstByQuizOrderByOrdreAsc(quiz)
                .orElseThrow(() -> new NoQuestionInQuizException("The quiz has no questions"));

        QuizAttemptEntity attempt = QuizAttemptEntity.builder()
                .userId(user)
                .quizId(quiz)
                .questionActuelleId(premiereQuestion.getOrdre())
                .tempsDebutQuestion(null)
                .statut(QuizAttemptStatus.NOTCOMPLETED)
                .startedAt(LocalDateTime.now())
                .build();

        quizAttemptRepository.save(attempt);
    }

    public QuestionDto getCurrentQuestion(UserEntity user,QuizAttemptEntity attempt) {
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        if(attempt==null){
            throw new QuizNotFoundException("Quiz Attempt not found");
        }
        if (!(attempt.getUserId().getId()==user.getId())){
            throw new UnauthorizedAccessException("Unauthorized access to this attempt");
        }
        if(attempt.getTempsDebutQuestion()==null && attempt.getStatut().name().equals(QuizAttemptStatus.NOTCOMPLETED.name())){
            attempt.setTempsDebutQuestion(LocalDateTime.now());
            quizAttemptRepository.save(attempt);
        }
        if (Duration.between(attempt.getTempsDebutQuestion(), LocalDateTime.now()).getSeconds() > attempt.getQuizId().getTempsParQuestion() || attempt.getQuestionActuelleId()==null) {
            return getNextQuestion(user, attempt);
        }
        QuestionEntity question = questionRepository.findByQuizAndOrdre(attempt.getQuizId(), attempt.getQuestionActuelleId())
                .orElseThrow(() -> new NoQuestionInQuizException("Question not found"));

        List<ReponseDto> reponses = reponseRepository.findByQuestion(question).stream()
                .map(r -> new ReponseDto(r.getId(), r.getTexte()))
                .toList();
        return new QuestionDto(
                question.getId(),
                attempt.getQuizId().getTempsParQuestion(),
                questionRepository.countByQuiz(attempt.getQuizId()),
                question.getTexte(),
                question.getOrdre(),
                reponses,
                attempt.getTempsDebutQuestion()
        );
    }

    public QuestionDto getNextQuestion(UserEntity user, QuizAttemptEntity attempt) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (attempt == null) {
            throw new QuizNotFoundException("QuizAttempt not found");
        }
        if (!(attempt.getUserId().getId()==(user.getId()))) {
            throw new UnauthorizedAccessException("Unauthorized access to this attempt");
        }
        if (attempt.getStatut().name().equals(QuizAttemptStatus.COMPLETED.name())) {
            return null;
        }

        QuestionEntity nextQuestion = questionRepository
                .findFirstByQuizAndOrdreGreaterThanOrderByOrdreAsc(attempt.getQuizId(), attempt.getQuestionActuelleId())
                .orElse(null);
        if (nextQuestion == null) {
            attempt.setStatut(QuizAttemptStatus.COMPLETED);
            attempt.setQuestionActuelleId(null);
            attempt.setEndedAt(LocalDateTime.now());
            quizAttemptRepository.save(attempt);
            return null;
        }

        attempt.setQuestionActuelleId(nextQuestion.getOrdre());
        attempt.setTempsDebutQuestion(LocalDateTime.now());
        quizAttemptRepository.save(attempt);

        List<ReponseDto> reponses = reponseRepository.findByQuestion(nextQuestion).stream()
                .map(r -> new ReponseDto(r.getId(), r.getTexte()))
                .toList();

        return new QuestionDto(
                nextQuestion.getId(),
                attempt.getQuizId().getTempsParQuestion(),
                questionRepository.countByQuiz(attempt.getQuizId()),
                nextQuestion.getTexte(),
                nextQuestion.getOrdre(),
                reponses,
                attempt.getTempsDebutQuestion()
        );
    }

    public QuestionDto submitAnswer(UserEntity user, QuizAttemptEntity attempt, ReponsesDto reponsesDto) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        if (attempt == null) {
            throw new QuizNotFoundException("QuizAttempt not found");
        }
        if (!(attempt.getUserId().getId()==(user.getId()))){
            throw new UnauthorizedAccessException("Unauthorized access to this attempt");
        }
        if (Duration.between(attempt.getTempsDebutQuestion(), LocalDateTime.now()).getSeconds() >= attempt.getQuizId().getTempsParQuestion()) {
            return getNextQuestion(user, attempt);
        }

        for (Integer reponseId : reponsesDto.reponses()) {
            ReponseUtilisateurEntity reponse = new ReponseUtilisateurEntity();

            QuestionEntity question = questionRepository
                    .findByQuizAndOrdre(attempt.getQuizId(), attempt.getQuestionActuelleId())
                    .orElseThrow(() -> new NoQuestionInQuizException("Question not found"));

            ReponseEntity reponseChoisie = reponseRepository.findById(reponseId)
                    .orElseThrow(() -> new NoQuestionInQuizException("Response not found"));

            if (reponseChoisie.getIsCorrect()) {
                attempt.setScore(attempt.getScore() + 1);
            }

            reponse.setAttempt(attempt);
            reponse.setQuestion(question);
            reponse.setReponse(reponseChoisie);
            reponseUtilisateurRepository.save(reponse);
        }
        quizAttemptRepository.save(attempt);
        return getNextQuestion(user,attempt);
    }

    public QuizResultDto getResult(UserEntity userEntity, QuizAttemptEntity quizAttemptEntity, int order) {
        if (userEntity == null) {
            throw new UserNotFoundException("User not found");
        }
        if (quizAttemptEntity == null) {
            throw new QuizNotFoundException("QuizAttempt not found");
        }
        if (!((quizAttemptEntity.getUserId().getId()) ==(userEntity.getId()))) {
            throw new UnauthorizedAccessException("Unauthorized access to this attempt");
        }
        if (quizAttemptEntity.getStatut() == QuizAttemptStatus.NOTCOMPLETED) {
            throw new UncompletedQuizException("The quiz is not yet completed");
        }
        QuestionEntity questionEntity = questionRepository.findByQuizAndOrdre(quizAttemptEntity.getQuizId(), order)
                .orElseThrow(() -> new NoQuestionInQuizException("Question not found"));

        List<ReponseResultDto> reponses = reponseRepository.findByQuestion(questionEntity).stream()
                .map(r -> new ReponseResultDto(r.getId(),r.getTexte(),r.getIsCorrect()))
                .toList();

        List<Integer> userResponses = reponseUtilisateurRepository
                .findByAttemptAndQuestion(quizAttemptEntity, questionEntity)
                .stream()
                .map(ur -> ur.getReponse().getId())
                .toList();

        QuestionResultDto questionDto = new QuestionResultDto(
                questionEntity.getId(),
                questionEntity.getTexte(),
                questionEntity.getOrdre(),
                reponses,
                new ReponsesDto(userResponses)
        );

        return new QuizResultDto(
                quizAttemptEntity.getScore(),
                questionRepository.countByQuiz(quizAttemptEntity.getQuizId()),
                reponseRepository.countCorrectAnswersByQuizId(quizAttemptEntity.getQuizId().getId()) - quizAttemptEntity.getScore(),
                reponseRepository.countCorrectAnswersByQuizId(quizAttemptEntity.getQuizId().getId()),
                questionDto
        );
    }

    public Page<QuizDto> getQuizzesByUser(UserEntity user, Pageable pageable) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        return quizAttemptRepository.findDistinctQuizzesByUser(user,pageable)
                .map(qa -> new QuizDto(
                        qa.getId(),
                        qa.getTitre()
                ));
    }

    public Page<QuizEntity> searchQuizzes(UserEntity user, String keyword, Pageable pageable) {
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        return quizAttemptRepository.findByUserAndQuizTitleOrDescription(user, keyword, pageable);
    }



    @Transactional
    public QuizDto saveQuizFromJson(UserEntity user,Map<String, Object> quizJson,String Description) {
        String sujet = (String) quizJson.get("Sujet");
        String diff = (String) quizJson.get("Difficulté");
        Integer temps = parseTemps(quizJson.get("TempsParQuestion"));

        if (sujet == null || "Inconnu".equals(sujet) || temps == null) {
            throw new InvalidQuizException("Error in creating quiz");
        }

        QuizEntity quiz = QuizEntity.builder()
                .titre(sujet)
                .description(Description)
                .difficulty(Difficulty.valueOf(diff.toUpperCase()))
                .tempsParQuestion(temps)
                .build();

        quiz = quizRepository.save(quiz);
        List<Map<String, Object>> questions = (List<Map<String, Object>>) quizJson.get("Questions");
        for (int i = 0; i < questions.size(); i++) {
            Map<String, Object> q = questions.get(i);
            String texteQ = (String) q.get("question");
            List<String> options = (List<String>) q.get("options");
            List<String> reponses = (List<String>) q.get("reponse");

            QuestionEntity questionEntity = QuestionEntity.builder()
                    .quiz(quiz)
                    .texte(texteQ)
                    .ordre(i + 1)
                    .build();
            questionEntity = questionRepository.save(questionEntity);

            for (int j = 0; j < options.size(); j++) {
                String optionTexte = options.get(j);
                boolean isCorrect = reponses.contains(String.valueOf((char) ('A' + j)));

                ReponseEntity reponseEntity = ReponseEntity.builder()
                        .question(questionEntity)
                        .texte(optionTexte)
                        .isCorrect(isCorrect)
                        .build();
                reponseRepository.save(reponseEntity);
            }
        }
        createAttempt(user,quiz);
        return new QuizDto(
                quiz.getId(),
                quiz.getTitre()
        );

    }

    public String extractTextFromPdf(MultipartFile file) {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read PDF file: " + e.getMessage(), e);
        }
    }

    private Integer parseTemps(Object tempsObj) {
        if (tempsObj == null) return null;
        try {
            String s = tempsObj.toString();
            return Integer.parseInt(s.replaceAll("\\D+", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    @Transactional
    public void deleteQuiz(UserEntity user, QuizEntity quizEntity) {
        QuizAttemptEntity quizAttemptEntity=quizAttemptRepository.findByQuizIdAndUserId(quizEntity,user);
        if(quizAttemptEntity==null){
            throw new QuizNotFoundException("Quiz Attempt not found");
        }
        reponseUtilisateurRepository.deleteByAttempt(quizAttemptEntity);
        quizAttemptRepository.delete(quizAttemptEntity);
        List<QuestionEntity> questions = questionRepository.findByQuiz(quizEntity);
        for (QuestionEntity q : questions) {
            reponseRepository.deleteByQuestion(q);
        }
        questionRepository.deleteAll(questions);
        quizRepository.delete(quizEntity);
    }
}
