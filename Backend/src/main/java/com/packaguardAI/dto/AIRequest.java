package com.packaguardAI.dto;

import java.util.List;
import java.util.Map;

public record AIRequest(

	    String verificationId,

	    String itemId,

	    Integer unitNumber,

	    String productName,

	    String sku,

	    String expectedImage,

	    String capturedImage,

	    Map<String, Object> expectedSpecs,

	    List<String> requiredChecks

	) {}