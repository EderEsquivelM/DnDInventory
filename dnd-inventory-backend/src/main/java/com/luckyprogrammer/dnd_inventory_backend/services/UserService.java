package com.luckyprogrammer.dnd_inventory_backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.ChangePasswordRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateUserRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateUserRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.UserResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.User;
import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;
import com.luckyprogrammer.dnd_inventory_backend.enums.Role;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.DuplicateResourceException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.UserMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.UserRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.UserSpecifications;
import com.luckyprogrammer.dnd_inventory_backend.utils.PaginationUtils;

@Service
public class UserService {

    private static final String AUDIT_SERVICE = "USER";
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "username", "role", "enable", "createdAt", "updatedAt");

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile(Long currentUserId) {
        return userMapper.toResponse(findUserOrThrow(currentUserId));
    }

    @Transactional
    public void changeOwnPassword(Long currentUserId, ChangePasswordRequest request) {
        User user = findUserOrThrow(currentUserId);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidOperationException("La contraseña actual es incorrecta.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new InvalidOperationException("La nueva contraseña debe ser diferente a la actual.");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        auditLogService.record(
                AuditOperation.UPDATE,
                AUDIT_SERVICE,
                user.getId(),
                "Contraseña actualizada por el propio usuario: '" + user.getUsername() + "'");
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(
            String username,
            Role role,
            Boolean enable,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
        return userRepository
                .findAll(UserSpecifications.withFilters(username, role, enable), pageable)
                .map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserOrThrow(id));
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedUsername = request.username().trim();
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateResourceException("Ya existe un usuario con el nombre '" + normalizedUsername + "'.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setEnable(request.enable() != null ? request.enable() : true);

        User savedUser = userRepository.save(user);

        auditLogService.record(
                AuditOperation.CREATE,
                AUDIT_SERVICE,
                savedUser.getId(),
                "Usuario creado: '" + savedUser.getUsername() + "' (role=" + savedUser.getRole() + ")");

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request, Long actorUserId) {
        User existing = findUserOrThrow(id);
        List<String> changes = new ArrayList<>();

        if (request.username() != null) {
            String normalizedUsername = request.username().trim();
            if (normalizedUsername.isBlank()) {
                throw new InvalidOperationException("El nombre de usuario no puede estar vacío.");
            }
            if (!normalizedUsername.equals(existing.getUsername())) {
                if (userRepository.existsByUsernameIgnoreCaseAndIdNot(normalizedUsername, id)) {
                    throw new DuplicateResourceException(
                            "Ya existe un usuario con el nombre '" + normalizedUsername + "'.");
                }
                existing.setUsername(normalizedUsername);
                changes.add("username");
            }
        }

        if (request.role() != null && request.role() != existing.getRole()) {
            if (existing.getId().equals(actorUserId)) {
                throw new InvalidOperationException("No puedes cambiar tu propio rol.");
            }
            if (existing.getRole() == Role.ADMIN && existing.isEnable() && request.role() != Role.ADMIN) {
                ensureAnotherActiveAdminExists();
            }
            existing.setRole(request.role());
            changes.add("role=" + request.role());
        }

        if (request.password() != null) {
            if (request.password().isBlank()) {
                throw new InvalidOperationException("La contraseña no puede estar vacía.");
            }
            existing.setPassword(passwordEncoder.encode(request.password()));
            changes.add("password");
        }

        if (changes.isEmpty()) {
            return userMapper.toResponse(existing);
        }

        User savedUser = userRepository.save(existing);

        auditLogService.record(
                AuditOperation.UPDATE,
                AUDIT_SERVICE,
                savedUser.getId(),
                "Usuario actualizado: '" + savedUser.getUsername() + "' (campos: " + String.join(", ", changes) + ")");

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse toggleUser(Long id, Long actorUserId) {
        User existing = findUserOrThrow(id);

        if (existing.isEnable()) {
            if (existing.getId().equals(actorUserId)) {
                throw new InvalidOperationException("No puedes desactivar tu propia cuenta.");
            }
            if (existing.getRole() == Role.ADMIN) {
                ensureAnotherActiveAdminExists();
            }
        }

        existing.setEnable(!existing.isEnable());
        User savedUser = userRepository.save(existing);

        String status = savedUser.isEnable() ? "activado" : "desactivado";
        auditLogService.record(
                AuditOperation.TOGGLE,
                AUDIT_SERVICE,
                savedUser.getId(),
                "Usuario " + status + ": '" + savedUser.getUsername() + "' (enable=" + savedUser.isEnable() + ")");

        return userMapper.toResponse(savedUser);
    }

    private void ensureAnotherActiveAdminExists() {
        if (userRepository.countByRoleAndEnableTrue(Role.ADMIN) <= 1) {
            throw new InvalidOperationException(
                    "Debe permanecer al menos un administrador activo en el sistema.");
        }
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

}