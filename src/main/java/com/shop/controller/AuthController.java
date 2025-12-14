package com.shop.controller;

import com.shop.dto.*;
import com.shop.model.Role;
import com.shop.model.User;
import com.shop.repository.UserRepository;
import com.shop.security.JwtService;
import com.shop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        User u = User.builder()
                .username(req.getUsername())
                .password(req.getPassword())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .role(Role.USER)
                .off(false)
                .build();
        User saved = userService.registerUser(u);
        String token = jwtService.generateToken(saved);
        return AuthResponse.builder()
                .token(token)
                .user(toUserResponse(saved))
                .build();
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        User principal = (User) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        return AuthResponse.builder()
                .token(token)
                .user(toUserResponse(principal))
                .build();
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new IllegalArgumentException("Not authenticated");
        }
        String username = authentication.getName();
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toUserResponse(u);
    }

    private static UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .off(u.isOff())
                .role(u.getRole())
                .build();
    }
}
