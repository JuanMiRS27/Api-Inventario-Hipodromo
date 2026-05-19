package com.example.apiinventario.race.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseOwnershipRepository;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRepository;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
import com.example.apiinventario.race.infrastructure.persistence.SpringDataRaceRegistrationRepository;
import com.example.apiinventario.race.infrastructure.persistence.SpringDataRaceRepository;
import com.example.apiinventario.race.infrastructure.persistence.SpringDataRaceResultRepository;
import com.example.apiinventario.race.infrastructure.persistence.entity.*;
import com.example.apiinventario.race.infrastructure.web.dto.*;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/races")
public class RaceController {

    private final SpringDataRaceRepository raceRepository;
    private final SpringDataRaceRegistrationRepository registrationRepository;
    private final SpringDataRaceResultRepository resultRepository;
    private final SpringDataHorseRepository horseRepository;
    private final SpringDataHorseOwnershipRepository ownershipRepository;
    private final SpringDataAccessUserRepository userRepository;
    private final AuditLogService auditLogService;

    public RaceController(SpringDataRaceRepository raceRepository,
                          SpringDataRaceRegistrationRepository registrationRepository,
                          SpringDataRaceResultRepository resultRepository,
                          SpringDataHorseRepository horseRepository,
                          SpringDataHorseOwnershipRepository ownershipRepository,
                          SpringDataAccessUserRepository userRepository,
                          AuditLogService auditLogService) {
        this.raceRepository = raceRepository;
        this.registrationRepository = registrationRepository;
        this.resultRepository = resultRepository;
        this.horseRepository = horseRepository;
        this.ownershipRepository = ownershipRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public List<RaceResponse> getAll() {
        return raceRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    @Transactional
    public RaceResponse create(@Valid @RequestBody CreateRaceRequest request, Authentication authentication) {
        AccessUserEntity current = currentUser(authentication);
        if (request.prizeFirst().compareTo(request.prizeSecond()) < 0
                || request.prizeSecond().compareTo(request.prizeThird()) < 0) {
            throw new BusinessException("El premio debe cumplir: 1er lugar >= 2do lugar >= 3er lugar");
        }
        RaceEntity race = new RaceEntity();
        race.setName(request.name().trim());
        race.setDescription(request.description().trim());
        race.setDistanceType(request.distanceType());
        race.setTrackType(request.trackType());
        race.setMaxParticipants(request.maxParticipants());
        race.setPrizeFirst(request.prizeFirst());
        race.setPrizeSecond(request.prizeSecond());
        race.setPrizeThird(request.prizeThird());
        race.setVisibleInMarketplace(true);
        race.setStatus(RaceStatus.OPEN);
        race.setCreatedBy(current);
        race.setCreatedAt(OffsetDateTime.now());
        RaceEntity saved = raceRepository.save(race);
        auditLogService.log(authentication, "CREAR", "CARRERA", saved.getId(),
                "Cronograma: " + saved.getName());
        return toResponse(saved);
    }

    @PostMapping("/{raceId}/start")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    @Transactional
    public RaceResponse startRace(@PathVariable Long raceId, Authentication authentication) {
        RaceEntity race = raceRepository.findById(raceId)
                .orElseThrow(() -> new BusinessException("Carrera no encontrada con id " + raceId));
        if (race.getStatus() == RaceStatus.FINISHED) {
            throw new BusinessException("La carrera ya está finalizada");
        }
        long enrolled = registrationRepository.countByRace_Id(raceId);
        if (enrolled <= 0) {
            throw new BusinessException("No se puede iniciar una carrera sin caballos inscritos");
        }
        race.setStatus(RaceStatus.CLOSED);
        raceRepository.save(race);
        auditLogService.log(authentication, "INICIAR", "CARRERA", raceId, "Carrera iniciada y cerrada a nuevas inscripciones");
        return toResponse(race);
    }

    @PatchMapping("/{raceId}/visibility")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    @Transactional
    public RaceResponse updateVisibility(@PathVariable Long raceId,
                                         @Valid @RequestBody UpdateRaceVisibilityRequest request,
                                         Authentication authentication) {
        RaceEntity race = raceRepository.findById(raceId)
                .orElseThrow(() -> new BusinessException("Carrera no encontrada con id " + raceId));
        race.setVisibleInMarketplace(Boolean.TRUE.equals(request.visibleInMarketplace()));
        raceRepository.save(race);
        auditLogService.log(authentication, "VISIBILIDAD", "CARRERA", raceId,
                race.isVisibleInMarketplace() ? "Visible en marketplace" : "Oculta en marketplace");
        return toResponse(race);
    }

    @PostMapping("/{raceId}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RaceResponse registerHorse(@PathVariable Long raceId,
                                      @Valid @RequestBody RegisterHorseInRaceRequest request,
                                      Authentication authentication) {
        AccessUserEntity current = currentUser(authentication);
        RaceEntity race = raceRepository.findById(raceId)
                .orElseThrow(() -> new BusinessException("Carrera no encontrada con id " + raceId));
        if (race.getStatus() != RaceStatus.OPEN) {
            throw new BusinessException("La carrera no está abierta para inscripciones");
        }
        HorseEntity horse = horseRepository.findById(request.horseId())
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + request.horseId()));
        ownershipRepository.findByHorse_IdAndOwner_Id(horse.getId(), current.getId())
                .orElseThrow(() -> new BusinessException("Solo puedes inscribir caballos de tu propiedad"));

        if (registrationRepository.existsByRace_IdAndHorse_Id(raceId, horse.getId())) {
            throw new BusinessException("Ese caballo ya está inscrito en esta carrera");
        }

        long currentCount = registrationRepository.countByRace_Id(raceId);
        if (currentCount >= race.getMaxParticipants()) {
            race.setStatus(RaceStatus.CLOSED);
            raceRepository.save(race);
            throw new BusinessException("La carrera ya alcanzó el límite de participantes");
        }

        RaceRegistrationEntity registration = new RaceRegistrationEntity();
        registration.setRace(race);
        registration.setHorse(horse);
        registration.setOwner(current);
        registration.setRegisteredAt(OffsetDateTime.now());
        registrationRepository.save(registration);

        long afterCount = registrationRepository.countByRace_Id(raceId);
        if (afterCount >= race.getMaxParticipants()) {
            race.setStatus(RaceStatus.CLOSED);
            raceRepository.save(race);
        }
        auditLogService.log(authentication, "INSCRIBIR", "CARRERA", raceId,
                "Caballo " + horse.getName() + " inscrito por " + current.getUsername());
        return toResponse(race);
    }

