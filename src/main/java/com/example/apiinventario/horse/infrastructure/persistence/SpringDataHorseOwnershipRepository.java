package com.example.apiinventario.horse.infrastructure.persistence;

import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseOwnershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataHorseOwnershipRepository extends JpaRepository<HorseOwnershipEntity, Long> {
    Optional<HorseOwnershipEntity> findByHorse_Id(Long horseId);

    Optional<HorseOwnershipEntity> findByHorse_IdAndOwner_Id(Long horseId, Long ownerUserId);

    List<HorseOwnershipEntity> findByOwner_IdOrderByAcquiredAtDesc(Long ownerUserId);
}
