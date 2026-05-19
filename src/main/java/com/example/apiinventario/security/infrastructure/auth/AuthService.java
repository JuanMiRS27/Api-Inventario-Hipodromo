package com.example.apiinventario.security.infrastructure.auth;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.infrastructure.auth.dto.AuthResponse;
import com.example.apiinventario.security.infrastructure.auth.dto.LoginRequest;
import com.example.apiinventario.security.infrastructure.auth.dto.RegisterRequest;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class AuthService {

    private final SpringDataAccessUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(SpringDataAccessUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new BusinessException("Ya existe un usuario con ese email");
        });
        userRepository.findByUsername(request.username()).ifPresent(u -> {
            throw new BusinessException("Ya existe un usuario con ese username");
        });
        AccessUserEntity user = new AccessUserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        user.setActive(true);
        user.setCreatedAt(OffsetDateTime.now());
        AccessUserEntity saved = userRepository.save(user);
        return buildResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        AccessUserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Credenciales inválidas"));
        return buildResponse(user);
    }

    public AuthResponse me(String email) {
        AccessUserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado"));
        return buildResponse(user);
    }

    private AuthResponse buildResponse(AccessUserEntity user) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
