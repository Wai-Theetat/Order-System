package com.example.ordermanagement.exception;

import com.example.ordermanagement.model.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(Long orderId, OrderStatus currentStatus, OrderStatus targetStatus) {
        super("Cannot transition order " + orderId + " from " + currentStatus + " to " + targetStatus);
    }
}
