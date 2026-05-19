package com.example.apiinventario.horse.domain.port.in;

import com.example.apiinventario.horse.domain.model.Horse;

import java.util.List;

public interface GetHorseUseCase {
    List<Horse> getAll();
}
