package com.example.apiinventario.horse.infrastructure.persistence;

import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseRegistryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataHorseRegistryMovementRepository extends JpaRepository<HorseRegistryMovementEntity, Long> {
    List<HorseRegistryMovementEntity> findAllByOrderByMovementDateDesc();
}
