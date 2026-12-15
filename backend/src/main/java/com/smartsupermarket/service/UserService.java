package com.smartsupermarket.service;

import com.smartsupermarket.dto.RegisterRequest;
import com.smartsupermarket.dto.UserDto;
import com.smartsupermarket.entity.Role;
import com.smartsupermarket.entity.User;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.RoleRepository;
import com.smartsupermarket.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return toDto(user);
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    @Transactional
    public UserDto createUser(RegisterRequest request, String currentUsername, String ipAddress) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String fullName = request.getFullName().trim();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username already in use: " + username);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        String roleName = request.getRoleName();
        if (roleName != null && !roleName.isBlank()) {
            roleName = roleName.trim().toUpperCase();
            if (!roleName.startsWith("ROLE_")) {
                roleName = "ROLE_" + roleName;
            }
        } else {
            roleName = "ROLE_STAFF";
        }

        final String targetRoleName = roleName;
        Role role = roleRepository.findByRoleName(targetRoleName)
                .orElseGet(() -> roleRepository.save(new Role(targetRoleName)));

        User user = new User(
                username,
                email,
                passwordEncoder.encode(request.getPassword()),
                fullName,
                role
        );
        User saved = userRepository.save(user);

        auditLogService.logAction(null, currentUsername, "USER_CREATED", "USER", saved.getId().toString(),
                "Created user " + saved.getUsername() + " with role " + role.getRoleName(), ipAddress);

        return toDto(saved);
    }

    @Transactional
    public UserDto updateUserRole(Long userId, String newRoleName, String currentUsername, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (!newRoleName.startsWith("ROLE_")) {
            newRoleName = "ROLE_" + newRoleName;
        }

        final String targetRoleName = newRoleName;
        Role role = roleRepository.findByRoleName(targetRoleName)
                .orElseGet(() -> roleRepository.save(new Role(targetRoleName)));

        user.setRole(role);
        User updated = userRepository.save(user);

        auditLogService.logAction(null, currentUsername, "USER_ROLE_UPDATED", "USER", userId.toString(),
                "Updated user " + user.getUsername() + " role to " + newRoleName, ipAddress);

        return toDto(updated);
    }

    @Transactional
    public UserDto toggleUserActive(Long userId, String currentUsername, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setActive(!Boolean.TRUE.equals(user.getActive()));
        User updated = userRepository.save(user);

        auditLogService.logAction(null, currentUsername, "USER_STATUS_TOGGLED", "USER", userId.toString(),
                "Changed user " + user.getUsername() + " active status to " + user.getActive(), ipAddress);

        return toDto(updated);
    }

    private UserDto toDto(User user) {
        String roleStr = user.getRole() != null ? user.getRole().getRoleName().replace("ROLE_", "") : "STAFF";
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                roleStr,
                user.getActive(),
                user.getCreatedAt()
        );
    }
}
