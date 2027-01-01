package com.orderflow.order_service;

import com.orderflow.order_service.config.OrderStatus;
import com.orderflow.order_service.controller.OrderController;
import com.orderflow.order_service.dto.response.OrderItemResponse;
import com.orderflow.order_service.dto.response.OrderResponse;
import com.orderflow.order_service.exception.ResourceNotFoundException;
import com.orderflow.order_service.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private final UUID orderId =
            UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private final UUID productId =
            UUID.fromString("7b6c1f2e-1111-4222-8333-944455556666");

    @Test
    void createOrder_shouldReturn201WhenOrderIsCreated() throws Exception {
        String requestJson = """
                {
                    "items": [
                        {
                            "productId": "7b6c1f2e-1111-4222-8333-944455556666",
                            "quantity": 2
                        }
                    ]
                }
                """;
        OrderResponse response = new OrderResponse(
                orderId
                , UUID.fromString("11111111-2222-3333-4444-555555555555")
                , OrderStatus.PENDING
                , new BigDecimal("998.00")
                , List.of(
                new OrderItemResponse(
                        UUID.randomUUID(),
                        productId,
                        2,
                        new BigDecimal("499.00"),
                        new BigDecimal("998.00")
                )
        )
                , Instant.now()
                , Instant.now()
        );
        when(orderService.createOrder(any()))
                .thenReturn(response);
        mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(998.00))
                .andExpect(jsonPath("$.items.length()").value(1));
        verify(orderService, times(1)).createOrder(any());
    }

    @Test
    void createOrder_shouldReturn400WhenQuantityIsZero()
            throws Exception {

        String requestJson = """
                {
                    "items": [
                        {
                            "productId": "7b6c1f2e-1111-4222-8333-944455556666",
                            "quantity": 0
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderService);
    }


    @Test
    void createOrder_shouldReturn400WhenItemsAreEmpty() throws Exception {
        String requestJson = """
                {
                    "items": []
                }
                """;
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(orderService);
    }

    @Test
    void getOrderById_shouldReturn404WhenOrderDoesNotExist() throws Exception {
        when(orderService.getOrder(orderId))
                .thenThrow(new ResourceNotFoundException("Order Not Found"));
        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isNotFound());
        verify(orderService, times(1)).getOrder(orderId);
    }
}
