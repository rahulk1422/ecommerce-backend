package com.shopeasy.ecommerce_backend.service;

import com.shopeasy.ecommerce_backend.dto.*;
import com.shopeasy.ecommerce_backend.entity.*;
import com.shopeasy.ecommerce_backend.exception.BadRequestException;
import com.shopeasy.ecommerce_backend.repository.OrderRepository;
import com.shopeasy.ecommerce_backend.repository.ProductRepository;
import com.shopeasy.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopeasy.ecommerce_backend.exception.NotFoundException;
import java.util.Optional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse placeOrder(String email, CreateOrderRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(LocalDateTime.now());
        order.setFullName(request.fullName().trim());
        order.setPhone(request.phone());
        order.setEmail(request.email());
        order.setAddress(request.address().trim());
        order.setNotes(request.notes());
        order.setPaymentMethod(request.paymentMethod());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new BadRequestException(
                            "Product not found: " + itemRequest.productId()));

            if (product.getStock() < itemRequest.quantity()) {
                throw new BadRequestException(
                        "Not enough stock for " + product.getName()
                                + ". Available: " + product.getStock());
            }

            product.setStock(product.getStock() - itemRequest.quantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setQuantity(itemRequest.quantity());
            order.addItem(item);

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));
            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal shipping = new BigDecimal("6.00");
        if (subtotal.compareTo(new BigDecimal("50")) >= 0) {
            shipping = BigDecimal.ZERO;
        }

        order.setSubtotal(subtotal);
        order.setShipping(shipping);
        order.setTotal(subtotal.add(shipping));

        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orderRepository.findByUserOrderByCreatedAtDesc(user)) {
            result.add(toResponse(order));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        List<OrderResponse> result = new ArrayList<>();

        for (Order order : orderRepository.findAllByOrderByCreatedAtDesc()) {
            result.add(toResponse(order));
        }
        return result;
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        OrderStatus current = order.getStatus();

        if (current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED) {
            throw new BadRequestException(
                    "A " + current.name().toLowerCase() + " order cannot be changed");
        }

        if (newStatus == OrderStatus.CANCELLED && current == OrderStatus.SHIPPED) {
            throw new BadRequestException("A shipped order cannot be cancelled");
        }

        if (newStatus != OrderStatus.CANCELLED && newStatus.ordinal() <= current.ordinal()) {
            throw new BadRequestException("Order status cannot go backwards");
        }

        // Cancel hua to stock wapas daalo
        if (newStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                Optional<Product> product = productRepository.findById(item.getProductId());

                if (product.isPresent()) {
                    Product p = product.get();
                    p.setStock(p.getStock() + item.getQuantity());
                    productRepository.save(p);
                }
            }
        }

        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = new ArrayList<>();

        for (OrderItem item : order.getItems()) {
            BigDecimal lineTotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            items.add(new OrderItemResponse(
                    item.getProductId(),
                    item.getProductName(),
                    item.getPrice(),
                    item.getQuantity(),
                    lineTotal));
        }

        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getCreatedAt(),
                order.getSubtotal(),
                order.getShipping(),
                order.getTotal(),
                order.getFullName(),
                order.getPhone(),
                order.getEmail(),
                order.getAddress(),
                order.getPaymentMethod(),
                items);
    }
}