
# MiniShop Microservices

Projet réalisé dans le cadre du module DevSecOps / Cloud Native.

L'objectif est de développer et déployer une application simple basée sur une architecture microservices, en utilisant Java Spring Boot, Docker et Kubernetes.

L'application MiniShop permet de consulter des produits et de créer des commandes. Elle est composée de deux microservices qui communiquent entre eux via des API REST.

## 1. Technologies utilisées

- Java 21
- Spring Boot
- Gradle
- API REST / JSON
- Docker et Docker Compose
- Docker Hub
- Kubernetes
- Minikube
- NGINX Ingress
- Git et GitHub

## 2. Architecture du projet

L'application comprend deux microservices.

### Product Service

Port : `8080`

Ce service permet de consulter les produits disponibles.

Endpoints :

- `GET /products` : récupérer la liste des produits.
- `GET /products/{id}` : récupérer un produit à partir de son identifiant.

Les produits contiennent un identifiant, un nom, un prix et une quantité disponible.

### Order Service

Port : `8082`

Ce service permet de consulter et de créer des commandes.

Endpoints :

- `GET /orders` : récupérer les commandes.
- `POST /orders` : créer une nouvelle commande.

Lorsqu'une commande est créée, Order Service appelle Product Service via REST afin de récupérer les informations du produit, vérifier la disponibilité et calculer le prix total.

Sur Kubernetes, cette communication utilise l'adresse interne :

`http://product-service:8080`

### NGINX Ingress

NGINX Ingress sert de point d'entrée HTTP commun aux deux microservices.

Les règles sont les suivantes :

| Hôte | Chemin | Service |
|---|---|---|
| `minishop.local` | `/products` | Product Service : 8080 |
| `minishop.local` | `/orders` | Order Service : 8082 |

Le contrôleur Ingress redirige les requêtes vers le bon Service Kubernetes.

## 3. Organisation du repository

```text
Mini-Shop/
├── product-service/
│   ├── src/
│   ├── Dockerfile
│   └── build.gradle
├── order-service/
│   ├── src/
│   ├── Dockerfile
│   └── build.gradle
├── k8s/
│   ├── product-deployment.yaml
│   ├── product-service.yaml
│   ├── order-deployment.yaml
│   ├── order-service.yaml
│   └── minishop-ingress.yaml
├── compose.yaml
├── .gitignore
└── README.md
```

## 4. Docker et Docker Hub

Chaque microservice possède son propre Dockerfile.

Les images sont construites avec Java 21 et une compilation Gradle. Les Dockerfiles utilisent une construction multi-stage afin de séparer la compilation de l'exécution.

Les deux images sont publiées sur Docker Hub :

- [minishop-product:1.0](https://hub.docker.com/r/julienmelnic/minishop-product)
- [minishop-order:1.0](https://hub.docker.com/r/julienmelnic/minishop-order)

Il est également possible d'exécuter localement les deux services avec Docker Compose, après avoir construit les images locales :

```powershell
docker build -t minishop-product:1.0 ./product-service
docker build -t minishop-order:1.0 ./order-service
docker compose up -d
```

Pour arrêter les conteneurs :

```powershell
docker compose down
```

## 5. Déploiement Kubernetes avec Minikube

### Prérequis

- Docker Desktop
- Minikube
- kubectl
- Git

Les commandes suivantes sont à exécuter depuis la racine du projet.

### Démarrer Minikube

```powershell
minikube start --driver=docker
```

Vérifier le cluster :

```powershell
minikube status
```

### Créer le namespace

```powershell
kubectl create namespace minishop
```

Si le namespace existe déjà, cette étape n'est pas nécessaire.

### Activer NGINX Ingress

```powershell
minikube addons enable ingress
```

Vérifier le contrôleur :

```powershell
kubectl get pods -n ingress-nginx
```

### Déployer les microservices

```powershell
kubectl apply -n minishop -f .\k8s\
```

Vérifier les ressources :

```powershell
kubectl get deployments -n minishop
kubectl get pods -n minishop
kubectl get services -n minishop
kubectl get ingress -n minishop
```

Les deux Deployments utilisent chacun une réplique. Les Services Kubernetes sont de type `ClusterIP`, ce qui permet la communication à l'intérieur du cluster.

## 6. Tester les API via NGINX Ingress

Sur l'environnement Minikube Windows utilisé pour le projet, les tests ont été réalisés avec un port-forward vers le contrôleur NGINX.

Dans un premier terminal PowerShell :

```powershell
kubectl port-forward -n ingress-nginx service/ingress-nginx-controller 8088:80
```

Conserver ce terminal ouvert.

Dans un deuxième terminal, tester Product Service :

```powershell
curl.exe -H "Host: minishop.local" http://localhost:8088/products
```

Cette requête retourne les produits disponibles.

Tester Order Service :

```powershell
curl.exe -H "Host: minishop.local" http://localhost:8088/orders
```

Cette requête retourne la liste des commandes, qui peut être vide au démarrage.

L'en-tête HTTP `Host: minishop.local` est nécessaire, car le routage Ingress est configuré pour ce nom d'hôte.

### Créer une commande

Pour créer une commande de deux unités du produit 1 :

```powershell
$body = @{
    productId = 1
    quantity = 2
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri http://localhost:8088/orders `
    -Headers @{ Host = "minishop.local" } `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

Pour le produit 1, dont le prix unitaire est de 49,99 €, le montant total attendu est de 99,98 €.

Ce test permet de vérifier le fonctionnement de la création de commande et la récupération des informations du produit.

## 7. Fonctionnalités réalisées

- Deux microservices Java Spring Boot.
- Endpoints REST pour les produits et les commandes.
- Communication HTTP REST entre les deux services.
- Validation de la quantité demandée et du stock disponible.
- Gestion de plusieurs erreurs HTTP.
- Dockerfiles pour les deux applications.
- Publication des images sur Docker Hub.
- Configuration Docker Compose.
- Déploiements Kubernetes dans le namespace `minishop`.
- Services Kubernetes `ClusterIP`.
- Configuration NGINX Ingress.
- Tests HTTP des deux services via Ingress.

## 8. Limites actuelles

Le projet fonctionne avec une architecture simplifiée.

Les produits sont définis directement dans le code Java. Les commandes sont stockées temporairement en mémoire dans Order Service.

Ainsi, les commandes ne sont pas conservées après un redémarrage du service.

L'application ne possède pas encore de base de données persistante ni de communication asynchrone entre microservices.

Les tests réalisés jusqu'à présent sont principalement des tests manuels des API et du déploiement.

## 9. Évolutions prévues

Les prochaines étapes envisagées sont :

- Ajouter un troisième microservice pour les notifications.
- Utiliser Redis pour une communication asynchrone.
- Intégrer PostgreSQL pour conserver les commandes.
- Compléter les tests automatisés.
- Améliorer la sécurité des conteneurs et de Kubernetes.
- Étudier les possibilités de déploiement dans un environnement cloud.

## 10. Arrêter et reprendre l'environnement

Arrêter le cluster :

```powershell
minikube stop
```

Reprendre le travail :

```powershell
minikube start --driver=docker
```

Vérifier les ressources :

```powershell
kubectl get pods -n minishop
kubectl get ingress -n minishop
```

Les ressources existantes sont normalement conservées lors d'un arrêt avec `minikube stop`.

## 11. Repository

Code source disponible sur GitHub :

https://github.com/julienmelnic/minishop-microservices
