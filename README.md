# MiniShop Microservices

Projet DevSecOps / Cloud Native réalisé en binôme.

## Technologies
- Java 21
- Spring Boot
- Gradle
- API REST
- Docker et Kubernetes (à venir)
- NGINX Ingress (à venir)

## Microservices

### Product Service
Port : 8080

- GET /products
- GET /products/{id}

### Order Service
Port : 8082

- GET /orders
- POST /orders

Order Service communique avec Product Service
pour vérifier le prix et la disponibilité des produits.

## État du projet
Les deux microservices fonctionnent localement.
Docker, Kubernetes et la gateway seront intégrés ensuite.