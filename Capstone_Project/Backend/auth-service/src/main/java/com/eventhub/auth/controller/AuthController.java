package com.eventhub.auth.controller;

import com.eventhub.auth.model.User;
import com.eventhub.auth.repo.UserRepository;
import com.eventhub.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6) String password,
        String role
) {}

record LoginRequest(@NotBlank String username, @NotBlank String password) {}

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UserRepository repo, PasswordEncoder encoder, JwtService jwtService) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("service", "auth-service", "status", "UP"); }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (repo.existsByUsername(req.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username already taken"));
        }
        if (repo.existsByEmail(req.email())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already registered"));
        }
        String role = (req.role() == null || req.role().isBlank()) ? "ATTENDEE" : req.role().toUpperCase();
        if (!role.equals("ADMIN") && !role.equals("ORGANIZER") && !role.equals("ATTENDEE")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Role must be ADMIN, ORGANIZER, or ATTENDEE"));
        }
        User saved = repo.save(new User(req.username(), req.email(), encoder.encode(req.password()), role));
        String token = jwtService.generateToken(saved.getId(), saved.getUsername(), saved.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", token,
                "userId", saved.getId(),
                "username", saved.getUsername(),
                "email", saved.getEmail(),
                "role", saved.getRole()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        return repo.findByUsername(req.username())
                .filter(u -> encoder.matches(req.password(), u.getPassword()))
                .map(u -> ResponseEntity.ok(Map.of(
                        "token", jwtService.generateToken(u.getId(), u.getUsername(), u.getRole()),
                        "userId", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "role", u.getRole()
                )))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials")));
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String authHeader) {
        try {
            Claims claims = jwtService.parseToken(authHeader.replace("Bearer ", ""));
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "username", claims.getSubject(),
                    "role", claims.get("role"),
                    "userId", claims.get("userId")
            ));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false, "error", "Invalid token"));
        }
    }

    @RestControllerAdvice
    static class GlobalErrors {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
            Map<String, String> details = new HashMap<>();
            ex.getBindingResult().getFieldErrors().forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("error", "Validation failed", "details", details));
        }
    }
}
