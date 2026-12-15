package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.CreateOrderItemRequest;
import com.example.ordermanagement.dto.CreateOrderRequest;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.exception.InvalidOrderStatusTransitionException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderItem;
import com.example.ordermanagement.model.OrderStatus;
import com.example.ordermanagement.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrderShouldInitializePendingAndCalculateTotal() {
        CreateOrderRequest request = new CreateOrderRequest(
                "Alice Smith",
                List.of(
                        new CreateOrderItemRequest("Keyboard", 2, new BigDecimal("49.99")),
                        new CreateOrderItemRequest("Mouse", 1, new BigDecimal("25.00"))
                )
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.of(2026, 12, 15, 10, 0));
            return saved;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.customerName()).isEqualTo("Alice Smith");
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.totalAmount()).isEqualByComparingTo("124.98");
        assertThat(response.items()).hasSize(2);
    }

    @Test
    void getOrdersWithoutStatusShouldFetchAllOrders() {
        Order order = sampleOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getOrders(null);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(1L);
        verify(orderRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void getOrdersWithStatusShouldFilterByStatus() {
        Order order = sampleOrder(2L, OrderStatus.CONFIRMED);
        when(orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.CONFIRMED))
                .thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getOrders(OrderStatus.CONFIRMED);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().status()).isEqualTo(OrderStatus.CONFIRMED);
        verify(orderRepository).findByStatusOrderByCreatedAtDesc(OrderStatus.CONFIRMED);
    }

    @Test
    void getOrderByIdShouldThrowWhenNotFound() {
        when(orderRepository.findWithItemsById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateOrderStatusShouldSucceedForValidTransition() {
        Order order = sampleOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findWithItemsById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse updated = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertThat(updated.status()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void updateOrderStatusShouldThrowForInvalidTransition() {
        Order order = sampleOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findWithItemsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, OrderStatus.SHIPPED))
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessageContaining("PENDING")
                .hasMessageContaining("SHIPPED");
    }

    @Test
    void deleteOrderShouldDeleteExistingOrder() {
        Order order = sampleOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findWithItemsById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(1L);

        verify(orderRepository).delete(order);
    }

    @Test
    void deleteOrderShouldThrowWhenNotFound() {
        when(orderRepository.findWithItemsById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(404L))
                .isInstanceOf(OrderNotFoundException.class);
    }

    private Order sampleOrder(Long id, OrderStatus status) {
        Order order = new Order("Alice Smith");
        order.setId(id);
        order.setStatus(status);
        order.setCreatedAt(LocalDateTime.of(2026, 12, 15, 10, 0));
        order.addItem(new OrderItem("Book", 1, new BigDecimal("20.00")));
        return order;
    }
}
