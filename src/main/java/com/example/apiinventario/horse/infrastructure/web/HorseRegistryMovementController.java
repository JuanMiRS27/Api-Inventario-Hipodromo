package com.example.apiinventario.horse.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRegistryMovementRepository;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRepository;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseRegistryMovementEntity;
import com.example.apiinventario.horse.infrastructure.web.dto.CreateHorseRegistryMovementRequest;
import com.example.apiinventario.horse.infrastructure.web.dto.HorseRegistryMovementResponse;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/horses/registry-movements")
public class HorseRegistryMovementController {

    private final SpringDataHorseRegistryMovementRepository movementRepository;
    private final SpringDataHorseRepository horseRepository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final AuditLogService auditLogService;

    public HorseRegistryMovementController(SpringDataHorseRegistryMovementRepository movementRepository,
                                           SpringDataHorseRepository horseRepository,
                                           SpringDataAccessUserRepository accessUserRepository,
                                           AuditLogService auditLogService) {
        this.movementRepository = movementRepository;
        this.horseRepository = horseRepository;
        this.accessUserRepository = accessUserRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public List<HorseRegistryMovementResponse> getAll() {
        return movementRepository.findAllByOrderByMovementDateDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/{horseId}")
    @ResponseStatus(HttpStatus.CREATED)
    public HorseRegistryMovementResponse register(@PathVariable Long horseId,
                                                  @Valid @RequestBody CreateHorseRegistryMovementRequest request,
                                                  Authentication authentication) {
        var horse = horseRepository.findById(horseId)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + horseId));
        var performer = accessUserRepository.findById(request.performedByUserId())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + request.performedByUserId()));

        HorseRegistryMovementEntity entity = new HorseRegistryMovementEntity();
        entity.setHorse(horse);
        entity.setMovementType(request.movementType());
        entity.setQuantity(1);
        entity.setReason(request.reason().trim());
        entity.setPerformedBy(performer);
        entity.setMovementDate(OffsetDateTime.now());
        HorseRegistryMovementEntity saved = movementRepository.save(entity);

        auditLogService.log(
                authentication,
                "REGISTRAR",
                "EJEMPLAR_MOVIMIENTO",
                saved.getId(),
                request.movementType() + " de " + horse.getName()
        );

        return toResponse(saved);
    }

    private HorseRegistryMovementResponse toResponse(HorseRegistryMovementEntity m) {
        return new HorseRegistryMovementResponse(
                m.getId(),
                m.getHorse().getId(),
                m.getHorse().getName(),
                m.getMovementType(),
                m.getQuantity(),
                m.getReason(),
                m.getPerformedBy().getId(),
                m.getPerformedBy().getUsername(),
                m.getMovementDate()
        );
    }
}
