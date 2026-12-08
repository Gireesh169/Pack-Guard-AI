package com.packaguardAI.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.packaguardAI.dto.DispatchResponse;
import com.packaguardAI.entity.ItemVerification;
import com.packaguardAI.entity.Order;
import com.packaguardAI.entity.OrderItem;
import com.packaguardAI.entity.OrderStatus;
import com.packaguardAI.entity.User;
import com.packaguardAI.entity.VerificationStatus;
import com.packaguardAI.exceptions.ResourceNotFoundException;
import com.packaguardAI.repository.OrderRepository;
import com.packaguardAI.repository.UserRepository;
import com.packaguardAI.repository.VerificationRepository;

@Service
public class DispatchService {

    private final OrderRepository orderRepository;
    private final VerificationRepository verificationRepository;
    private final UserRepository userRepository;

    public DispatchService(
            OrderRepository orderRepository,
            VerificationRepository verificationRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
    }

    // Check whether an order is ready for dispatch approval
    @Transactional(readOnly = true)
    public DispatchResponse getApprovalStatus(String orderId) {

        Order order = getOrder(orderId);

        return evaluateOrder(order);
    }

    // Approve order for dispatch
    @Transactional
    public DispatchResponse approveOrder(
            String orderId,
            String userEmail) {

        // 1. Load order and its products
        Order order = getOrder(orderId);

        // 2. Prevent duplicate or invalid approval
        if (order.getOrderStatus() == OrderStatus.APPROVED ||
                order.getOrderStatus() == OrderStatus.DISPATCHED) {

            throw new IllegalStateException(
                    "This order has already been approved or dispatched"
            );
        }

        // 3. Evaluate every physical unit
        DispatchResponse result = evaluateOrder(order);

        // 4. Block approval if any condition is not satisfied
        if (!result.canApprove()) {

            if (result.failedUnits() > 0 ||
                    result.reviewUnits() > 0) {

                order.setOrderStatus(OrderStatus.BLOCKED);

            } else {

                order.setOrderStatus(OrderStatus.IN_PROGRESS);
            }

            orderRepository.save(order);

            return evaluateOrder(order);
        }

        // 5. Find the currently authenticated user
        User approver = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Approving user not found"
                        )
                );

        if (!approver.isActive()) {

            throw new IllegalStateException(
                    "Inactive user cannot approve orders"
            );
        }

        // 6. Record approval details
        order.setOrderStatus(OrderStatus.APPROVED);

        order.setApprovedBy(approver);

        order.setApprovedAt(LocalDateTime.now());

        // 7. Save final order status
        Order savedOrder = orderRepository.save(order);

        // 8. Return approval confirmation
        return evaluateOrder(savedOrder);
    }

    // Retrieve order
    private Order getOrder(String orderId) {

        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found")
                );
    }

    // Evaluate every item and every physical unit
    private DispatchResponse evaluateOrder(Order order) {

        int totalUnits = 0;
        int registeredUnits = 0;

        int passedUnits = 0;
        int failedUnits = 0;
        int reviewUnits = 0;
        int pendingUnits = 0;

        boolean unitSequenceValid = true;

        for (OrderItem item : order.getItems()) {

            int quantity = item.getQuantity();

            totalUnits += quantity;

            List<ItemVerification> verifications =
                    verificationRepository
                            .findAllByOrderItem_ItemIdOrderByUnitNumberAsc(
                                    item.getItemId()
                            );

            registeredUnits += verifications.size();

            Set<Integer> unitNumbers = new HashSet<>();

            for (ItemVerification verification : verifications) {

                Integer unitNumber = verification.getUnitNumber();

                if (unitNumber == null ||
                        unitNumber < 1 ||
                        unitNumber > quantity ||
                        !unitNumbers.add(unitNumber)) {

                    unitSequenceValid = false;
                }

                VerificationStatus status =
                        verification.getVerificationStatus();

                if (status == null ||
                        status == VerificationStatus.PENDING) {

                    pendingUnits++;

                } else if (status == VerificationStatus.PASS) {

                    passedUnits++;

                } else if (status == VerificationStatus.FAIL) {

                    failedUnits++;

                } else if (status == VerificationStatus.REVIEW) {

                    reviewUnits++;
                }
            }

            // Count physical units that do not yet have records
            int missingUnits = Math.max(
                    0,
                    quantity - verifications.size()
            );

            pendingUnits += missingUnits;

            // Check that all unit numbers exist
            for (int unitNumber = 1;
                    unitNumber <= quantity;
                    unitNumber++) {

                if (!unitNumbers.contains(unitNumber)) {

                    unitSequenceValid = false;
                }
            }
        }

        // Check all dispatch conditions
        boolean canApprove =
                totalUnits > 0 &&
                registeredUnits == totalUnits &&
                unitSequenceValid &&
                passedUnits == totalUnits &&
                failedUnits == 0 &&
                reviewUnits == 0 &&
                pendingUnits == 0;

        boolean alreadyApproved =
                order.getOrderStatus() == OrderStatus.APPROVED ||
                order.getOrderStatus() == OrderStatus.DISPATCHED;

        String message;

        if (alreadyApproved) {

            message = "Order has already been approved";

        } else if (canApprove) {

            message = "All products passed. Order is ready for dispatch approval";

        } else if (failedUnits > 0) {

            message = "One or more products failed verification";

        } else if (reviewUnits > 0) {

            message = "One or more products require manual review";

        } else if (!unitSequenceValid ||
                registeredUnits != totalUnits) {

            message = "Some physical unit verification records are missing or invalid";

        } else {

            message = "Some products are still waiting for verification";
        }

        return new DispatchResponse(

                order.getOrderId(),

                order.getOrderNumber(),

                order.getOrderStatus().name(),

                totalUnits,

                registeredUnits,

                passedUnits,

                failedUnits,

                reviewUnits,

                pendingUnits,

                canApprove && !alreadyApproved,

                alreadyApproved,

                order.getApprovedBy() != null
                        ? order.getApprovedBy().getFullName()
                        : null,

                order.getApprovedAt(),

                message
        );
    }
    
}