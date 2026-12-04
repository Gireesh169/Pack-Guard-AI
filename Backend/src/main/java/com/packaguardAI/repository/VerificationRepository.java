package com.packaguardAI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.packaguardAI.entity.ItemVerification;

public interface VerificationRepository
        extends JpaRepository<ItemVerification, String> {

    List<ItemVerification>
        findAllByOrderItem_ItemIdOrderByUnitNumberAsc(
                String itemId
        );

    boolean existsByOrderItem_ItemIdAndUnitNumber(
            String itemId,
            Integer unitNumber
    );

    long countByOrderItem_ItemIdAndVerificationStatus(
            String itemId,
            com.packaguardAI.entity.VerificationStatus status
    );
}