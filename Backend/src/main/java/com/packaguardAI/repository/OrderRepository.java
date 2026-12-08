package com.packaguardAI.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.packaguardAI.entity.Order;
import com.packaguardAI.entity.User;

import jakarta.persistence.LockModeType;

public interface OrderRepository
extends JpaRepository<Order, String> {

boolean existsByOrderNumber(String orderNumber);

List<Order> findAllByOrderByReceivedAtDesc();

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
    SELECT DISTINCT o
    FROM Order o
    LEFT JOIN FETCH o.items
    WHERE o.orderId = :orderId
""")
Optional<Order> findOrderWithItemsByOrderIdForUpdate(
        @Param("orderId") String orderId
);


 Optional<Order> findByOrderId(String orderId);


}