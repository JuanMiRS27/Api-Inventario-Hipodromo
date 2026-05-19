package com.example.apiinventario.race.infrastructure.persistence.entity;

import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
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
@Table(name = "race_registration")
public class RaceRegistrationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "race_id", nullable = false)
    private RaceEntity race;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "horse_id", nullable = false)
    private HorseEntity horse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private AccessUserEntity owner;

    @Column(name = "registered_at", nullable = false)
    private OffsetDateTime registeredAt;
}
