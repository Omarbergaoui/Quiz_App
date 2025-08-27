package com.InternshipProject.QuizApp.Authentication;

public record RequestUpdate(
        String firstname,
        String lastname,
        String username,
        String email
) {
}
