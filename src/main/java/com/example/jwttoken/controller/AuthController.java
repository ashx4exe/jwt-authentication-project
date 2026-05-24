package com.example.jwttoken.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.jwttoken.dto.AuthRequest;
import com.example.jwttoken.dto.AuthResponse;
import com.example.jwttoken.models.User;
import com.example.jwttoken.repository.UserRepository;
import com.example.jwttoken.security.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // SIGNUP API
    @PostMapping("/signup")
    public String signup(@RequestBody AuthRequest request) {

        User user = new User();

        user.setUsername(request.getUsername());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        userRepository.save(user);

        return "User Registered Successfully";
    }

    // SIGNIN API
    @PostMapping("/signin")
    public AuthResponse signin(@RequestBody AuthRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new RuntimeException("Invalid Password");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return new AuthResponse(token);
    }

    // PROTECTED TEST API
    @GetMapping("/hello")
    public String hello() {

        return "JWT Token Working Successfully";
    }
}