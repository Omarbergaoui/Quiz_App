package com.InternshipProject.QuizApp.Authentication;

import jakarta.validation.constraints.NotBlank;

public record AuthenticationRequest(
        @NotBlank(message = "The username field is required") String username,
        @NotBlank(message = "The password field is required") String password
) {
}