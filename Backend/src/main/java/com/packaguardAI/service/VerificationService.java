package com.packaguardAI.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.packaguardAI.dto.VerificationRequest;
import com.packaguardAI.dto.VerificationResponse;
import com.packaguardAI.entity.ItemVerification;
import com.packaguardAI.entity.Order;
import com.packaguardAI.entity.OrderItem;
import com.packaguardAI.entity.User;
import com.packaguardAI.entity.VerificationStatus;
import com.packaguardAI.exceptions.ResourceNotFoundException;
import com.packaguardAI.repository.OrderItemRepository;
import com.packaguardAI.repository.UserRepository;
import com.packaguardAI.repository.VerificationRepository;

@Service
public class VerificationService {

    private final VerificationRepository verificationRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public VerificationService(
            VerificationRepository verificationRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository) {

        this.verificationRepository = verificationRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createUnitsForOrder(Order order) {

        List<ItemVerification> verifications = new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            for (int unit = 1; unit <= item.getQuantity(); unit++) {

                ItemVerification verification =
                        new ItemVerification();

                verification.setOrderItem(item);
                verification.setUnitNumber(unit);

                verification.setVerificationStatus(
                        VerificationStatus.PENDING
                );

                verification.setAttemptCount(0);

                verifications.add(verification);
            }
        }

        verificationRepository.saveAll(verifications);
    }

    @Transactional(readOnly = true)
    public List<VerificationResponse> getVerificationsByItemId(
            String itemId) {

        if (!orderItemRepository.existsById(itemId)) {

            throw new ResourceNotFoundException(
                    "Order item not found"
            );
        }

        return verificationRepository
                .findAllByOrderItem_ItemIdOrderByUnitNumberAsc(itemId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    @Transactional
    public VerificationResponse captureProduct(
            String verificationId,
            VerificationRequest request,
            String userEmail) {

        ItemVerification verification =
                verificationRepository.findById(verificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verification record not found"
                                )
                        );

        if (verification.getVerificationStatus()
                == VerificationStatus.PASS) {

            throw new IllegalStateException(
                    "This product has already passed verification"
            );
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        if (!user.isActive()) {
            throw new IllegalStateException(
                    "User account is inactive"
            );
        }

        verification.setCapturedImage(
                request.capturedImage()
        );

        verification.setAttemptCount(
                verification.getAttemptCount() + 1
        );

        verification.setVerificationStatus(
                VerificationStatus.PENDING
        );

        verification.setAiResult(null);
        verification.setVerifiedAt(null);
        verification.setVerifiedBy(user);

        ItemVerification savedVerification =
                verificationRepository.save(verification);

        return convertToResponse(savedVerification);
    }
    @Transactional(readOnly = true)
    public VerificationResponse getVerificationById(
            String verificationId) {

        ItemVerification verification =
                verificationRepository.findById(verificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verification record not found"
                                )
                        );

        return convertToResponse(verification);
    }
    private VerificationResponse convertToResponse(
            ItemVerification verification) {

        OrderItem item = verification.getOrderItem();

        return new VerificationResponse(

                verification.getVerificationId(),

                item.getItemId(),

                item.getProductName(),

                item.getSku(),

                verification.getUnitNumber(),

                verification.getCapturedImage(),

                verification.getVerificationStatus(),

                verification.getAiResult(),

                verification.getAttemptCount(),

                verification.getVerifiedBy() != null
                        ? verification.getVerifiedBy().getFullName()
                        : null,

                verification.getVerifiedAt(),

                verification.getCreatedAt()
        );
    }
    @Transactional(readOnly = true)
    public String getCapturedImageKey(String verificationId) {

        ItemVerification verification =
                verificationRepository.findById(verificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verification record not found"
                                )
                        );

        if (verification.getCapturedImage() == null) {

            throw new ResourceNotFoundException(
                    "No captured image found for this verification"
            );
        }

        return verification.getCapturedImage();
    }

    @Transactional
    public VerificationResponse saveAIResult(
            String verificationId,
            Map<String, Object> aiResult,
            VerificationStatus status,
            String userEmail) {

        ItemVerification verification =
                verificationRepository.findById(verificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verification record not found"
                                )
                        );

        if (verification.getVerificationStatus()
                == VerificationStatus.PASS) {

            throw new IllegalStateException(
                    "Product has already passed verification"
            );
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        verification.setAiResult(aiResult);

        verification.setVerificationStatus(status);

        verification.setVerifiedBy(user);

        verification.setVerifiedAt(LocalDateTime.now());

        ItemVerification saved =
                verificationRepository.save(verification);

        return convertToResponse(saved);
    }
}