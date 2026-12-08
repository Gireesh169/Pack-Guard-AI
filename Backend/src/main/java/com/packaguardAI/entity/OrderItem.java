package com.packaguardAI.entity;


import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @Column(name = "item_id", length = 36)
    private String itemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @Column(name = "sku", nullable = false, length = 50)
    private String sku;

    @Column(name = "expected_image", nullable = false)
    private String expectedImage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "expected_specs", columnDefinition = "jsonb")
    private Map<String, Object> expectedSpecs;

    @Column(nullable = false)
    private Integer quantity;

    @PrePersist
    public void beforeSave() {

        if (itemId == null) {
            itemId = UUID.randomUUID().toString();
        }
    }
}