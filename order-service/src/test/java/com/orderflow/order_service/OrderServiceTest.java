package com.orderflow.order_service;

import com.orderflow.order_service.config.OrderProperties;
import com.orderflow.order_service.config.OrderStatus;
import com.orderflow.order_service.dto.request.CreateOrderItemRequest;
import com.orderflow.order_service.dto.request.CreateOrderRequest;
import com.orderflow.order_service.dto.response.OrderResponse;
import com.orderflow.order_service.entity.Order;
import com.orderflow.order_service.exception.BadRequestException;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.repositories.OrderRepository;
import com.orderflow.order_service.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderProperties orderProperties;

    @InjectMocks
    private OrderService orderService;

    private final UUID customerId =
            UUID.fromString("11111111-2222-3333-4444-555555555555");

    private final UUID productId1 =
            UUID.fromString("7b6c1f2e-1111-4222-8333-944455556666");

    private final UUID productId2 =
            UUID.fromString("8c7d2f3e-2222-4333-8444-955566667777");

    @Test
    void createOrder_shouldCalculateTotalAmountCorrectly() {
        when(orderProperties.customerId()).thenReturn(customerId);
        when(orderProperties.placeholderUnitPrice()).thenReturn(new BigDecimal("499.00"));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest createOrderRequest = new CreateOrderRequest(
                List.of(
                        new CreateOrderItemRequest(productId1, 2),
                        new CreateOrderItemRequest(productId2, 3)
                )
        );

        OrderResponse response = orderService.createOrder(createOrderRequest);

        assertEquals(
                new BigDecimal("2495.00"),
                response.totalAmount()
        );
        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals(2, response.items().size());
        assertEquals(
                new BigDecimal("998.00"),
                response.items().get(0).totalAmount()
        );
        assertEquals(
                new BigDecimal("1497.00"),
                response.items().get(1).totalAmount()
        );

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_shouldThrowExceptionWhenProductIsRepeated() {
        CreateOrderRequest createOrderRequest = new CreateOrderRequest(
                List.of(
                        new CreateOrderItemRequest(productId1, 2),
                        new CreateOrderItemRequest(productId1, 3)
                )
        );
        assertThrows(
                BadRequestException.class,
                () -> orderService.createOrder(createOrderRequest)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getOrderById_shouldThrowExceptionWhenOrderDoesNotExist() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrder(orderId)
        );

        verify(orderRepository, times(1)).findById(orderId);
    }
}
