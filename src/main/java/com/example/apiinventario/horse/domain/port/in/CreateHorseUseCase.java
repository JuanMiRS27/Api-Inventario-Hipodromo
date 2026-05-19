package com.example.apiinventario.horse.domain.port.in;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.Horse;
import com.example.apiinventario.horse.domain.model.TrackType;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CreateHorseUseCase {
    Horse create(String name, String father, String mother, DistanceType distanceType, TrackType trackType,
                 String coatColor, LocalDate birthDate, BigDecimal unitPrice, Long createdByUserId);
}
