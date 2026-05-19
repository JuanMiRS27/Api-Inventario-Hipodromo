package com.example.apiinventario.store.infrastructure.persistence.entity;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "product")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(length = 300)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private boolean active;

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
