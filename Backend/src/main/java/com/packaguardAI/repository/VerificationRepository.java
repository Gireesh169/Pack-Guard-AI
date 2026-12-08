package com.packaguardAI.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
    @EntityGraph(attributePaths = "orderItem")
    @Query("""
        SELECT v
        FROM ItemVerification v
        WHERE v.verificationId = :verificationId
    """)
    Optional<ItemVerification> findForAIAnalysis(
            @Param("verificationId") String verificationId
    );
}