package com.luckyprogrammer.dnd_inventory_backend.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.LoginRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.AuthResponse;
import com.luckyprogrammer.dnd_inventory_backend.security.JwtService;
import com.luckyprogrammer.dnd_inventory_backend.security.SecurityUser;

@Service
public class AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username().trim(),
                        request.password()));

        if (!(authentication.getPrincipal() instanceof SecurityUser securityUser)) {
            throw new IllegalStateException("El principal autenticado no corresponde a SecurityUser.");
        }

        String token = jwtService.generateToken(securityUser);
        long expiresInSeconds = jwtService.getExpirationMs() / 1000;

        return new AuthResponse(
                token,
                TOKEN_TYPE,
                expiresInSeconds,
                new AuthResponse.AuthUserSummary(
                        securityUser.getId(),
                        securityUser.getUsername(),
                        securityUser.getRole()));
    }
}