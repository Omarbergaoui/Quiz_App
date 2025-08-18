package com.InternshipProject.QuizApp.Configurations;

import com.InternshipProject.QuizApp.Question.QuestionEntity;
import com.InternshipProject.QuizApp.Question.QuestionRepository;
import com.InternshipProject.QuizApp.Quiz.Difficulty;
import com.InternshipProject.QuizApp.Quiz.QuizEntity;
import com.InternshipProject.QuizApp.Quiz.QuizRepository;
import com.InternshipProject.QuizApp.Reponse.ReponseEntity;
import com.InternshipProject.QuizApp.Reponse.ReponseRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ReponseRepository reponseRepository;

    @Override
    public void run(String... args) throws Exception {
        QuizEntity quiz = QuizEntity.builder()
                .titre("Quiz Java Basics")
                .description("Testez vos connaissances en Java")
                .difficulty(Difficulty.EASY)
                .tempsParQuestion(30)
                .build();
        quizRepository.save(quiz);

        QuestionEntity q1 = QuestionEntity.builder().quiz(quiz).texte("Quelle est la sortie de System.out.println(2 + \"2\") ?").ordre(1).build();
        QuestionEntity q2 = QuestionEntity.builder().quiz(quiz).texte("Quel mot-clé est utilisé pour hériter d'une classe en Java ?").ordre(2).build();
        QuestionEntity q3 = QuestionEntity.builder().quiz(quiz).texte("Quelle interface permet d'itérer sur une collection ?").ordre(3).build();
        QuestionEntity q4 = QuestionEntity.builder().quiz(quiz).texte("Quel type de boucle s'exécute au moins une fois ?").ordre(4).build();
        QuestionEntity q5 = QuestionEntity.builder().quiz(quiz).texte("Quel mot-clé est utilisé pour gérer les exceptions ?").ordre(5).build();

        questionRepository.save(q1);
        questionRepository.save(q2);
        questionRepository.save(q3);
        questionRepository.save(q4);
        questionRepository.save(q5);

        reponseRepository.save(ReponseEntity.builder().question(q1).texte("22").isCorrect(true).build());
        reponseRepository.save(ReponseEntity.builder().question(q1).texte("4").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q1).texte("2").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q1).texte("null").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q1).texte("Erreur").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q2).texte("extends").isCorrect(true).build());
        reponseRepository.save(ReponseEntity.builder().question(q2).texte("implements").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q2).texte("inherit").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q2).texte("super").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q2).texte("interface").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q3).texte("Iterator").isCorrect(true).build());
        reponseRepository.save(ReponseEntity.builder().question(q3).texte("Iterable").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q3).texte("List").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q3).texte("Collection").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q3).texte("Scanner").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q4).texte("do-while").isCorrect(true).build());
        reponseRepository.save(ReponseEntity.builder().question(q4).texte("for").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q4).texte("while").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q4).texte("foreach").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q4).texte("switch").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q5).texte("try-catch").isCorrect(true).build());
        reponseRepository.save(ReponseEntity.builder().question(q5).texte("throw").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q5).texte("finally").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q5).texte("exception").isCorrect(false).build());
        reponseRepository.save(ReponseEntity.builder().question(q5).texte("catch").isCorrect(false).build());

        System.out.println("✅ Quiz, questions et réponses initialisés !");
    }
}
