package com.example.apiinventario.horse.infrastructure.web.dto;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record HorseResponse(
        Long id,
        String name,
        String father,
        String mother,
        DistanceType preferredDistance,
        TrackType preferredTrack,
        String coatColor,
        LocalDate birthDate,
        BigDecimal unitPrice,
        boolean hasPhoto,
        String photoUrl,
        Long createdByUserId,
        OffsetDateTime createdAt
) {
}
