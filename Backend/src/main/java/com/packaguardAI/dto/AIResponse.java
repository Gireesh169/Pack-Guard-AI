package com.packaguardAI.dto;
import java.util.List;

public record AIResponse(

    String verificationId,

    String modelVersion,

    List<AICheckResult> checks

) {}