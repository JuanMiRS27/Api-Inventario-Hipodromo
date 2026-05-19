package com.example.apiinventario.horse.application;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.Horse;
import com.example.apiinventario.horse.domain.model.TrackType;
import com.example.apiinventario.horse.domain.port.in.CreateHorseUseCase;
import com.example.apiinventario.horse.domain.port.in.GetHorseUseCase;
import com.example.apiinventario.horse.domain.port.out.HorseRepositoryPort;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class HorseService implements CreateHorseUseCase, GetHorseUseCase {

    private final HorseRepositoryPort horseRepositoryPort;
    private final AccessUserRepositoryPort accessUserRepositoryPort;

    public HorseService(HorseRepositoryPort horseRepositoryPort, AccessUserRepositoryPort accessUserRepositoryPort) {
        this.horseRepositoryPort = horseRepositoryPort;
        this.accessUserRepositoryPort = accessUserRepositoryPort;
    }

    @Override
    public Horse create(String name, String father, String mother, DistanceType distanceType, TrackType trackType,
                        String coatColor, LocalDate birthDate, BigDecimal unitPrice, Long createdByUserId) {
        accessUserRepositoryPort.findById(createdByUserId)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + createdByUserId));
        Horse horse = new Horse(null, name, father, mother, distanceType, trackType, coatColor, birthDate, unitPrice,
                createdByUserId, OffsetDateTime.now());
        return horseRepositoryPort.save(horse);
    }

    @Override
    public List<Horse> getAll() {
        return horseRepositoryPort.findAll();
    }
}
