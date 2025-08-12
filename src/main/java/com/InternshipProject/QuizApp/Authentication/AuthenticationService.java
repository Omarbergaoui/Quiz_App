package com.InternshipProject.QuizApp.Authentication;

import com.InternshipProject.QuizApp.Configurations.ServiceJwt;
import com.InternshipProject.QuizApp.Dto.UserDto;
import com.InternshipProject.QuizApp.Exception.AlreadyLoggedInException;
import com.InternshipProject.QuizApp.Exception.DuplicateCredentialsException;
import com.InternshipProject.QuizApp.Exception.InvalidCredentialsException;
import com.InternshipProject.QuizApp.Exception.UserNotFoundException;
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
            throw new UserNotFoundException("User not found");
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
            UserEntity userentity =(UserEntity) user;
            if(userentity.getFirstname()!=null){
                userentity.setFirstname(requestUpdate.firstname());
            }
            if(userentity.getLastname()!=null){
                userentity.setLastname(requestUpdate.lastname());
            }
            userRepository.save(userentity);
            return new AuthenticationResponse("User updated successfully!");
        }
    }
}
