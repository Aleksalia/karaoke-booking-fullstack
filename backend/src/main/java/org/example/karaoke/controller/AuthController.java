package org.example.karaoke.controller;

import org.example.karaoke.dto.CreateUserRequest;
import org.example.karaoke.dto.LoginRequest;
import org.example.karaoke.dto.UserDto;
import org.example.karaoke.entity.User;
import org.example.karaoke.security.TokenExtractor;
import org.example.karaoke.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final TokenExtractor tokenExtractor;


    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public UserDto register(@Valid @RequestBody CreateUserRequest request) {
        return authService.register(request);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(@AuthenticationPrincipal User currentUser, HttpServletRequest request) {
        String token = tokenExtractor.extractToken(request);
        authService.logout(currentUser, token);
        return Map.of("message", "Logged out successfully");
    }
}
