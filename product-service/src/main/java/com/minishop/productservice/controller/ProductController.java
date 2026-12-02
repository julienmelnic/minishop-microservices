package com.minishop.productservice.controller;

import com.minishop.productservice.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final List<Product> products = List.of(
        new Product(1L, "Clavier", 49.99, 10),
        new Product(2L, "Souris", 24.99, 15),
        new Product(3L, "Ecran", 199.99, 5)
    );

    @GetMapping
    public List<Product> getProducts() {
        return products;
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return products.stream()
            .filter(product -> product.id().equals(id))
            .findFirst()
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Produit introuvable"
                )
            );
    }
}