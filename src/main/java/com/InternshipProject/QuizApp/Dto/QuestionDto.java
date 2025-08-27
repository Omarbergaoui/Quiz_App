package com.InternshipProject.QuizApp.Dto;

import java.time.LocalDateTime;
import java.util.List;

public record QuestionDto(
        int id,
        int tempsparquestion,
        int totalquestion,
        String texte,
        int ordre,
        List<ReponseDto> reponses,
        LocalDateTime tempsrestant
) {}