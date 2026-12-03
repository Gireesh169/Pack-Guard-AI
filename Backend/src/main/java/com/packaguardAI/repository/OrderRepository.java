package com.packaguardAI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.packaguardAI.entity.Order;

public interface OrderRepository
extends JpaRepository<Order, String> {

boolean existsByOrderNumber(String orderNumber);

List<Order> findAllByOrderByReceivedAtDesc();

}