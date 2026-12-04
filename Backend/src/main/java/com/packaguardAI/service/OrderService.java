package com.packaguardAI.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.packaguardAI.dto.OrderItemRequest;
import com.packaguardAI.dto.OrderItemResponse;
import com.packaguardAI.dto.OrderRequest;
import com.packaguardAI.dto.OrderResponse;
import com.packaguardAI.entity.Order;
import com.packaguardAI.entity.OrderItem;
import com.packaguardAI.entity.OrderStatus;
import com.packaguardAI.entity.User;
import com.packaguardAI.exceptions.DuplicateResourceException;
import com.packaguardAI.exceptions.ResourceNotFoundException;
import com.packaguardAI.repository.OrderRepository;
import com.packaguardAI.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    private final UserRepository userRepository;
    
    private final VerificationService verificationService;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            VerificationService verificationService) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.verificationService = verificationService;
    }

  
    @Transactional
    public OrderResponse createOrder(
            OrderRequest request,
            String userEmail) {

        String orderNumber = request.orderNumber().trim();

        if (orderRepository.existsByOrderNumber(orderNumber)) {

            throw new DuplicateResourceException(
                    "Order number already exists"
            );
        }

        User user = userRepository.findByEmail(
                userEmail.trim().toLowerCase(Locale.ROOT)
        ).orElseThrow(() ->
                new ResourceNotFoundException("User not found")
        );

        if (!user.isActive()) {
            throw new IllegalStateException("User account is inactive");
        }

        Order order = new Order();

        order.setOrderNumber(orderNumber);
        order.setCustomerName(request.customerName());
        order.setSource(request.source());
        order.setOrderStatus(OrderStatus.RECEIVED);
        order.setCreatedBy(user);

        for (OrderItemRequest itemRequest : request.items()) {

            OrderItem item = new OrderItem();

            item.setProductName(itemRequest.productName().trim());
            item.setSku(itemRequest.sku().trim());
            item.setExpectedImage(itemRequest.expectedImage());

            Map<String, Object> specs =
                    itemRequest.expectedSpecs() == null
                            ? Map.of()
                            : itemRequest.expectedSpecs();

            item.setExpectedSpecs(specs);

            item.setQuantity(itemRequest.quantity());

            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);
        verificationService.createUnitsForOrder(savedOrder);

        return convertToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAllByOrderByReceivedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );

        return convertToResponse(order);
    }

  
    private OrderItemResponse convertItemToResponse(
            OrderItem item) {

        return new OrderItemResponse(
                item.getItemId(),
                item.getProductName(),
                item.getSku(),
                item.getExpectedImage(),
                item.getExpectedSpecs(),
                item.getQuantity()
        );
    }

    private OrderResponse convertToResponse(Order order) {

        List<OrderItemResponse> items =
                order.getItems()
                        .stream()
                        .map(item -> convertItemToResponse(item))
                        .toList();

        return new OrderResponse(
                order.getOrderId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getSource(),
                order.getOrderStatus(),
                order.getCreatedBy().getFullName(),
                order.getApprovedBy() != null
                        ? order.getApprovedBy().getFullName()
                        : null,
                order.getReceivedAt(),
                order.getApprovedAt(),
                items
        );
    }
}