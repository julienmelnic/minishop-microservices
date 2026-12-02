package com.minishop.orderservice.model;

public record CreateOrderRequest(
    Long productId,
    int quantity
) {}