# Girar Integration Guide

## Project Overview

Girar Market connects my Capstone 3 grocery store with my Capstone 2 restaurant register. Customers can order groceries and customized restaurant meals from one website.

## System Architecture

```mermaid
flowchart TD
    Customer[Customer Browser] --> API[Spring Boot REST API]
    Employee[Restaurant Employee] --> POS[JavaFX Girar POS]
    POS --> API
    API --> Security[Spring Security and JWT]
    Security --> Services[Application Services]
    Services --> Repository[Spring Data JPA]
    Repository --> Database[(MySQL grocerystore)]
    POS --> Receipts[Local POS Receipt Files]
```

The website and POS communicate with the same backend. The POS does not connect directly to MySQL.

The original in store register continues using its local receipt files.

## Application Responsibilities

| Component | Responsibility |
| --- | --- |
| Storefront | Product browsing, customization, cart and checkout |
| REST API | Authentication, pricing, validation and order processing |
| MySQL | Customers, products, carts, orders and order status |
| Girar POS | Local register and online order management |

## Shared Restaurant Pricing

The restaurant models and pricing configuration originated in Girar POS.

The backend uses the same pricing rules to calculate customized meal prices. BigDecimal is used for currency calculations.

The two projects currently maintain separate copies of the restaurant models and pricing configuration. A shared Java library would reduce the risk of future pricing differences.

## Customized Shopping Cart

Restaurant products have menu codes and a restaurant product type.

Each customization is represented by a variant key derived from its normalized description and price.

This allows two meals with different ingredients to remain separate even when they use the same underlying product ID.

The server calculates the price and saves the customization with the cart item. Checkout preserves the selected price and customization in the order line.

## Order Workflow

```mermaid
sequenceDiagram
    participant C as Customer
    participant A as REST API
    participant D as MySQL
    participant P as Girar POS
    C->>A: Request restaurant menu
    C->>A: Request custom meal quote
    A-->>C: Server calculated price
    C->>A: Add meal and grocery items
    A->>D: Save customer cart
    C->>A: Submit checkout
    A->>D: Create order and order lines
    A->>D: Clear purchased cart items
    A-->>C: Order confirmation
    P->>A: Retrieve online orders
    A->>D: Read orders
    A-->>P: Order details
    P->>A: Update order status
    A->>D: Validate and save status
    A-->>P: Updated order
```

Checkout uses a database transaction so order creation, order lines and cart cleanup are handled together.

## Order Status

```mermaid
stateDiagram-v2
    [*] --> NEW
    NEW --> ACCEPTED
    ACCEPTED --> PREPARING
    PREPARING --> READY
    READY --> COMPLETED
    COMPLETED --> [*]
```

The backend validates status transitions. Employees cannot skip a status or move a completed order backward.

Status updates record the latest update time and administrator ID. The application does not yet maintain a complete status event history.

## Secure Database Configuration

The database username, password and JWT signing key are supplied through environment variables.

| Variable | Purpose |
| --- | --- |
| DB_NAME | Database name, defaults to grocerystore |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | Private Base64 encoded JWT signing key |

Spring Boot resolves these values when the application starts. Actual credentials should never be committed to Git.

Environment variables separate credentials from source code but do not encrypt them. A production deployment should use restricted database permissions and managed secrets.

The classroom environment uses a local MySQL server. Automatic schema modification is disabled to protect existing data.

## Running the Integrated System

1. Follow the backend README database setup instructions.
2. Configure the required environment variables.
3. Start the Spring Boot API on port 8080.
4. Open the storefront with config.js pointing to http://localhost:8080.
5. Open Girar POS and run the JavaFX Maven goal.
6. Open Online Orders and sign in with an authorized administrator account.

The POS uses GIRAR_MARKET_API_URL when configured. Its default API address is http://127.0.0.1:8080.

## Database Migration

The integrated schema was introduced through three SQL migration files.

1. Order status and status tracking.
2. Restaurant product classification and cart customization.
3. Restaurant catalog.

The final working database was backed up and restored into a separate rehearsal database before applying the restaurant migrations.

All original record values were compared before and after the working migration.

| Table | Before | After |
| --- | ---: | ---: |
| users | 4 | 4 |
| profiles | 4 | 4 |
| categories | 9 | 10 |
| products | 87 | 98 |
| orders | 7 | 7 |
| order_line_items | 16 | 16 |
| shopping_cart | 4 | 4 |

These counts describe the verified development database at migration time, not required counts for every installation.

## Verification

Recorded results from December 30, 2026:

| Test Area | Result |
| --- | --- |
| Backend automated tests | 61 passed |
| POS automated tests | 101 passed |
| Working API verification | 10 of 10 passed |
| Final manual smoke test | 10 of 10 passed |
| Database restore rehearsal | Passed |
| Original record preservation | Passed |

The complete mixed checkout and POS fulfillment workflow was verified in a separate test environment before migrating the working database.

The final working environment smoke test was non destructive.

## Limitations

Real payments, delivery, order cancellation and full employee permission management are not implemented.

Saved products remain browser based.

Full concurrency stress testing and production security auditing have not been completed.

Strict Hibernate schema validation remains disabled because of a known schema mapping mismatch.

The existing historical diagrams and screenshots describe the original standalone Capstone milestones.

## Author

Nebiyu Mekonnen

Java Development Academy

Capstone 3 | Girar Market | 2026