    @PostMapping("/{raceId}/results")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    public RaceResponse upsertResult(@PathVariable Long raceId,
                                     @Valid @RequestBody RaceResultUpsertRequest request,
                                     Authentication authentication) {
        AccessUserEntity current = currentUser(authentication);
        RaceEntity race = raceRepository.findById(raceId)
                .orElseThrow(() -> new BusinessException("Carrera no encontrada con id " + raceId));

        List<RaceRegistrationEntity> regs = registrationRepository.findByRace_IdOrderByRegisteredAtAsc(raceId);
        if (regs.isEmpty()) {
            throw new BusinessException("No se pueden registrar resultados sin caballos inscritos");
        }
        if (race.getStatus() == RaceStatus.OPEN) {
            throw new BusinessException("Debes iniciar/cerrar la carrera antes de subir resultados");
        }
        Set<Long> enrolledHorseIds = regs.stream().map(r -> r.getHorse().getId()).collect(java.util.stream.Collectors.toSet());
        validatePodium(request, enrolledHorseIds);

        HorseEntity first = horseRepository.findById(request.firstHorseId())
                .orElseThrow(() -> new BusinessException("Caballo no encontrado: " + request.firstHorseId()));
        HorseEntity second = request.secondHorseId() == null ? null : horseRepository.findById(request.secondHorseId())
                .orElseThrow(() -> new BusinessException("Caballo no encontrado: " + request.secondHorseId()));
        HorseEntity third = request.thirdHorseId() == null ? null : horseRepository.findById(request.thirdHorseId())
                .orElseThrow(() -> new BusinessException("Caballo no encontrado: " + request.thirdHorseId()));

        RaceResultEntity result = resultRepository.findByRace_Id(raceId).orElseGet(RaceResultEntity::new);
        result.setRace(race);
        result.setFirstHorse(first);
        result.setSecondHorse(second);
        result.setThirdHorse(third);
        result.setAwardedFirst(race.getPrizeFirst());
        result.setAwardedSecond(race.getPrizeSecond());
        result.setAwardedThird(race.getPrizeThird());
        result.setRecordedBy(current);
        result.setRecordedAt(OffsetDateTime.now());
        resultRepository.save(result);

        race.setStatus(RaceStatus.FINISHED);
        raceRepository.save(race);

        auditLogService.log(authentication, "RESULTADO", "CARRERA", raceId,
                "Ganador: " + first.getName());
        return toResponse(race);
    }

