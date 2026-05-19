package com.example.apiinventario.horse.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.domain.port.in.CreateHorseUseCase;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRepository;
import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
import com.example.apiinventario.horse.infrastructure.web.dto.CreateHorseRequest;
import com.example.apiinventario.horse.infrastructure.web.dto.HorseResponse;
import com.example.apiinventario.horse.infrastructure.web.dto.UpdateHorseRequest;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/horses")
public class HorseController {

    private final CreateHorseUseCase createUseCase;
    private final SpringDataHorseRepository horseRepository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final AuditLogService auditLogService;

    public HorseController(CreateHorseUseCase createUseCase,
                           SpringDataHorseRepository horseRepository,
                           SpringDataAccessUserRepository accessUserRepository,
                           AuditLogService auditLogService) {
        this.createUseCase = createUseCase;
        this.horseRepository = horseRepository;
        this.accessUserRepository = accessUserRepository;
        this.auditLogService = auditLogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HorseResponse create(@Valid @RequestBody CreateHorseRequest request, Authentication authentication) {
        var horse = createUseCase.create(
                request.name(),
                request.father(),
                request.mother(),
                request.preferredDistance(),
                request.preferredTrack(),
                request.coatColor(),
                request.birthDate(),
                request.unitPrice(),
                request.createdByUserId()
        );
        auditLogService.log(authentication, "CREAR", "CABALLO", horse.id(), "Registro de caballo " + horse.name());
        return toResponse(horse);
    }

    @GetMapping
    public List<HorseResponse> getAll() {
        return horseRepository.findAll().stream().map(this::toResponseEntity).toList();
    }

    @PutMapping("/{id}")
    @Transactional
    public HorseResponse update(@PathVariable Long id,
                                @Valid @RequestBody UpdateHorseRequest request,
                                Authentication authentication) {
        HorseEntity horse = horseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + id));
        ensureCanManageHorse(authentication, horse);

        horse.setName(request.name());
        horse.setFather(request.father());
        horse.setMother(request.mother());
        horse.setPreferredDistance(request.preferredDistance());
        horse.setPreferredTrack(request.preferredTrack());
        horse.setCoatColor(request.coatColor());
        horse.setBirthDate(request.birthDate());
        horse.setUnitPrice(request.unitPrice());
        HorseEntity saved = horseRepository.save(horse);
        auditLogService.log(authentication, "EDITAR", "CABALLO", saved.getId(), "Actualizacion de datos");
        return toResponseEntity(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        HorseEntity horse = horseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + id));
        ensureCanManageHorse(authentication, horse);
        horseRepository.delete(horse);
        auditLogService.log(authentication, "ELIMINAR", "CABALLO", id, "Eliminacion de caballo");
    }

    @PostMapping("/{id}/photo")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Transactional
    public HorseResponse uploadPhoto(@PathVariable Long id,
                                     @RequestParam("file") MultipartFile file,
                                     Authentication authentication) throws Exception {
        HorseEntity horse = horseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + id));
        ensureCanManageHorse(authentication, horse);
        if (file.isEmpty()) {
            throw new BusinessException("Debes enviar una imagen");
        }
        horse.setPhoto(file.getBytes());
        horse.setPhotoContentType(file.getContentType());
        horse.setPhotoFileName(file.getOriginalFilename());
        HorseEntity saved = horseRepository.save(horse);
        auditLogService.log(authentication, "SUBIR_FOTO", "CABALLO", saved.getId(), "Carga de foto " + file.getOriginalFilename());
        return toResponseEntity(saved);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        HorseEntity horse = horseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Caballo no encontrado con id " + id));
        if (horse.getPhoto() == null || horse.getPhoto().length == 0) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = horse.getPhotoContentType() != null
                ? MediaType.parseMediaType(horse.getPhotoContentType())
                : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + horse.getPhotoFileName() + "\"")
                .body(horse.getPhoto());
    }

    private void ensureCanManageHorse(Authentication authentication, HorseEntity horse) {
        AccessUserEntity currentUser = accessUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"));
        if (currentUser.getRole() == UserRole.OPERADOR && !currentUser.getId().equals(horse.getCreatedBy().getId())) {
            throw new BusinessException("No tienes permisos para modificar o eliminar este caballo");
        }
    }

    private HorseResponse toResponse(com.example.apiinventario.horse.domain.model.Horse horse) {
        return new HorseResponse(
                horse.id(),
                horse.name(),
                horse.father(),
                horse.mother(),
                horse.preferredDistance(),
                horse.preferredTrack(),
                horse.coatColor(),
                horse.birthDate(),
                horse.unitPrice(),
                false,
                "/api/v1/horses/" + horse.id() + "/photo",
                horse.createdByUserId(),
                horse.createdAt()
        );
    }

    private HorseResponse toResponseEntity(HorseEntity horse) {
        return new HorseResponse(
                horse.getId(),
                horse.getName(),
                horse.getFather(),
                horse.getMother(),
                horse.getPreferredDistance(),
                horse.getPreferredTrack(),
                horse.getCoatColor(),
                horse.getBirthDate(),
                horse.getUnitPrice(),
                horse.getPhoto() != null && horse.getPhoto().length > 0,
                "/api/v1/horses/" + horse.getId() + "/photo",
                horse.getCreatedBy().getId(),
                horse.getCreatedAt()
        );
    }
}
