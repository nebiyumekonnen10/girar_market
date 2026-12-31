# Girar Market

Girar Market is an online grocery store inspired by Ethiopian food and culture. I built this application for my Java Development Academy Capstone 3 using the provided E Commerce API starter project.

The idea is to give customers an easy way to shop for everyday groceries and traditional Ethiopian products such as injera, berbere, teff flour and Ethiopian coffee.

I connected Girar Market with my previous Capstone project, Girar POS, so customers can order groceries and customized Ethiopian meals online while restaurant employees manage those orders from the desktop register.

## Features

### Customer Features

- Register and log in securely
- Browse 87 products across 9 departments
- Search products by name in the storefront and filter by category, price and subcategory
- Add products to a shopping cart
- Update product quantities
- Remove individual products from the cart
- Clear the shopping cart
- View and update personal profile information
- Place orders
- Save products for later
- Browse suggested product pairings
- Shop using desktop and mobile devices

### Administrator Features

- Create, update and delete categories
- Create, update and delete products
- Manage product information, prices and stock quantities
- Access protected administrative API endpoints

## Capstone Requirements

| Requirement | Status |
| --- | --- |
| Phase 1: Categories | Completed |
| Phase 2: Product Search Bug | Completed |
| Phase 2: Product Update Bug | Completed |
| Phase 3: Shopping Cart | Completed |
| Bonus: Update Cart Quantity | Completed |
| Phase 4: User Profile | Completed |
| Phase 5: Checkout | Completed |
| Additional: Individual Cart Item Removal | Completed |

## Technologies Used

| Technology | Purpose |
| --- | --- |
| Java 17 | Backend programming |
| Spring Boot 4.0.2 | Application framework |
| Spring MVC | REST API |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| JWT | Token based authentication |
| MySQL | Application database |
| Maven | Build and dependency management |
| H2 | Automated database testing |
| HTML, CSS and JavaScript | Storefront |
| Insomnia | API testing |
| IntelliJ IDEA | Development environment |
| Git and GitHub | Version control |

## Project Repositories

Backend:
https://github.com/nebiyumekonnen10/girar_market

Frontend:
https://github.com/nebiyumekonnen10/girar_market_client

Project Board:
https://github.com/users/nebiyumekonnen10/projects/8/views/1

## Getting Started

### Requirements

- Java 17
- IntelliJ IDEA
- MySQL Server
- MySQL Workbench
- Maven
- Git
- Insomnia

### 1. Clone the Repositories

```bash
git clone https://github.com/nebiyumekonnen10/girar_market.git
git clone https://github.com/nebiyumekonnen10/girar_market_client.git
```

### 2. Set Up the Database

Open MySQL Workbench and connect to your local MySQL server.

For a new installation, execute these scripts in order:

1. database/create_database_grocerystore.sql
2. database/seed_girar_market.sql
3. database/migrations/001_order_status.sql
4. database/migrations/002_restaurant_ordering.sql
5. database/migrations/003_restaurant_catalog.sql

The first script creates the original grocery store database. The second adds the Girar Market catalog without intentionally overwriting existing products.

**Warning:** The original database creation script drops the existing grocerystore database. Only run it for a fresh installation or after creating a verified backup.

The integrated database contains 87 grocery products, 11 restaurant products and 10 categories. The public grocery catalog displays only the 87 grocery products and 9 grocery categories.

For an existing installation, back up the database and apply only the migrations that have not already been applied. Do not rerun the original database creation script or repeat completed migrations.

### 3. Configure the Backend

Open the backend project in IntelliJ IDEA using Java 17.

Configure the following environment variables in the Spring Boot run configuration:

| Variable | Purpose |
| --- | --- |
| DB_NAME | grocerystore |
| DB_USERNAME | Local MySQL username |
| DB_PASSWORD | Local MySQL password |
| JWT_SECRET | Private Base64 encoded signing key |

Generate a private JWT signing key containing at least 64 random bytes before Base64 encoding.

Do not commit actual passwords, signing keys or local configuration files.

For the existing database, use these program arguments:

