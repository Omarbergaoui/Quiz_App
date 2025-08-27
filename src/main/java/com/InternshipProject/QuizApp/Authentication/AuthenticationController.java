package com.InternshipProject.QuizApp.Authentication;

import com.InternshipProject.QuizApp.Dto.UserDto;
import com.InternshipProject.QuizApp.User.UserEntity;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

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
    public ResponseEntity<AuthenticationResponse> Update(@AuthenticationPrincipal UserEntity user,@RequestBody RequestUpdate requestUpdate){
        return ResponseEntity.ok(service.Update(user,requestUpdate));
    }

    @PutMapping("/update/password")
    public ResponseEntity<AuthenticationResponse> UpdatePassword(@AuthenticationPrincipal UserEntity user,@RequestBody PasswordUpdate requestUpdate){
        return ResponseEntity.ok(service.UpdatePassword(user,requestUpdate));
    }

    @GetMapping("/exists/{username}")
    public ResponseEntity<Map<String, Boolean>> checkUsernameExists(@PathVariable String username) {
        boolean exists = service.usernameExists(username);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Map<String, Boolean>> checkEmailExists(@PathVariable String email) {
        boolean exists = service.emailExists(email);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

}
