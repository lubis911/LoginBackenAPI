package com.example.loginbackend.login_backend.controller;

import com.example.loginbackend.login_backend.dto.RegisterRequest;
import com.example.loginbackend.login_backend.dto.LoginRequest;
import com.example.loginbackend.login_backend.entity.User;
import com.example.loginbackend.login_backend.repository.UserRepository;
import com.example.loginbackend.login_backend.security.JwtUtils;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    // ✅ REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email already exists")
            );
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of("message", "User registered successfully")
        );
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔍 DEBUG
        System.out.println("EMAIL DB: " + user.getEmail());
        System.out.println("INPUT EMAIL: " + request.getEmail());
        System.out.println("INPUT PASS: " + request.getPassword());

        boolean match = passwordEncoder.matches(request.getPassword(), user.getPassword());
        System.out.println("MATCH: " + match);

        // ❌ Password salah
        if (!match) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Invalid email or password")
            );
        }

        // ✅ Generate JWT
        String token = jwtUtils.generateToken(user.getEmail());

        // 🔍 DEBUG TOKEN
        System.out.println("TOKEN: " + token);

        // ✅ Return token
        return ResponseEntity.ok().body(
                Map.of(
                        "accessToken", token,
                        "email", user.getEmail()
                )
        );
    }
}