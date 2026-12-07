package com.luckyprogrammer.dnd_inventory_backend.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.ChangePasswordRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateUserRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateUserRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.UserResponse;
import com.luckyprogrammer.dnd_inventory_backend.enums.Role;
import com.luckyprogrammer.dnd_inventory_backend.security.SecurityUser;
import com.luckyprogrammer.dnd_inventory_backend.services.UserService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;

@Hidden
@RestController
@RequestMapping("/dnd/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(userService.getCurrentUserProfile(currentUser.getId()));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changeOwnPassword(currentUser.getId(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enable,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        return ResponseEntity.ok(userService.searchUsers(username, role, enable, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(userService.updateUser(id, request, currentUser.getId()));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<UserResponse> toggleUser(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(userService.toggleUser(id, currentUser.getId()));
    }
}