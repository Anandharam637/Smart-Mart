package com.smartsupermarket.service;

import com.smartsupermarket.dto.AuthRequest;
import com.smartsupermarket.dto.AuthResponse;
import com.smartsupermarket.dto.RegisterRequest;
import com.smartsupermarket.dto.UserDto;
import com.smartsupermarket.entity.Role;
import com.smartsupermarket.entity.User;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.exception.UnauthorizedException;
import com.smartsupermarket.repository.RoleRepository;
import com.smartsupermarket.repository.UserRepository;
import com.smartsupermarket.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditLogService auditLogService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            AuditLogService auditLogService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse login(AuthRequest request, String ipAddress) {
        try {
            String identifier = request.getUsername() != null ? request.getUsername().trim() : "";
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);

            User user = userRepository.findByUsernameIgnoreCase(identifier)
                    .or(() -> userRepository.findByEmailIgnoreCase(identifier))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + identifier));

            String roleName = user.getRole() != null ? user.getRole().getRoleName().replace("ROLE_", "") : "STAFF";

            auditLogService.logAction(user, user.getUsername(), "LOGIN", "AUTH", user.getId().toString(),
                    "User successfully logged in with role " + roleName, ipAddress);

            return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), roleName);
        } catch (Exception ex) {
            throw new UnauthorizedException("Invalid username or password");
        }
    }

    @Transactional
    public UserDto register(RegisterRequest request, String ipAddress) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already in use: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        String roleName = request.getRoleName();
        if (roleName != null && !roleName.startsWith("ROLE_")) {
            roleName = "ROLE_" + roleName;
        } else if (roleName == null) {
            roleName = "ROLE_STAFF";
        }

        final String targetRoleName = roleName;
        Role role = roleRepository.findByRoleName(targetRoleName)
                .orElseGet(() -> roleRepository.save(new Role(targetRoleName)));

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                role
        );

        User savedUser = userRepository.save(user);

        auditLogService.logAction(savedUser, savedUser.getUsername(), "USER_CREATED", "USER", savedUser.getId().toString(),
                "Registered new user " + savedUser.getUsername() + " with role " + role.getRoleName(), ipAddress);

        return new UserDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getRole().getRoleName().replace("ROLE_", ""),
                savedUser.getActive(),
                savedUser.getCreatedAt()
        );
    }
}
