package com.example.apiinventario.horse.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseOwnershipRepository;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRepository;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseOwnershipEntity;
import com.example.apiinventario.horse.infrastructure.web.dto.OwnedHorseResponse;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/horses")
public class HorseOwnershipController {

    private final SpringDataHorseOwnershipRepository ownershipRepository;
    private final SpringDataHorseRepository horseRepository;
    private final SpringDataAccessUserRepository userRepository;
    private final AuditLogService auditLogService;

    public HorseOwnershipController(SpringDataHorseOwnershipRepository ownershipRepository,
                                    SpringDataHorseRepository horseRepository,
                                    SpringDataAccessUserRepository userRepository,
                                    AuditLogService auditLogService) {
        this.ownershipRepository = ownershipRepository;
        this.horseRepository = horseRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/owned")
    public List<OwnedHorseResponse> getOwned(Authentication authentication) {
        AccessUserEntity current = currentUser(authentication);
        return ownershipRepository.findByOwner_IdOrderByAcquiredAtDesc(current.getId())
                .stream()
                .map(this::toOwnedResponse)
                .toList();
    }

    @PostMapping("/{horseId}/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public OwnedHorseResponse purchaseHorse(@PathVariable Long horseId, Authentication authentication) {
        AccessUserEntity buyer = currentUser(authentication);
        HorseEntity horse = horseRepository.findById(horseId)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + horseId));

        HorseOwnershipEntity ownership = ownershipRepository.findByHorse_Id(horseId)
                .orElseGet(() -> {
                    HorseOwnershipEntity created = new HorseOwnershipEntity();
                    created.setHorse(horse);
                    created.setAcquiredType("CREACION");
                    created.setAcquiredAt(horse.getCreatedAt());
                    created.setAcquiredPrice(horse.getUnitPrice());
                    created.setOwner(horse.getCreatedBy());
                    created.setAcquiredFrom(null);
                    return created;
                });

        if (ownership.getOwner().getId().equals(buyer.getId())) {
            throw new BusinessException("Ya eres propietario de este caballo");
        }

        AccessUserEntity previousOwner = ownership.getOwner();
        ownership.setOwner(buyer);
        ownership.setAcquiredFrom(previousOwner);
        ownership.setAcquiredType("COMPRA");
        ownership.setAcquiredPrice(horse.getUnitPrice());
        ownership.setAcquiredAt(OffsetDateTime.now());
        HorseOwnershipEntity saved = ownershipRepository.save(ownership);

        auditLogService.log(authentication, "COMPRAR", "CABALLO", horseId,
                "Compra de caballo " + horse.getName() + " por " + amount(horse.getUnitPrice()) + " USD");
        return toOwnedResponse(saved);
    }

    private AccessUserEntity currentUser(Authentication authentication) {
        if (authentication == null) {
            throw new BusinessException("Usuario no autenticado");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"));
    }

    private String amount(BigDecimal n) {
        return n == null ? "0.00" : n.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private OwnedHorseResponse toOwnedResponse(HorseOwnershipEntity o) {
        HorseEntity horse = o.getHorse();
        return new OwnedHorseResponse(
                o.getId(),
                horse.getId(),
                horse.getName(),
                horse.getFather(),
                horse.getMother(),
                horse.getPreferredDistance().name(),
                horse.getPreferredTrack().name(),
                horse.getCoatColor(),
                horse.getUnitPrice(),
                horse.getPhoto() != null && horse.getPhoto().length > 0,
                "/api/v1/horses/" + horse.getId() + "/photo",
                o.getOwner().getId(),
                o.getOwner().getUsername(),
                o.getAcquiredType(),
                o.getAcquiredPrice(),
                o.getAcquiredAt()
        );
    }
}
