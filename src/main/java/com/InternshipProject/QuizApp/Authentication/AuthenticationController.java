package com.InternshipProject.QuizApp.Authentication;

import com.InternshipProject.QuizApp.Dto.UserDto;
import com.InternshipProject.QuizApp.User.UserEntity;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationService service;
    @PostMapping("/createUser")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.CreateUser(request));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticationRequest request, HttpServletResponse httpServletResponse) {
        return ResponseEntity.ok(service.login(request,httpServletResponse));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(service.getUserByAuthentication(user));
    }

    @PutMapping("/update")
    public ResponseEntity<AuthenticationResponse> Update(@AuthenticationPrincipal UserEntity user, RequestUpdate requestUpdate){
        return ResponseEntity.ok(service.Update(user,requestUpdate));
    }
}
