package com.example.apiinventario.race.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record RaceRegistrationResponse(
        Long registrationId,
        Long horseId,
        String horseName,
        boolean horseHasPhoto,
        String horsePhotoUrl,
        Long ownerUserId,
        String ownerUsername,
        OffsetDateTime registeredAt
) {
}
