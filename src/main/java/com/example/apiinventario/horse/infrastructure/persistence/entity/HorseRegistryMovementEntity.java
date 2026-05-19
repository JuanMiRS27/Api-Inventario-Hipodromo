package com.example.apiinventario.horse.infrastructure.persistence.entity;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "horse_registry_movement")
public class HorseRegistryMovementEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "horse_id", nullable = false)
    private HorseEntity horse;

    @Column(name = "movement_type", nullable = false, length = 20)
    private String movementType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 220)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_user_id", nullable = false)
    private AccessUserEntity performedBy;

    @Column(name = "movement_date", nullable = false)
    private OffsetDateTime movementDate;
}
