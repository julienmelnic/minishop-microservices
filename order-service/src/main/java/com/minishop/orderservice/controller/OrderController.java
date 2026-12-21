package com.minishop.orderservice.controller;

import com.minishop.orderservice.model.Order;
import com.minishop.orderservice.model.CreateOrderRequest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final RestClient restClient =
        RestClient.create( System.getenv().getOrDefault(
            "PRODUCT_SERVICE_URL",
            "http://localhost:8080"
        )
    );

    private final List<Order> orders = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public record ProductResponse(
        Long id,
        String name,
        double price,
        int stock
    ) {}

    @GetMapping
    public synchronized List<Order> getOrders() {
        return List.copyOf(orders);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public synchronized Order createOrder(
            @RequestBody CreateOrderRequest request) {

        if (request == null ||
            request.productId() == null ||
            request.quantity() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Commande invalide"
            );
        }

        ProductResponse product;

        try {
            product = restClient.get()
                .uri("/products/{id}", request.productId())
                .retrieve()
                .body(ProductResponse.class);

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Produit introuvable"
                );
            }

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Erreur du service produits"
            );

        } catch (ResourceAccessException e) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service produits indisponible"
            );
        }

        if (product == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Réponse produit vide"
            );
        }

        if (request.quantity() > product.stock()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Stock insuffisant"
            );
        }

        double total = Math.round(
            product.price() * request.quantity() * 100.0
        ) / 100.0;

        Order order = new Order(
            nextId.getAndIncrement(),
            request.productId(),
            request.quantity(),
            total
        );

        orders.add(order);

        return order;
    }
}