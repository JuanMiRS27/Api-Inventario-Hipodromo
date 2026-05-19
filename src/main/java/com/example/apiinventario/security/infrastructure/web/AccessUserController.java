package com.example.apiinventario.security.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.application.AccessUserService;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.domain.port.in.CreateAccessUserUseCase;
import com.example.apiinventario.security.domain.port.in.GetAccessUserUseCase;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.web.dto.AccessUserResponse;
import com.example.apiinventario.security.infrastructure.web.dto.CreateAccessUserRequest;
import com.example.apiinventario.security.infrastructure.web.dto.UpdateAccessUserRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class AccessUserController {

    private final CreateAccessUserUseCase createUseCase;
    private final GetAccessUserUseCase getUseCase;
    private final AccessUserService accessUserService;
    private final SpringDataAccessUserRepository userRepository;
    private final AuditLogService auditLogService;

    public AccessUserController(CreateAccessUserUseCase createUseCase,
                                GetAccessUserUseCase getUseCase,
                                AccessUserService accessUserService,
                                SpringDataAccessUserRepository userRepository,
                                AuditLogService auditLogService) {
        this.createUseCase = createUseCase;
        this.getUseCase = getUseCase;
        this.accessUserService = accessUserService;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccessUserResponse create(@Valid @RequestBody CreateAccessUserRequest request, Authentication authentication) {
        UserRole role = request.role() == null ? UserRole.USER : request.role();
        var user = createUseCase.create(request.username(), request.email(), request.password(), role, request.active());
        auditLogService.log(authentication, "CREAR", "USUARIO", user.id(), "Creacion de usuario " + user.username());
        return new AccessUserResponse(user.id(), user.username(), user.email(), user.role(), user.active(), user.createdAt());
    }

    @GetMapping
    public List<AccessUserResponse> getAll() {
        return getUseCase.getAll()
                .stream()
                .map(u -> new AccessUserResponse(u.id(), u.username(), u.email(), u.role(), u.active(), u.createdAt()))
                .toList();
    }

    @PutMapping("/{id}")
    public AccessUserResponse update(@PathVariable Long id,
                                     @Valid @RequestBody UpdateAccessUserRequest request,
                                     Authentication authentication) {
        var user = accessUserService.update(id, request.username(), request.email(), request.role(), request.active());
        auditLogService.log(authentication, "EDITAR", "USUARIO", user.id(), "Edicion de usuario " + user.username());
        return new AccessUserResponse(user.id(), user.username(), user.email(), user.role(), user.active(), user.createdAt());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        Long actorId = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"))
                .getId();
        accessUserService.delete(id, actorId);
        auditLogService.log(authentication, "ELIMINAR", "USUARIO", id, "Eliminacion de usuario");
    }
}
