# Système distribué de gestion des commandes

Examen blanc Systèmes Distribués (Pr. Mohamed Youssfi) : application de gestion des commandes de produits appartenant à des clients, construite en micro-services avec une architecture pilotée par les événements, en respectant les patterns **Event Sourcing** et **CQRS**.

## 1. Architecture technique

```mermaid
flowchart LR
    U[Navigateur] --> F[Angular ecom-front :4200]
    F -- OIDC --> K[Keycloak :8180]
    F -- JWT --> G[Gateway :8888]
    G --> C[customer-service :8081]
    G --> I[inventory-service :8082]
    G --> O[order-service :8083]
    G --> A[analytics-service :8084]
    C & I & O -- commandes / événements / requêtes gRPC --> AX[(Axon Server :8124)]
    C --> M1[(MySQL customers_db)]
    I --> M2[(MySQL inventory_db)]
    O --> M3[(MySQL orders_db)]
    O -- topic orders --> KF[(Kafka :9092)]
    KF --> A
    A -- topic orders-analytics --> KF
    C & I & O & A & G -.-> D[Eureka discovery :8761]
    C & I & O & A -.-> CF[Config service :9999]
```

| Composant | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Annuaire Eureka |
| config-service | 9999 | Configuration centralisée (dossier `config-repo`) |
| gateway-service | 8888 | Spring Cloud Gateway sécurisée par Keycloak (JWT) |
| customer-service | 8081 | Clients (commande + requête) |
| inventory-service | 8082 | Catégories et produits (commande + requête) |
| order-service | 8083 | Commandes et lignes de commande (commande + requête), publication dans Kafka |
| analytics-service | 8084 | Kafka Streams : nombre et total des commandes sur 5 secondes |
| ecom-front | 4200 | Application Angular |
| Axon Server | 8024 / 8124 | Event Store et bus de commandes, d'événements et de requêtes |
| Kafka | 9092 | Broker pour l'analyse en temps réel |
| MySQL | 3307 | Bases de lecture (une par micro-service) |
| phpMyAdmin | 8085 | Administration MySQL |
| Keycloak | 8180 | Authentification OAuth2 / OIDC |

Chaque micro-service métier est découpé en deux parties indépendantes :

- **Partie commande** (`command`) : contrôleur REST → `CommandGateway` → agrégat (`@CommandHandler` vérifie les règles métier, `AggregateLifecycle.apply` émet l'événement, `@EventSourcingHandler` fait évoluer l'état). Les événements sont stockés dans Axon Server.
- **Partie requête** (`query`) : `@EventHandler` projette les événements dans MySQL ; le contrôleur envoie des requêtes au `QueryGateway`, traitées par les `@QueryHandler`.

## 2. Diagramme de classes

```mermaid
classDiagram
    class Customer {
        String id
        String name
        String address
        String email
        String phone
    }
    class Category {
        String id
        String name
        String description
    }
    class Product {
        String id
        String name
        double price
        int quantity
        ProductState state
    }
    class ProductState {
        <<enumeration>>
        DISPONIBLE
        RUPTURE
        PRODUCTION
        ABANDON
    }
    class Order {
        String id
        String customerId
        Date orderDate
        Date deliveryDate
        String deliveryAddress
        OrderStatus status
        double getTotal()
    }
    class OrderLine {
        Long id
        String productId
        int quantity
        double unitPrice
        double discount
        double getAmount()
    }
    class OrderStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        ABANDONED
        IN_PREPARATION
        SHIPPED
        DELIVERED
    }
    Category "1" <-- "*" Product
    Product --> ProductState
    Order "1" *-- "*" OrderLine
    Order --> OrderStatus
    Customer "1" <.. "*" Order : customerId
    Product "1" <.. "*" OrderLine : productId
```

Côté commande, chaque entité a son agrégat : `CustomerAggregate`, `CategoryAggregate`, `ProductAggregate`, `OrderAggregate`.

