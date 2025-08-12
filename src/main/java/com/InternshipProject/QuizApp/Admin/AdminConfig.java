package com.InternshipProject.QuizApp.Admin;
import com.InternshipProject.QuizApp.User.Role;
import com.InternshipProject.QuizApp.User.UserEntity;
import com.InternshipProject.QuizApp.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@RequiredArgsConstructor
public class AdminConfig{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner createAdmin() {
        return args -> {
            if (userRepository.findByRole(Role.ADMIN).isEmpty()) {
                UserEntity admin = new UserEntity();
                admin.setFirstname("Admin");
                admin.setLastname("Admin");
                admin.setUsername("Admin");
                admin.setPassword(passwordEncoder.encode("Admin"));
                admin.setEmail("admin@example.com");
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}