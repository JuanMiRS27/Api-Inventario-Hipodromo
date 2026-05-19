package com.example.apiinventario.race.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record RegisterHorseInRaceRequest(
        @NotNull Long horseId
) {
}
