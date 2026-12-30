package com.vanthanh.orderinventory.respository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vanthanh.orderinventory.entity.Order;
import com.vanthanh.orderinventory.entity.OrderStatus;

// Control orders table - save new order, get history of customer (user_id) and status
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByStatus(OrderStatus status);
}