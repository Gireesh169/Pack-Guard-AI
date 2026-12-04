package com.packaguardAI.dto;

import jakarta.validation.constraints.NotBlank;

public record VerificationRequest(

    @NotBlank(message = "Captured image reference is required")
    String capturedImage

) {}