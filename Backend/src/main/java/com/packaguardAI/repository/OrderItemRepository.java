package com.packaguardAI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.packaguardAI.entity.OrderItem;

public interface OrderItemRepository
extends JpaRepository<OrderItem, String> {

List<OrderItem> findAllByOrder_OrderId(String orderId);

}