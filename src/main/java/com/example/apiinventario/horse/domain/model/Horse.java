package com.example.apiinventario.horse.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record Horse(
        Long id,
        String name,
        String father,
        String mother,
        DistanceType preferredDistance,
        TrackType preferredTrack,
        String coatColor,
        LocalDate birthDate,
        BigDecimal unitPrice,
        Long createdByUserId,
        OffsetDateTime createdAt
) {
}
