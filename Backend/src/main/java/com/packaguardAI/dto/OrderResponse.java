package com.packaguardAI.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.packaguardAI.entity.OrderSource;
import com.packaguardAI.entity.OrderStatus;

public record OrderResponse(

	    String orderId,

	    String orderNumber,

	    String customerName,

	    OrderSource source,

	    OrderStatus orderStatus,

	    String createdBy,

	    String approvedBy,

	    LocalDateTime receivedAt,

	    LocalDateTime approvedAt,

	    List<OrderItemResponse> items

	) {}