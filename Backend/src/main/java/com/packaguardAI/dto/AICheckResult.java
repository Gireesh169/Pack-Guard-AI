package com.packaguardAI.dto;

public record AICheckResult(

	    String type,

	    String status,

	    String expected,

	    String detected,

	    Double confidence,

	    String failureReason

	) {}