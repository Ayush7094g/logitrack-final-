package com.example.logitrack.service;

import com.example.logitrack.dto.AuthResponse;
import com.example.logitrack.dto.LoginRequest;
import com.example.logitrack.dto.RegisterRequest;
import com.example.logitrack.entity.User;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.UserRepository;
import com.example.logitrack.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Defined in SecurityConfig (Step 4)

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager; // Defined in SecurityConfig (Step 4)

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Hash password
        user.setRole(request.getRole());

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token, user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate the user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // Fetch user details
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT
            String token = jwtUtil.generateToken(user.getEmail());

            return new AuthResponse(token, user.getRole());
        } catch (Exception e) {
            // This will show us EXACTLY why it fails in the IntelliJ console
            System.out.println("Login Error: " + e.getMessage());
            throw e;
        }
    }
}