```text
--server.port=8080 --server.address=127.0.0.1 --spring.datasource.url=jdbc:mysql://localhost:3306/grocerystore --spring.jpa.hibernate.ddl-auto=none --spring.sql.init.mode=never
```

The database must be initialized using the SQL scripts before starting the application.

Automatic schema management is disabled to preserve the existing database.

### 4. Run the Backend

Run the ECommerceApplication class using IntelliJ IDEA.

The API runs at:

http://localhost:8080

Swagger documentation is available at:

http://localhost:8080/swagger-ui/index.html

### 5. Run the Frontend

Open the girar_market_client project in IntelliJ IDEA.

Confirm that config.js points to:

http://localhost:8080

Open index.html in your browser using the IntelliJ browser launch option.

Keep the backend running while using the storefront.

## Project Structure

```text
src/main/java/org/yearup/
    controllers/
    models/
    repository/
    security/
    service/
    ECommerceApplication.java

src/test/
database/
pom.xml
```

Controllers receive HTTP requests and return responses.

Services contain the business logic.

Repositories handle database operations through Spring Data JPA.

Models represent application data.

Security classes handle authentication, JWT validation and access permissions.

## API Overview

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /login | Public |
| POST | /register | Public |
| GET | /categories | Public |
| GET | /categories/{id} | Public |
| GET | /categories/{categoryId}/products | Public |
| POST | /categories | Admin |
| PUT | /categories/{id} | Admin |
| DELETE | /categories/{id} | Admin |
| GET | /products | Public |
| GET | /products/{id} | Public |
| POST | /products | Admin |
| PUT | /products/{id} | Admin |
| DELETE | /products/{id} | Admin |
| GET | /cart | Authenticated |
| POST | /cart/products/{productId} | Authenticated |
| PUT | /cart/products/{productId} | Authenticated |
| DELETE | /cart/products/{productId} | Authenticated |
| DELETE | /cart | Authenticated |
| GET | /profile | Authenticated |
| PUT | /profile | Authenticated |
| POST | /orders | Authenticated |

## Interesting Pieces of Code

The examples in this section document the original standalone Capstone implementation. Some methods were extended during integration. Follow the source file links for the current implementation and see the integration guide for the new restaurant and POS functionality.

### 1. Product Search

[ProductService.java](src/main/java/org/yearup/service/ProductService.java)

One of the required bugs caused the product search to leave out matching products.

I corrected the filtering logic so each filter is optional and both price boundaries are included.

```java
public List<Product> search(Integer categoryId, BigDecimal minPrice,
                            BigDecimal maxPrice, String subCategory)
{
    List<Product> products = categoryId != null
            ? productRepository.findByCategoryId(categoryId)
            : productRepository.findAll();

    return products.stream()
            .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
            .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
            .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
            .toList();
}
```

I used BigDecimal for price comparisons and Java streams to apply the filters.

The repository retrieves products by category when a category is selected. The remaining filters are applied in Java.

### 2. Product Updates

[ProductService.java](src/main/java/org/yearup/service/ProductService.java)

The second required bug prevented all product information from being saved correctly.

I fixed this by retrieving the existing product, updating its fields and saving it back to the database.

```java
public Product update(int productId, Product product)
{
    Product existing = productRepository.findById(productId).orElseThrow();

    existing.setName(product.getName());
    existing.setPrice(product.getPrice());
    existing.setCategoryId(product.getCategoryId());
    existing.setDescription(product.getDescription());
    existing.setSubCategory(product.getSubCategory());
    existing.setStock(product.getStock());
    existing.setFeatured(product.isFeatured());
    existing.setImageUrl(product.getImageUrl());

    return productRepository.save(existing);
}
```

This preserves the existing product identity while updating its information.

### 3. Secure Customer Registration

[AuthenticationController.java](src/main/java/org/yearup/controllers/AuthenticationController.java)

I improved registration so customers cannot assign themselves administrator permissions.

The server assigns the customer role instead of trusting the role submitted in the request.

```java
User user = userService.create(
        new User(
                0,
                newUser.getUsername(),
                newUser.getPassword(),
                "ROLE_USER"));

Profile profile = new Profile();
profile.setUserId(user.getId());

profileService.create(profile);
```

