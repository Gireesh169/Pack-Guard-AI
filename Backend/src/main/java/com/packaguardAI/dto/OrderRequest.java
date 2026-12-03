package com.packaguardAI.dto;


import java.util.List;

import com.packaguardAI.entity.OrderSource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderRequest(

    @NotBlank(message = "Order number is required")
    @Size(max = 50)
    String orderNumber,

    @Size(max = 100)
    String customerName,

    @NotNull(message = "Order source is required")
    OrderSource source,

    @NotEmpty(message = "Order must contain at least one product")
    @Valid
    List<OrderItemRequest> items

) {}