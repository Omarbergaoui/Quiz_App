package com.InternshipProject.QuizApp.Dto;

import java.util.List;

public record ReponsesDto(
        List<UserResponseDto> reponses,
        int tempsRestant
) {
}
