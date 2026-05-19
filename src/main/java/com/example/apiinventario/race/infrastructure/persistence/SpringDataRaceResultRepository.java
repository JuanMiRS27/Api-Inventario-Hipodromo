package com.example.apiinventario.race.infrastructure.persistence;

import com.example.apiinventario.race.infrastructure.persistence.entity.RaceResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataRaceResultRepository extends JpaRepository<RaceResultEntity, Long> {
    Optional<RaceResultEntity> findByRace_Id(Long raceId);
}
