package com.example.apiinventario.race.infrastructure.persistence.entity;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;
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
@Table(name = "race")
public class RaceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "distance_type", nullable = false, length = 20)
    private DistanceType distanceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "track_type", nullable = false, length = 20)
    private TrackType trackType;

    @Column(name = "max_participants", nullable = false)
    private Integer maxParticipants;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RaceStatus status;

    @Column(name = "prize_first", nullable = false, precision = 12, scale = 2)
    private BigDecimal prizeFirst;

    @Column(name = "prize_second", nullable = false, precision = 12, scale = 2)
    private BigDecimal prizeSecond;

    @Column(name = "prize_third", nullable = false, precision = 12, scale = 2)
    private BigDecimal prizeThird;

    @Column(name = "visible_in_marketplace", nullable = false)
    private boolean visibleInMarketplace;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private AccessUserEntity createdBy;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
