package com.InternshipProject.QuizApp.Quiz;

import com.InternshipProject.QuizApp.Exception.QuizNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;

    public QuizEntity getById(int id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException("Quiz not found"));
    }

    public void deleteById(int id) {
        if(!quizRepository.existsById(id)){
            throw new QuizNotFoundException("Quiz not found");
        }
        quizRepository.deleteById(id);
    }

    public QuizEntity updateTitre(int id, String nouveauTitre) {
        QuizEntity quiz = getById(id);
        quiz.setTitre(nouveauTitre);
        return quizRepository.save(quiz);
    }

    public Page<QuizEntity> getByCreatedAt(LocalDateTime date, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return quizRepository.findByCreatedAt(date, sortedPageable);
    }

    public Page<QuizEntity> getByDifficulty(Difficulty difficulty, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return quizRepository.findByDifficulty(difficulty, sortedPageable);
    }

    public Page<QuizEntity> searchByTitreOrDescription(String texte, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return quizRepository.findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase(texte, texte, sortedPageable);
    }


}
