package com.InternshipProject.QuizApp.Dto;

import java.util.List;

public record QuestionResultDto(
        int id,
        String texte,
        int ordre,
        List<ReponseResultDto> reponses,
        ReponsesDto userreponses
) {
}
