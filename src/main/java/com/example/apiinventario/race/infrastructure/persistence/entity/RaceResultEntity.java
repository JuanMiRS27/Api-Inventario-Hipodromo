package com.example.apiinventario.race.infrastructure.persistence.entity;

import com.example.apiinventario.horse.infrastructure.persistence.entity.HorseEntity;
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
@Table(name = "race_result")
public class RaceResultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "race_id", nullable = false, unique = true)
    private RaceEntity race;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "first_horse_id", nullable = false)
    private HorseEntity firstHorse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "second_horse_id")
    private HorseEntity secondHorse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_horse_id")
    private HorseEntity thirdHorse;

    @Column(name = "awarded_first", nullable = false, precision = 12, scale = 2)
    private BigDecimal awardedFirst;

    @Column(name = "awarded_second", nullable = false, precision = 12, scale = 2)
    private BigDecimal awardedSecond;

    @Column(name = "awarded_third", nullable = false, precision = 12, scale = 2)
    private BigDecimal awardedThird;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by_user_id", nullable = false)
    private AccessUserEntity recordedBy;

    @Column(name = "recorded_at", nullable = false)
    private OffsetDateTime recordedAt;
}
