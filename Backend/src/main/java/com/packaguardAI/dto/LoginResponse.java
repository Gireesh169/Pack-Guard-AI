package com.packaguardAI.dto;
public record LoginResponse(

	    String userId,

	    String fullName,

	    String email,

	    String role,

	    String accessToken,

	    String tokenType,

	    long expiresInSeconds

	) {}