    private void validatePodium(RaceResultUpsertRequest request, Set<Long> enrolledHorseIds) {
        if (!enrolledHorseIds.contains(request.firstHorseId())) {
            throw new BusinessException("El caballo del 1er lugar no está inscrito en la carrera");
        }
        if (request.secondHorseId() != null && !enrolledHorseIds.contains(request.secondHorseId())) {
            throw new BusinessException("El caballo del 2do lugar no está inscrito en la carrera");
        }
        if (request.thirdHorseId() != null && !enrolledHorseIds.contains(request.thirdHorseId())) {
            throw new BusinessException("El caballo del 3er lugar no está inscrito en la carrera");
        }
        Set<Long> podium = new java.util.HashSet<>();
        podium.add(request.firstHorseId());
        if (request.secondHorseId() != null && !podium.add(request.secondHorseId())) {
            throw new BusinessException("No se puede repetir el mismo caballo en el podio");
        }
        if (request.thirdHorseId() != null && !podium.add(request.thirdHorseId())) {
            throw new BusinessException("No se puede repetir el mismo caballo en el podio");
        }
    }

    private AccessUserEntity currentUser(Authentication authentication) {
        if (authentication == null) throw new BusinessException("Usuario no autenticado");
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"));
    }

    private RaceResponse toResponse(RaceEntity race) {
        List<RaceRegistrationResponse> participants = registrationRepository.findByRace_IdOrderByRegisteredAtAsc(race.getId())
                .stream()
                .map(r -> new RaceRegistrationResponse(
                        r.getId(),
                        r.getHorse().getId(),
                        r.getHorse().getName(),
                        r.getHorse().getPhoto() != null && r.getHorse().getPhoto().length > 0,
                        "/api/v1/horses/" + r.getHorse().getId() + "/photo",
                        r.getOwner().getId(),
                        r.getOwner().getUsername(),
                        r.getRegisteredAt()
                ))
                .toList();

        RaceResultResponse result = resultRepository.findByRace_Id(race.getId())
                .map(rr -> new RaceResultResponse(
                        rr.getFirstHorse().getId(),
                        rr.getFirstHorse().getName(),
                        rr.getAwardedFirst(),
                        rr.getSecondHorse() != null ? rr.getSecondHorse().getId() : null,
                        rr.getSecondHorse() != null ? rr.getSecondHorse().getName() : null,
                        rr.getAwardedSecond(),
                        rr.getThirdHorse() != null ? rr.getThirdHorse().getId() : null,
                        rr.getThirdHorse() != null ? rr.getThirdHorse().getName() : null,
                        rr.getAwardedThird(),
                        rr.getRecordedBy().getId(),
                        rr.getRecordedAt()
                ))
                .orElse(null);

        long enrolledCount = participants.size();
        return new RaceResponse(
                race.getId(),
                race.getName(),
                race.getDescription(),
                race.getDistanceType(),
                race.getTrackType(),
                race.getMaxParticipants(),
                enrolledCount,
                race.getStatus(),
                race.getPrizeFirst(),
                race.getPrizeSecond(),
                race.getPrizeThird(),
                race.isVisibleInMarketplace(),
                race.getCreatedBy().getId(),
                race.getCreatedBy().getUsername(),
                race.getCreatedAt(),
                participants,
                result
        );
    }
}
