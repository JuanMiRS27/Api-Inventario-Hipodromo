package com.example.apiinventario.horse.domain.port.out;

import com.example.apiinventario.horse.domain.model.Horse;

import java.util.List;

public interface HorseRepositoryPort {
    Horse save(Horse horse);

    List<Horse> findAll();
}
