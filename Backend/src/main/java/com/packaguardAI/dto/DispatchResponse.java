package com.packaguardAI.dto;

import java.time.LocalDateTime;

public record DispatchResponse(

    String orderId,

    String orderNumber,

    String orderStatus,

    int totalUnits,

    int registeredUnits,

    int passedUnits,

    int failedUnits,

    int reviewUnits,

    int pendingUnits,

    boolean canApprove,

    boolean approved,

    String approvedBy,

    LocalDateTime approvedAt,

    String message

) {}