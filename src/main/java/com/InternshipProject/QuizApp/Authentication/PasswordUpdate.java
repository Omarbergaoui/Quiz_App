package com.InternshipProject.QuizApp.Authentication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PasswordUpdate(
        @NotBlank
        String CurrentPassword,
        @NotBlank
        String NewPassword,
        @NotBlank
        String ConfirmNewPassword
) {
}
