package com.InternshipProject.QuizApp.Authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record RegisterRequest(
        @NotBlank(message = "The firstname field is required")
        String firstname,

        @NotBlank(message = "The lastname field is required")
        String lastname,

        @NotBlank(message = "The username field is required")
        @Length(min = 3, message = "The username must be at least 3 characters long")
        String username,

        @NotBlank(message = "The email field is required")
        @Email(message = "The email provided is not valid")
        String email,

        @NotBlank(message = "The password field is required")
        @Length(min = 8, message = "The password must be at least 8 characters long")
        String password
) {}
