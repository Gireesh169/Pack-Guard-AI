package com.packaguardAI.ai;


import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.packaguardAI.dto.AICheckResult;
import com.packaguardAI.dto.AIRequest;
import com.packaguardAI.dto.AIResponse;
import com.packaguardAI.dto.VerificationResponse;
import com.packaguardAI.entity.ItemVerification;
import com.packaguardAI.entity.OrderItem;
import com.packaguardAI.entity.VerificationStatus;
import com.packaguardAI.exceptions.AIServiceException;
import com.packaguardAI.exceptions.ResourceNotFoundException;
import com.packaguardAI.repository.VerificationRepository;
import com.packaguardAI.service.VerificationService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class AIService {

    private static final Set<String> REQUIRED_CHECKS = Set.of(
            "PRODUCT_IDENTITY",
            "SPECIFICATION",
            "DAMAGE"
    );

    private static final double MINIMUM_CONFIDENCE = 0.80;

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PASS",
            "FAIL",
            "REVIEW",
            "NOT_APPLICABLE"
    );

    private final AIClient aiClient;

    private final VerificationRepository verificationRepository;

    private final VerificationService verificationService;

    private final ObjectMapper objectMapper;

    public AIService(
            AIClient aiClient,
            VerificationRepository verificationRepository,
            VerificationService verificationService,
            ObjectMapper objectMapper) {

        this.aiClient = aiClient;
        this.verificationRepository = verificationRepository;
        this.verificationService = verificationService;
        this.objectMapper = objectMapper;
    }

    public VerificationResponse analyzeProduct(
            String verificationId,
            String userEmail) {

        ItemVerification verification =
                verificationRepository.findForAIAnalysis(verificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verification record not found"
                                )
                        );

        if (verification.getCapturedImage() == null) {

            throw new IllegalStateException(
                    "Capture the product image before AI analysis"
            );
        }

        if (verification.getVerificationStatus()
                == VerificationStatus.PASS) {

            throw new IllegalStateException(
                    "Product has already passed verification"
            );
        }

        OrderItem item = verification.getOrderItem();

        
        AIRequest request = new AIRequest(

                verification.getVerificationId(),

                item.getItemId(),

                verification.getUnitNumber(),

                item.getProductName(),

                item.getSku(),

                item.getExpectedImage(),

                verification.getCapturedImage(),

                item.getExpectedSpecs(),

                List.copyOf(REQUIRED_CHECKS)
        );

        AIResponse response = aiClient.verifyUnit(request);

        validateAIResponse(response, verificationId);

        VerificationStatus finalStatus =
                calculateFinalStatus(response.checks());

        Map<String, Object> aiResult =
                objectMapper.convertValue(
                        response,
                        new TypeReference<Map<String, Object>>() {}
                );


        return verificationService.saveAIResult(
                verificationId,
                aiResult,
                finalStatus,
                userEmail
        );
    }


    private void validateAIResponse(
            AIResponse response,
            String verificationId) {

        if (response.verificationId() == null ||
                !response.verificationId().equals(verificationId)) {

            throw new AIServiceException(
                    "AI response verification ID does not match the request"
            );
        }

        if (response.modelVersion() == null ||
                response.modelVersion().isBlank()) {

            throw new AIServiceException(
                    "AI model version is missing"
            );
        }

        if (response.checks() == null ||
                response.checks().isEmpty()) {

            throw new AIServiceException(
                    "AI response contains no verification checks"
            );
        }

        Set<String> seenTypes = new HashSet<>();

        for (AICheckResult check : response.checks()) {

            if (check == null ||
                    check.type() == null ||
                    check.type().isBlank()) {

                throw new AIServiceException(
                        "AI returned an invalid check"
                );
            }

            String type = check.type().trim().toUpperCase();

            if (!seenTypes.add(type)) {

                throw new AIServiceException(
                        "AI returned duplicate check type: " + type
                );
            }

            if (check.status() == null ||
                    !ALLOWED_STATUSES.contains(
                            check.status().toUpperCase()
                    )) {

                throw new AIServiceException(
                        "AI returned an invalid check status"
                );
            }

            if (check.confidence() != null &&
                    (check.confidence() < 0 ||
                     check.confidence() > 1)) {

                throw new AIServiceException(
                        "AI returned an invalid confidence score"
                );
            }
        }
    }

    private VerificationStatus calculateFinalStatus(
            List<AICheckResult> checks) {

        Map<String, AICheckResult> checkMap = new HashMap<>();

        for (AICheckResult check : checks) {

            checkMap.put(
                    check.type().trim().toUpperCase(),
                    check
            );
        }

        boolean hasFailure = checks.stream()
                .anyMatch(check ->
                        "FAIL".equals(check.status().toUpperCase())
                );

        if (hasFailure) {
            return VerificationStatus.FAIL;
        }

        for (String requiredCheck : REQUIRED_CHECKS) {

            AICheckResult result = checkMap.get(requiredCheck);

            if (result == null ||
                    !"PASS".equals(result.status().toUpperCase()) ||
                    result.confidence() == null ||
                    result.confidence() < MINIMUM_CONFIDENCE) {

                return VerificationStatus.REVIEW;
            }
        }

        boolean needsReview = checks.stream()
                .anyMatch(check ->
                        "REVIEW".equals(check.status().toUpperCase())
                );

        if (needsReview) {
            return VerificationStatus.REVIEW;
        }

        return VerificationStatus.PASS;
    }
}