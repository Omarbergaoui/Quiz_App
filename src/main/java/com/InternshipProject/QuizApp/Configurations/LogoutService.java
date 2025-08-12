package com.InternshipProject.QuizApp.Configurations;

import com.InternshipProject.QuizApp.Exception.ErrorTokenException;
import com.InternshipProject.QuizApp.Exception.UserNotFoundException;
import com.InternshipProject.QuizApp.User.UserEntity;
import com.InternshipProject.QuizApp.User.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogoutService implements LogoutHandler {
    private final ServiceJwt jwtService;
    private final UserRepository userRepository;


    private String extractCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        final String accessToken = extractCookieValue(request, "access_token");
        if (accessToken == null) {
            throw new ErrorTokenException("Access token is missing");
        }

        String username;
        try {
            username = jwtService.extractClaim(accessToken,claims -> claims.get("username",String.class));
        } catch (ExpiredJwtException e) {
            throw new ErrorTokenException("Refresh token has expired");
        } catch (MalformedJwtException e) {
            throw new ErrorTokenException("Invalid refresh token");
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during token parsing");
        }
        if (username == null) {
            throw new ErrorTokenException("Username is missing in token");
        }

        userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        clearAuthCookies(response);
        SecurityContextHolder.clearContext();
    }


    private void clearAuthCookies(HttpServletResponse response) {
        Cookie accessTokenCookie = new Cookie("access_token", null);
        accessTokenCookie.setHttpOnly(true);
        accessTokenCookie.setPath("/");
        accessTokenCookie.setMaxAge(0);
        response.addCookie(accessTokenCookie);
    }
}