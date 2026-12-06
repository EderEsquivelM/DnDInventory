package com.luckyprogrammer.dnd_inventory_backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.LoginRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.AuthResponse;
import com.luckyprogrammer.dnd_inventory_backend.services.AuthService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
@Hidden
@RestController
@RequestMapping("/dnd/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}