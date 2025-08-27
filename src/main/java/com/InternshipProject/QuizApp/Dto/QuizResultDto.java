package com.InternshipProject.QuizApp.Dto;

public record QuizResultDto(
        int score,
        int totalQuestions,
        int incorrectReponse,
        int correctReponse,
        QuestionResultDto questionResultDto
) {}
