package com.example.apiinventario.sales.infrastructure.persistence;

import com.example.apiinventario.sales.infrastructure.persistence.entity.SaleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataSaleRepository extends JpaRepository<SaleEntity, Long> {
    java.util.List<SaleEntity> findByCreatedBy_IdOrderBySaleDateDesc(Long createdByUserId);

    @Modifying
    @Query(
            value = "update sale set created_by_user_id = :newUserId where created_by_user_id = :oldUserId",
            nativeQuery = true
    )
    int reassignOwner(@Param("oldUserId") Long oldUserId, @Param("newUserId") Long newUserId);
}
