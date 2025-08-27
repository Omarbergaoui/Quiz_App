package com.InternshipProject.QuizApp.Exception;

public class PasswordIncorrectException extends RuntimeException {
    public PasswordIncorrectException(String passwordIsInvalid) {
        super(passwordIsInvalid);
    }
}
