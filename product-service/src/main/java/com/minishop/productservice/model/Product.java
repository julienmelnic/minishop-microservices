package com.minishop.productservice.model;

public record Product(
    Long id,
    String name,
    double price,
    int stock
) {}