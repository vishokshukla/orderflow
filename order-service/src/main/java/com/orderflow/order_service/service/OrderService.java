package com.orderflow.order_service.service;

import com.orderflow.order_service.config.OrderProperties;
import com.orderflow.order_service.config.OrderStatus;
import com.orderflow.order_service.dto.request.CreateOrderItemRequest;
import com.orderflow.order_service.dto.request.CreateOrderRequest;
import com.orderflow.order_service.dto.response.OrderItemResponse;
import com.orderflow.order_service.dto.response.OrderResponse;
import com.orderflow.order_service.entity.Order;
import com.orderflow.order_service.entity.OrderItem;
import com.orderflow.order_service.exception.BadRequestException;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderProperties orderProperties;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        List<CreateOrderItemRequest> orderItems = createOrderRequest.items();

        Set<UUID> productIds = new HashSet<>();
        for (CreateOrderItemRequest item : createOrderRequest.items()) {
            if (!productIds.add(item.productId())) {
                throw new BadRequestException(
                        "Repeated product ID: " + item.productId()
                );
            }
        }

        BigDecimal unitPrice = orderProperties.placeholderUnitPrice();
        BigDecimal totalAmount = getTotalAmount(orderItems, unitPrice);

        Order order = new Order(
                orderProperties.customerId()
                , OrderStatus.PENDING
                , totalAmount
        );

        for (CreateOrderItemRequest item : createOrderRequest.items()) {
            OrderItem orderItem = new OrderItem(
                    item.productId()
                    , item.quantity()
                    , unitPrice);
            order.addItem(orderItem);
        }

        order = orderRepository.save(order);
        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found"
                ));
        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(int page, int size, OrderStatus orderStatus) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders;
        if (orderStatus == null)
            orders = orderRepository.findAll(pageable);
        else
            orders = orderRepository.findAllByStatus(pageable, orderStatus);
        return orders.map(this::mapToOrderResponse);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> items = order.getOrderItems()
                .stream()
                .map(this::mapToOrderItemResponse)
                .toList();

        return new OrderResponse(
                order.getId()
                , order.getCustomerId()
                , order.getStatus()
                , order.getTotalAmount()
                , items
                , order.getCreatedAt()
                , order.getUpdatedAt()
        );
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem orderItem) {
        BigDecimal subTotal = orderItem.getUnitPrice()
                .multiply(new BigDecimal(orderItem.getQuantity()));
        return new OrderItemResponse(
                orderItem.getId()
                , orderItem.getProductId()
                , orderItem.getQuantity()
                , orderItem.getUnitPrice()
                , subTotal
        );
    }

    private BigDecimal getTotalAmount(List<CreateOrderItemRequest> orderItems, BigDecimal unitPrice) {
        return orderItems.stream()
                .map(item -> unitPrice.multiply(
                        BigDecimal.valueOf(item.quantity())
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
