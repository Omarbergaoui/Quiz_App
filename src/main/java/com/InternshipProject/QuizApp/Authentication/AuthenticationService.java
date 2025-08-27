package com.InternshipProject.QuizApp.Authentication;

import com.InternshipProject.QuizApp.Configurations.ServiceJwt;
import com.InternshipProject.QuizApp.Dto.UserDto;
import com.InternshipProject.QuizApp.Exception.*;
import com.InternshipProject.QuizApp.User.UserEntity;
import com.InternshipProject.QuizApp.User.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServiceJwt jwtService;
    private final AuthenticationManager authenticationManager;

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }


    public AuthenticationResponse login(AuthenticationRequest authenticationRequest, HttpServletResponse httpServletResponse) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            throw new AlreadyLoggedInException("You are already logged in");
        }
        var user = userRepository.findByUsername(authenticationRequest.username())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authenticationRequest.username(),
                            authenticationRequest.password()
                    )
            );
            var jwtToken = jwtService.createToken(new HashMap<>(), user);
            Cookie accessTokenCookie = new Cookie("access_token", jwtToken);
            accessTokenCookie.setHttpOnly(true);
            accessTokenCookie.setPath("/");
            accessTokenCookie.setMaxAge(60 * 60 * 24);
            httpServletResponse.addCookie(accessTokenCookie);
            return new AuthenticationResponse("Your session has been successfully started.");
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid username or password");
        } catch (Exception e) {
            throw new RuntimeException("Authentication error: " + e.getMessage(), e);
        }
    }


    public AuthenticationResponse CreateUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.username().trim())) {
            throw new DuplicateCredentialsException("Username already exists");
        }
        if (userRepository.existsByEmail(registerRequest.email().trim())) {
            throw new DuplicateCredentialsException("Email already exists");
        }
        var user = UserEntity.builder()
                .firstname(registerRequest.firstname().trim())
                .lastname(registerRequest.lastname().trim())
                .username(registerRequest.username().trim())
                .email(registerRequest.email().trim())
                .password(passwordEncoder.encode(registerRequest.password()))
                .build();

        userRepository.save(user);
        return new AuthenticationResponse("User Created successfully!");
    }


    public Object getUserByAuthentication(UserEntity user) {
        if (user == null) {
            return null;
        }
        return UserDto.builder()
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .username(user.getUsername())
                .Role(user.getRole())
                .email(user.getEmail())
                .build();
        }

    public AuthenticationResponse Update(UserEntity user, RequestUpdate requestUpdate) {
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        else{
            boolean updated = false;
            if (requestUpdate.firstname() != null && !requestUpdate.firstname().trim().isEmpty() && !user.getFirstname().equals(requestUpdate.firstname())) {
                user.setFirstname(requestUpdate.firstname().trim());
                updated=true;
            }
            if (requestUpdate.lastname() != null && !requestUpdate.lastname().trim().isEmpty() && !user.getLastname().equals(requestUpdate.lastname())) {
                user.setLastname(requestUpdate.lastname().trim());
                updated=true;
            }

            if(requestUpdate.username()!=null && !requestUpdate.username().trim().isEmpty()
                    && !user.getUsername().equals(requestUpdate.username().trim())
                    && userRepository.findByUsername(requestUpdate.username().trim()).isPresent()){
                throw new AlreadyLoggedInException("Username is already taken");
            } else if(requestUpdate.username()!=null && !requestUpdate.username().trim().isEmpty()) {
                user.setUsername(requestUpdate.username().trim());
                updated = true;
            }
            if(requestUpdate.email()!=null && !requestUpdate.email().trim().isEmpty()
                    && !user.getEmail().equals(requestUpdate.email().trim())
                    && userRepository.existsByEmail(requestUpdate.email().trim())){
                throw new AlreadyLoggedInException("Email is already taken");
            } else if(requestUpdate.email()!=null && !requestUpdate.email().trim().isEmpty()) {
                user.setEmail(requestUpdate.email().trim());
                updated = true;
            }

            if (updated) {
                userRepository.save(user);
                return new AuthenticationResponse("User updated successfully!");
            } else {
                return new AuthenticationResponse("No changes detected!");
            }
        }
    }

    public AuthenticationResponse UpdatePassword(UserEntity user,PasswordUpdate passwordUpdate){
        if(user==null){
            return null;
        }
        if (!passwordEncoder.matches(passwordUpdate.CurrentPassword(), user.getPassword())) {
            throw new PasswordIncorrectException("Password is invalid");
        }
        if (!passwordUpdate.ConfirmNewPassword().equals(passwordUpdate.NewPassword())){
            throw new PasswordIncorrectException("ConfirmPassword does not match the new password");
        }
        user.setPassword(passwordEncoder.encode(passwordUpdate.NewPassword()));
        userRepository.save(user);
        return new AuthenticationResponse("Password Updated Successfully");
    }


    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
