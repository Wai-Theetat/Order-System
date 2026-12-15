package com.example.ordermanagement.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING, CONFIRMED, true",
            "PENDING, CANCELLED, true",
            "CONFIRMED, SHIPPED, true",
            "SHIPPED, DELIVERED, true",
            "PENDING, PENDING, false",
            "PENDING, SHIPPED, false",
            "PENDING, DELIVERED, false",
            "CONFIRMED, PENDING, false",
            "CONFIRMED, CANCELLED, false",
            "CONFIRMED, DELIVERED, false",
            "SHIPPED, PENDING, false",
            "SHIPPED, CONFIRMED, false",
            "SHIPPED, CANCELLED, false",
            "DELIVERED, PENDING, false",
            "DELIVERED, CONFIRMED, false",
            "DELIVERED, SHIPPED, false",
            "DELIVERED, CANCELLED, false",
            "CANCELLED, PENDING, false",
            "CANCELLED, CONFIRMED, false",
            "CANCELLED, SHIPPED, false",
            "CANCELLED, DELIVERED, false"
    })
    void shouldValidateStatusTransitions(OrderStatus from, OrderStatus to, boolean expected) {
        assertThat(from.canTransitionTo(to)).isEqualTo(expected);
    }

    @Test
    void shouldRejectNullTargetStatus() {
        for (OrderStatus status : OrderStatus.values()) {
            assertThat(status.canTransitionTo(null)).isFalse();
        }
    }
}
