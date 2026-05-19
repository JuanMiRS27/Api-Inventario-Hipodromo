package com.example.apiinventario.horse.infrastructure.persistence;

import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataHorseRepository extends JpaRepository<HorseEntity, Long> {
    boolean existsByIdAndCreatedById(Long id, Long createdById);

    @Modifying
    @Query(
            value = "update horse set created_by_user_id = :newUserId where created_by_user_id = :oldUserId",
            nativeQuery = true
    )
    int reassignOwner(@Param("oldUserId") Long oldUserId, @Param("newUserId") Long newUserId);
}
