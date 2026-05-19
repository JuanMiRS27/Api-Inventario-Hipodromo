package com.example.apiinventario.horse.infrastructure.persistence.entity;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "horse_ownership")
public class HorseOwnershipEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "horse_id", nullable = false, unique = true)
    private HorseEntity horse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private AccessUserEntity owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acquired_from_user_id")
    private AccessUserEntity acquiredFrom;

    @Column(name = "acquired_type", nullable = false, length = 20)
    private String acquiredType;

    @Column(name = "acquired_price", precision = 12, scale = 2)
    private BigDecimal acquiredPrice;

    @Column(name = "acquired_at", nullable = false)
    private OffsetDateTime acquiredAt;
}
