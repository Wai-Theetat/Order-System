package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.OrderItemResponse;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.exception.GlobalExceptionHandler;
import com.example.ordermanagement.exception.InvalidOrderStatusTransitionException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.OrderStatus;
import com.example.ordermanagement.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createOrderShouldReturn201Created() throws Exception {
        OrderResponse response = sampleResponse(1L, OrderStatus.PENDING);
        when(orderService.createOrder(any())).thenReturn(response);

        String payload = """
                {
                  "customerName": "Alice Smith",
                  "items": [
                    { "productName": "Laptop Stand", "quantity": 2, "unitPrice": 35.00 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/orders/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(70.00));
    }

    @Test
    void createOrderShouldReturn400WhenValidationFails() throws Exception {
        String invalidPayload = """
                {
                  "customerName": "",
                  "items": []
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void getOrdersShouldReturnListWithOptionalStatusFilter() throws Exception {
        when(orderService.getOrders(OrderStatus.PENDING))
                .thenReturn(List.of(sampleResponse(1L, OrderStatus.PENDING)));

        mockMvc.perform(get("/api/orders").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void getOrdersShouldReturn400ForInvalidStatusFilter() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getOrderByIdShouldReturn404WhenMissing() throws Exception {
        when(orderService.getOrderById(999L)).thenThrow(new OrderNotFoundException(999L));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Order not found with id: 999"));
    }

    @Test
    void updateStatusShouldReturn200WhenTransitionIsValid() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.CONFIRMED)))
                .thenReturn(sampleResponse(1L, OrderStatus.CONFIRMED));

        mockMvc.perform(patch("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "CONFIRMED" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void updateStatusShouldReturn400WhenTransitionIsInvalid() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.DELIVERED)))
                .thenThrow(new InvalidOrderStatusTransitionException(1L, OrderStatus.PENDING, OrderStatus.DELIVERED));

        mockMvc.perform(patch("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "DELIVERED" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cannot transition order 1 from PENDING to DELIVERED"));
    }

    @Test
    void deleteOrderShouldReturn204WhenFound() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteOrderShouldReturn404WhenMissing() throws Exception {
        doThrow(new OrderNotFoundException(77L)).when(orderService).deleteOrder(77L);

        mockMvc.perform(delete("/api/orders/77"))
                .andExpect(status().isNotFound());
    }

    private OrderResponse sampleResponse(Long id, OrderStatus status) {
        return new OrderResponse(
                id,
                "Alice Smith",
                status,
                new BigDecimal("70.00"),
                LocalDateTime.of(2026, 12, 15, 10, 0),
                List.of(new OrderItemResponse(10L, "Laptop Stand", 2, new BigDecimal("35.00")))
        );
    }
}
