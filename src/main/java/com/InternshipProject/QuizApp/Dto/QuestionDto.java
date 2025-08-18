package com.InternshipProject.QuizApp.Dto;

import java.util.List;

public record QuestionDto(
        int id,
        String texte,
        int ordre,
        List<ReponseDto> reponses,
        int tempsRestant
) {}