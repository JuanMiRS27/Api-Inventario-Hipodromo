package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.store.infrastructure.persistence.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataInventoryMovementRepository extends JpaRepository<InventoryMovementEntity, Long> {
    @Modifying
    @Query("delete from InventoryMovementEntity m where m.product.id = :productId")
    void deleteAllByProductId(@Param("productId") Long productId);

    @Modifying
    @Query(
            value = "update inventory_movement set performed_by_user_id = :newUserId where performed_by_user_id = :oldUserId",
            nativeQuery = true
    )
    int reassignUser(@Param("oldUserId") Long oldUserId, @Param("newUserId") Long newUserId);
}