The registration method also validates password confirmation and duplicate usernames.

I used @Transactional on the registration method so account creation and profile creation are completed together.

I verified the rollback behavior by deliberately causing profile creation to fail in a separate test database.

### 4. Individual Shopping Cart Item Removal

[ShoppingCartService.java](src/main/java/org/yearup/service/ShoppingCartService.java)

The original requirements included clearing the entire shopping cart. I added the ability to remove individual products.

```java
@Transactional
public ShoppingCart removeProduct(int userId, int productId)
{
    CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

    if (row != null)
    {
        shoppingCartRepository.delete(row);
    }

    return getByUserId(userId);
}
```

The repository searches using both the customer ID and product ID.

This prevents the operation from removing another customer's cart item when the authenticated customer ID is supplied by the controller.

The updated cart is returned after the operation.

### 5. Transactional Checkout

[OrderService.java](src/main/java/org/yearup/service/OrderService.java)

Checkout was one of the most interesting parts of this project because several database operations need to work together.

```java
@Transactional
public Order checkout(int userId)
{
    List<CartItem> items = carts.findByUserIdOrderByCartItemIdAsc(userId);
    if (items.isEmpty())
    {
        throw new CheckoutException("Your cart is empty.");
    }

    Profile profile = profiles.getByUserId(userId);
    if (profile == null)
    {
        throw new CheckoutException("Profile not found.");
    }
    if (profile.getAddress() == null || profile.getAddress().length() > 100)
    {
        throw new CheckoutException("The order address must fit in 100 characters.");
    }

    Order order = orders.save(new Order(profile));
    for (CartItem item : items)
    {
        Product product = products.getById(item.getProductId());
        if (product == null || item.getQuantity() < 1)
        {
            throw new CheckoutException("Check the products and quantities in your cart.");
        }

        lines.save(new OrderLineItem(order.getOrderId(), product, item.getQuantity()));
    }

    carts.deleteAll(items);
    return order;
}
```

The transaction keeps order creation, order line items and cart cleanup together.

If an unchecked exception occurs during checkout, the transaction can roll back instead of leaving a partially completed order.

I also used pessimistic locking when retrieving the cart items.

