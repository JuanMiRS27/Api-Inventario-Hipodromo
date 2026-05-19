package com.example.apiinventario.race.infrastructure.web.dto;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateRaceRequest(
        @NotBlank @Size(max = 140) String name,
        @NotBlank @Size(max = 500) String description,
        @NotNull DistanceType distanceType,
        @NotNull TrackType trackType,
        @NotNull @Min(2) @Max(40) Integer maxParticipants,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal prizeFirst,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal prizeSecond,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal prizeThird
) {
}