| Micro-service | Commandes | Événements |
|---|---|---|
| customer-service | `CreateCustomerCommand`, `UpdateCustomerCommand` | `CustomerCreatedEvent`, `CustomerUpdatedEvent` |
| inventory-service | `CreateCategoryCommand`, `CreateProductCommand`, `UpdateProductStockCommand`, `UpdateProductStateCommand` | `CategoryCreatedEvent`, `ProductCreatedEvent`, `ProductStockUpdatedEvent`, `ProductStateUpdatedEvent` |
| order-service | `CreateOrderCommand`, `UpdateOrderStatusCommand` | `OrderCreatedEvent`, `OrderStatusUpdatedEvent` |

## 3. Règles métier

- Client : nom obligatoire, email valide.
- Produit : prix positif, quantité positive ; l'état passe à `DISPONIBLE` ou `RUPTURE` selon le stock ; un produit `ABANDON` ne peut plus changer de stock.
- Commande : client obligatoire, au moins une ligne, quantité positive, remise entre 0 et 100 % ; le statut avance dans l'ordre (Créé → Activée → En préparation → Expédiée → Livrée) et peut être abandonné tant que la commande n'est pas livrée.

## 4. Analyse en temps réel (Kafka Streams)

À chaque commande créée, `order-service` publie `{orderId, customerId, total, date}` dans le topic `orders`. `analytics-service` regroupe les commandes sur des fenêtres de **5 secondes** (`TimeWindows.ofSizeWithNoGrace`) et calcule le **nombre** et le **total**. Le résultat est écrit dans le topic `orders-analytics` et exposé :

- `GET /stats` : valeurs de la fenêtre courante ;
- `GET /stream` : flux Server-Sent Events (une valeur par seconde), affiché dans la page Analytics d'Angular.

## 5. Sécurité

Keycloak (realm `ecom-realm`, importé depuis `keycloak/ecom-realm.json`) :

- client public `ecom-front` (Authorization Code + PKCE) ;
- utilisateurs `user1` / `1234` (USER) et `admin1` / `1234` (USER, ADMIN).

Angular se connecte avec `keycloak-js` et ajoute le jeton dans l'en-tête `Authorization`. La gateway est un **OAuth2 Resource Server** qui vérifie la signature du JWT.

## 6. Lancement

### En local

```
docker compose up -d
```

Lance l'infrastructure : Axon Server, Kafka, MySQL, phpMyAdmin et Keycloak. Ensuite, dans l'ordre : `discovery-service`, `config-service`, `customer-service`, `inventory-service`, `order-service`, `analytics-service`, `gateway-service`, puis :

```
cd ecom-front
npm install
npx ng serve
```

### Tout dans Docker

```
mvn -f discovery-service package -DskipTests
mvn -f config-service package -DskipTests
mvn -f customer-service package -DskipTests
mvn -f inventory-service package -DskipTests
mvn -f order-service package -DskipTests
mvn -f analytics-service package -DskipTests
mvn -f gateway-service package -DskipTests
docker compose --profile apps up -d --build
```

## 7. API REST (via la gateway)

| Méthode | URL | Description |
|---|---|---|
| POST | `/customer-service/commands/customers` | Créer un client |
| PUT | `/customer-service/commands/customers/{id}` | Modifier un client |
| GET | `/customer-service/queries/customers` | Liste des clients |
| POST | `/inventory-service/commands/categories` | Créer une catégorie |
| POST | `/inventory-service/commands/products` | Créer un produit |
| PUT | `/inventory-service/commands/products/{id}/state/{state}` | Changer l'état d'un produit |
| GET | `/inventory-service/queries/products` | Liste des produits |
| POST | `/order-service/commands/orders` | Créer une commande |
| PUT | `/order-service/commands/orders/{id}/status/{status}` | Changer le statut |
| GET | `/order-service/queries/orders` | Liste des commandes |
| GET | `/order-service/commands/orders/events/{id}` | Événements d'une commande (Event Store) |
| GET | `/analytics-service/stream` | Statistiques en temps réel (SSE) |

Chaque micro-service expose aussi Swagger UI : `http://localhost:808x/swagger-ui.html`.
