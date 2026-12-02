package com.minishop.orderservice.model;

public record Order(
    Long id,
    Long productId,
    int quantity,
    double totalPrice
) {}
