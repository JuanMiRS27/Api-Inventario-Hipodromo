package com.example.apiinventario.race.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RaceResultResponse(
        Long firstHorseId,
        String firstHorseName,
        BigDecimal awardedFirst,
        Long secondHorseId,
        String secondHorseName,
        BigDecimal awardedSecond,
        Long thirdHorseId,
        String thirdHorseName,
        BigDecimal awardedThird,
        Long recordedByUserId,
        OffsetDateTime recordedAt
) {
}
