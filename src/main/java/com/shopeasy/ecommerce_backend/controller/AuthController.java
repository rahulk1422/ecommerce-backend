package com.shopeasy.ecommerce_backend.controller;

import com.shopeasy.ecommerce_backend.dto.RegisterRequest;
import com.shopeasy.ecommerce_backend.dto.UserResponse;
import com.shopeasy.ecommerce_backend.entity.Role;
import com.shopeasy.ecommerce_backend.entity.User;
import com.shopeasy.ecommerce_backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
}
