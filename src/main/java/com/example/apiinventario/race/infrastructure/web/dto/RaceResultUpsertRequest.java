package com.example.apiinventario.race.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record RaceResultUpsertRequest(
        @NotNull Long firstHorseId,
        Long secondHorseId,
        Long thirdHorseId
) {
}
