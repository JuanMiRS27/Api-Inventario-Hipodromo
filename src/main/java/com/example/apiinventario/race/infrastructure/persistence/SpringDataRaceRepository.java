package com.example.apiinventario.race.infrastructure.persistence;

import com.example.apiinventario.race.infrastructure.persistence.entity.RaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRaceRepository extends JpaRepository<RaceEntity, Long> {
}
