package com.packaguardAI.dto;

import java.util.Map;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(

	    @NotBlank(message = "Product name is required")
	    @Size(max = 150)
	    String productName,

	    @NotBlank(message = "SKU is required")
	    @Size(max = 50)
	    String sku,

	    @NotBlank(message = "Expected image is required")
	    String expectedImage,

	    Map<String, Object> expectedSpecs,

	    @NotNull(message = "Quantity is required")
	    @Min(value = 1, message = "Quantity must be at least 1")
	    Integer quantity

	) {}