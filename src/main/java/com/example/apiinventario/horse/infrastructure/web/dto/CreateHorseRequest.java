package com.example.apiinventario.horse.infrastructure.web.dto;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateHorseRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String father,
        @NotBlank @Size(max = 100) String mother,
        @NotNull DistanceType preferredDistance,
        @NotNull TrackType preferredTrack,
        @NotBlank @Size(max = 60) String coatColor,
        LocalDate birthDate,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
        @NotNull Long createdByUserId
) {
}
