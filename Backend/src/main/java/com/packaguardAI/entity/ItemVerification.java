package com.packaguardAI.entity;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "item_verifications",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_item_unit",
            columnNames = {"item_id", "unit_number"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class ItemVerification {

    @Id
    @Column(name = "verification_id", length = 36)
    private String verificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private OrderItem orderItem;

    @Column(name = "unit_number", nullable = false)
    private Integer unitNumber;

    @Column(name = "captured_image")
    private String capturedImage;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    private VerificationStatus verificationStatus =
            VerificationStatus.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_result", columnDefinition = "jsonb")
    private Map<String, Object> aiResult;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void beforeSave() {

        if (verificationId == null) {
            verificationId = UUID.randomUUID().toString();
        }

        if (verificationStatus == null) {
            verificationStatus = VerificationStatus.PENDING;
        }

        if (attemptCount == null) {
            attemptCount = 0;
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void beforeUpdate() {

        updatedAt = LocalDateTime.now();
    }
}