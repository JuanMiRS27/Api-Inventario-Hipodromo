package com.example.apiinventario.race.infrastructure.persistence;

import com.example.apiinventario.race.infrastructure.persistence.entity.RaceRegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataRaceRegistrationRepository extends JpaRepository<RaceRegistrationEntity, Long> {
    long countByRace_Id(Long raceId);

    boolean existsByRace_IdAndHorse_Id(Long raceId, Long horseId);

    List<RaceRegistrationEntity> findByRace_IdOrderByRegisteredAtAsc(Long raceId);
}
