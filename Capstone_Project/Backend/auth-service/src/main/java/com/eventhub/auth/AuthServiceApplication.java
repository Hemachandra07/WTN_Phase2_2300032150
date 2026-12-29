package com.eventhub.auth;

import com.eventhub.auth.model.User;
import com.eventhub.auth.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new User("admin", "admin@eventhub.io", encoder.encode("admin123"), "ADMIN"));
                repo.save(new User("organizer", "organizer@eventhub.io", encoder.encode("org123"), "ORGANIZER"));
                repo.save(new User("student", "student@eventhub.io", encoder.encode("student123"), "ATTENDEE"));
            }
        };
    }
}
