package com.packaguardAI.dto;
import java.time.LocalDateTime;
import java.util.Map;

import com.packaguardAI.entity.VerificationStatus;

public record VerificationResponse(

    String verificationId,

    String itemId,

    String productName,

    String sku,

    Integer unitNumber,

    String capturedImage,

    VerificationStatus verificationStatus,

    Map<String, Object> aiResult,

    Integer attemptCount,

    String verifiedBy,

    LocalDateTime verifiedAt,

    LocalDateTime createdAt

) {}