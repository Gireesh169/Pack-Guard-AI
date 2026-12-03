package com.packaguardAI.dto;

import java.util.Map;

public record OrderItemResponse(

	    String itemId,

	    String productName,

	    String sku,

	    String expectedImage,

	    Map<String, Object> expectedSpecs,

	    Integer quantity

	) {}