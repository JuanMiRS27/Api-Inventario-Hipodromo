package com.example.apiinventario.race.infrastructure.web.dto;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;
import com.example.apiinventario.race.infrastructure.persistence.entity.RaceStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record RaceResponse(
        Long id,
        String name,
        String description,
        DistanceType distanceType,
        TrackType trackType,
        Integer maxParticipants,
        Long enrolledCount,
        RaceStatus status,
        BigDecimal prizeFirst,
        BigDecimal prizeSecond,
        BigDecimal prizeThird,
        boolean visibleInMarketplace,
        Long createdByUserId,
        String createdByUsername,
        OffsetDateTime createdAt,
        List<RaceRegistrationResponse> participants,
        RaceResultResponse result
) {
}
