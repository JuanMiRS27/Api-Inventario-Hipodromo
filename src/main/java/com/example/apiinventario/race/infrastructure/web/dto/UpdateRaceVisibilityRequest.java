package com.example.apiinventario.race.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateRaceVisibilityRequest(
        @NotNull Boolean visibleInMarketplace
) {
}
