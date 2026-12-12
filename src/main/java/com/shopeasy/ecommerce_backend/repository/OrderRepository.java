package com.shopeasy.ecommerce_backend.repository;

import com.shopeasy.ecommerce_backend.entity.Order;
import com.shopeasy.ecommerce_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);
    List<Order> findAllByOrderByCreatedAtDesc();
}