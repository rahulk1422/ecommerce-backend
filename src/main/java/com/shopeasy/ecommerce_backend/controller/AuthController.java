package com.shopeasy.ecommerce_backend.controller;

import com.shopeasy.ecommerce_backend.dto.LoginRequest;
import com.shopeasy.ecommerce_backend.dto.RegisterRequest;
import com.shopeasy.ecommerce_backend.dto.UserResponse;
import com.shopeasy.ecommerce_backend.entity.Role;
import com.shopeasy.ecommerce_backend.entity.User;
import com.shopeasy.ecommerce_backend.repository.UserRepository;
import com.shopeasy.ecommerce_backend.security.JwtService;
import io.jsonwebtoken.Jwt;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopeasy.ecommerce_backend.dto.AuthResponse;
import com.shopeasy.ecommerce_backend.dto.LoginRequest;
import com.shopeasy.ecommerce_backend.security.JwtService;
import java.util.Optional;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){
        String email = request.email().trim().toLowerCase();

        if(userRepository.existsByEmail(email)){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("email", "This email is already registered"));
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);

        User saved = userRepository.save(user);

        UserResponse response = new UserResponse(
                saved.getId(), saved.getName(), saved.getEmail(),saved.getRole()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Optional<User> found = userRepository.findByEmail(email);

        if (found.isEmpty()
                || !passwordEncoder.matches(request.password(), found.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        User user = found.get();
        String token = jwtService.generateToken(user);

        UserResponse userResponse = new UserResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole());

        return ResponseEntity.ok(new AuthResponse(token, userResponse));
    }

}
