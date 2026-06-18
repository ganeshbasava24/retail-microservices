package com.retail.order.service;

import com.retail.order.dto.OrderDTO;
import com.retail.order.entity.Order;
import com.retail.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ORDER_TOPIC = "order-events";

    /**
     * Get all orders
     */
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get order by ID
     */
    public Optional<OrderDTO> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(this::convertToDTO);
    }

    /**
     * Get orders by customer ID
     */
    public List<OrderDTO> getOrdersByCustomerId(String customerId) {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create a new order
     */
    public OrderDTO createOrder(OrderDTO orderDTO) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        
        Order order = new Order(
                orderId,
                orderDTO.getProductId(),
                orderDTO.getQuantity(),
                orderDTO.getTotalPrice(),
                orderDTO.getCustomerId()
        );
        
        Order savedOrder = orderRepository.save(order);
        
        // Publish event to Kafka
        publishOrderEvent(savedOrder, "ORDER_CREATED");
        
        return convertToDTO(savedOrder);
    }

    /**
     * Update order status
     */
    public Optional<OrderDTO> updateOrderStatus(Long id, String status) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());
            Order updated = orderRepository.save(order);
            
            // Publish event to Kafka
            publishOrderEvent(updated, "ORDER_STATUS_UPDATED");
            
            return convertToDTO(updated);
        });
    }

    /**
     * Delete order
     */
    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Publish order event to Kafka
     */
    private void publishOrderEvent(Order order, String eventType) {
        try {
            String message = String.format(
                    "{\"orderId\":\"%s\",\"productId\":%d,\"quantity\":%d,\"totalPrice\":%s,\"customerId\":\"%s\",\"status\":\"%s\",\"eventType\":\"%s\"}",
                    order.getOrderId(), order.getProductId(), order.getQuantity(), 
                    order.getTotalPrice(), order.getCustomerId(), order.getStatus(), eventType
            );
            kafkaTemplate.send(ORDER_TOPIC, order.getOrderId(), message);
        } catch (Exception e) {
            // Log error but don't fail the order creation
            System.err.println("Failed to publish Kafka event: " + e.getMessage());
        }
    }

    /**
     * Convert Order entity to DTO
     */
    private OrderDTO convertToDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getOrderId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getCustomerId(),
                order.getStatus()
        );
    }
}