[ShoppingCartRepository.java](src/main/java/org/yearup/repository/ShoppingCartRepository.java)

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
List<CartItem> findByUserIdOrderByCartItemIdAsc(int userId);
```

The purpose of this lock is to reduce the risk of concurrent checkout requests processing the same cart rows.

The locking behavior was observed in the automated database test output. Full concurrent checkout stress testing has not been completed.

## Testing Results

The following table records the original standalone milestone. The integrated release subsequently passed 61 backend automated tests, 101 POS automated tests, 10 working API checks and 10 manual working environment checks.

| Test Area | Result |
| --- | --- |
| Java automated tests | 30 of 30 passed |
| Insomnia assertions | 136 of 139 passed |
| Storefront acceptance | 11 of 11 passed |
| Customer isolation | 5 of 5 passed |
| Catalog image verification | 87 of 87 passed |
| Final website inspection | 6 of 6 passed |
| Live security checks | 10 of 10 passed |
| Isolated security verification | 9 of 9 passed |
| Final API smoke test | 5 of 5 passed |
| Final storefront verification | 6 of 6 passed |

The three failed Insomnia assertions were caused by the original collection expecting three default categories. Girar Market contains nine categories.

The original test expectations were preserved and the differences were documented.

Database verification also confirmed that successful checkout creates an order and its associated line items. Empty cart checkout is rejected.

No functional defects were identified during the completed final regression checks.

## Current Limitations

- Checkout creates an order but does not process real payments.
- Saved products are stored locally in the browser.
- The database contains two customer role naming conventions inherited from the starter and registration behavior.
- The original Insomnia category count assertions do not reflect the expanded catalog.
- Online orders currently support store pickup. Delivery and real payment processing are not implemented.
- Strict Hibernate schema validation is disabled because of an unresolved schema mapping mismatch.
- The historical credential audit was limited and is not a comprehensive security assessment.

## Authentication and Security

Public registration always creates a regular customer account, regardless of the requested role.

Registration validates password confirmation and duplicate usernames. Account and profile creation are completed within one database transaction.

Invalid credentials return HTTP 401. Passwords are excluded from login request string representations and user responses.

Administrative endpoints require administrator authorization. Customer operations use the authenticated identity.

The JWT signing key is supplied through an environment variable instead of being stored directly in the application configuration.

## Documentation

- [API Reference](docs/api_reference.md)
- [Testing Report](docs/testing_report.md)
- [New Things I Learned](docs/new_things_i_learned.md)
- [System Architecture](docs/architecture/system_architecture.svg)
- [UML Class Diagram](docs/architecture/class_diagram.svg)
- [Use Case Diagram](docs/architecture/use_case_diagram.svg)
- [Checkout Sequence](docs/architecture/checkout_sequence.svg)
- [Database ER Diagram](docs/architecture/database_erd.svg)

## Application Screenshots

Storefront screenshots are available in the [frontend repository](https://github.com/nebiyumekonnen10/girar_market_client).

### REST API

![Swagger API](docs/screenshots/11_swagger_api.png)

### Order Persistence

![MySQL order verification](docs/screenshots/09_order_persistence.png)

### Automated Java Testing

![Java automated test report](docs/screenshots/12_java_tests.png)

This report was generated from the Maven Surefire XML results. All 30 automated tests passed with no failures, errors or skipped tests.

### Checkout API Testing

![Insomnia checkout tests](docs/screenshots/13_insomnia_tests.png)

The screenshot shows the checkout test batch, not the entire Insomnia regression.

## What I Learned

This project helped me understand how a complete application works across the frontend, backend and database.

I gained more experience with REST APIs, Spring Boot, database relationships, authentication, debugging and automated testing.

I also learned how important it is to test individual features and then verify that they continue working together after making changes.

## Acknowledgments

This project was developed using the E Commerce API starter provided through the Java Development Academy.

The original starter provided the foundation for the application. My work focused on completing the required and optional phases, fixing the assigned bugs, adding additional functionality and creating the Girar Market shopping experience.

## Integrated Restaurant and POS Features

Customers can browse groceries and restaurant meals from the same website. Restaurant meals can be customized by size, preparation, ingredients and extra portions.

The backend calculates restaurant prices instead of trusting prices submitted by the browser. Identical customizations share a cart line, while different customizations remain separate.

Grocery and restaurant items use the same shopping cart and checkout process.

Restaurant employees can retrieve online orders through the Girar POS desktop application and advance them through these statuses:

NEW -> ACCEPTED -> PREPARING -> READY -> COMPLETED

### Integration Endpoints

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | /restaurant/menu | Public |
| POST | /restaurant/quote | Public |
| POST | /cart/restaurant/meals | Authenticated |
| POST | /cart/restaurant/drinks | Authenticated |
| POST | /cart/restaurant/sides | Authenticated |
| PUT | /cart/restaurant/{cartItemId} | Authenticated |
| DELETE | /cart/restaurant/{cartItemId} | Authenticated |
| GET | /pos/orders | Admin |
| GET | /pos/orders/{id} | Admin |
| PATCH | /pos/orders/{id}/status | Admin |

### Current Implementation

- [Restaurant menu and pricing](src/main/java/org/yearup/controllers/RestaurantController.java)
- [Customized shopping cart](src/main/java/org/yearup/controllers/RestaurantCartController.java)
- [Shared checkout](src/main/java/org/yearup/service/OrderService.java)
- [Online order management](src/main/java/org/yearup/service/PosOrderService.java)
- [Order status rules](src/main/java/org/yearup/models/OrderStatus.java)
- [Restaurant regression tests](src/test/java/org/yearup/service/RestaurantOrderingTest.java)

### Related Projects

- [Girar Market Storefront](https://github.com/nebiyumekonnen10/girar_market_client)
- [Girar POS](https://github.com/nebiyumekonnen10/girar_pos)
- [Integration Guide](docs/integration_guide.md)
- [Future Improvements](docs/future_improvements.md)

## Author

Nebiyu Mekonnen

Java Development Academy

Capstone 3 | Girar Market | 2026
