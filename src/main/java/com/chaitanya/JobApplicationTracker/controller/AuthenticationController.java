package com.chaitanya.JobApplicationTracker.controller;

import com.chaitanya.JobApplicationTracker.dto.LoginRequest;
import com.chaitanya.JobApplicationTracker.dto.LoginResponse;
import com.chaitanya.JobApplicationTracker.dto.RegisterRequest;
import com.chaitanya.JobApplicationTracker.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jat")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }
}