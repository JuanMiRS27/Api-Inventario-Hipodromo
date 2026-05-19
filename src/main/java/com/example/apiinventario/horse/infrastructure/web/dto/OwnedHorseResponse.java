package com.example.apiinventario.horse.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OwnedHorseResponse(
        Long ownershipId,
        Long horseId,
        String horseName,
        String father,
        String mother,
        String preferredDistance,
        String preferredTrack,
        String coatColor,
        BigDecimal unitPrice,
        boolean hasPhoto,
        String photoUrl,
        Long ownerUserId,
        String ownerUsername,
        String acquiredType,
        BigDecimal acquiredPrice,
        OffsetDateTime acquiredAt
) {
}
