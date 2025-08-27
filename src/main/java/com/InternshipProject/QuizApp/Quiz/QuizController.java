package com.InternshipProject.QuizApp.Quiz;

import com.InternshipProject.QuizApp.Dto.UpdateTitreDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/quizzes")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    @GetMapping("/{id}")
    public ResponseEntity<QuizEntity> getById(@PathVariable int id) {
        QuizEntity quiz = quizService.getById(id);
        return ResponseEntity.ok(quiz);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable int id) {
        quizService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/titre")
    public ResponseEntity<QuizEntity> updateTitre(@PathVariable int id, @RequestBody UpdateTitreDTO dto) {
        QuizEntity quiz = quizService.updateTitre(id, dto.titre());
        return ResponseEntity.ok(quiz);
    }

    @GetMapping("/bydate")
    public ResponseEntity<Page<QuizEntity>> getByCreatedAt(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            Pageable pageable
    ) {
        Page<QuizEntity> page = quizService.getByCreatedAt(date, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/bydifficulty")
    public ResponseEntity<Page<QuizEntity>> getByDifficulty(
            @RequestParam Difficulty difficulty,
            Pageable pageable
    ) {
        Page<QuizEntity> page = quizService.getByDifficulty(difficulty, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/bytitreordescription")
    public ResponseEntity<Page<QuizEntity>> search(
            @RequestParam String texte,
            Pageable pageable
    ) {
        Page<QuizEntity> page = quizService.searchByTitreOrDescription(texte, pageable);
        return ResponseEntity.ok(page);
    }
}
