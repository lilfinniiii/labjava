package com.example.lab11.controller;

import com.example.lab11.dto.AuthRequestDto;
import com.example.lab11.dto.AuthResponseDto;
import com.example.lab11.entity.Role;
import com.example.lab11.entity.User;
import com.example.lab11.repository.UserRepository;
import com.example.lab11.config.JwtCore;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtCore jwtCore;
    private final UserDetailsService userDetailsService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtCore jwtCore, UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtCore = jwtCore;
        this.userDetailsService = userDetailsService;
    }

    // ПУНКТ 1: Реєстрація користувача (дефолтно даємо ROLE_USER)
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody AuthRequestDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already taken!");
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // Обов'язково хешуємо!

        // Для спрощення тестування: якщо в email є слово "admin", даємо роль ADMIN
        if (dto.getEmail().contains("admin")) {
            user.setRole(Role.ROLE_ADMIN);
        } else {
            user.setRole(Role.ROLE_USER);
        }

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully!");
    }

    // ПУНКТ 2: Ендпоінт для входу, що повертає JWT
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequestDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtCore.generateToken(userDetails);

        return ResponseEntity.ok(new AuthResponseDto(token));
    }
}