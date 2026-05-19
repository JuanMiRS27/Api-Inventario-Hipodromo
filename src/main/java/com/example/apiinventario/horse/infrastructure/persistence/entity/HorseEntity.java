package com.example.apiinventario.horse.infrastructure.persistence.entity;

import com.example.apiinventario.horse.domain.model.DistanceType;
import com.example.apiinventario.horse.domain.model.TrackType;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "horse")
public class HorseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String father;

    @Column(nullable = false, length = 100)
    private String mother;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_distance", nullable = false, length = 20)
    private DistanceType preferredDistance;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_track", nullable = false, length = 20)
    private TrackType preferredTrack;

    @Column(name = "coat_color", nullable = false, length = 60)
    private String coatColor;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "photo")
    @JdbcTypeCode(SqlTypes.BINARY)
    private byte[] photo;

    @Column(name = "photo_content_type", length = 120)
    private String photoContentType;

    @Column(name = "photo_file_name", length = 180)
    private String photoFileName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private AccessUserEntity createdBy;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
