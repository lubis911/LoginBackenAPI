package com.example.loginbackend.login_backend.controller;

import com.example.loginbackend.login_backend.dto.ProfileResponse;
import com.example.loginbackend.login_backend.entity.User;
import com.example.loginbackend.login_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/profile")
    public ProfileResponse getProfile(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new ProfileResponse(user.getId(), user.getEmail());
    }
}