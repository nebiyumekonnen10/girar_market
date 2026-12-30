# Girar Market API Reference

## Overview

Girar Market uses a REST API built with Java 17, Spring Boot, Spring Security, Spring Data JPA and MySQL.

Base URL: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui/index.html

The API contains 21 endpoints across six controllers.

## Authentication

Public endpoints do not require authentication.

Protected endpoints require a valid JWT in the Authorization header.

```http
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

Administrative endpoints require administrator authorization.

The authenticated user's identity is determined from the security principal rather than a user ID supplied by the client.

## Endpoint Summary

| Method | Endpoint | Access | Success |
| --- | --- | --- | --- |
| POST | /login | Public | 200 |
| POST | /register | Public | 201 |
| GET | /categories | Public | 200 |
| GET | /categories/{id} | Public | 200 |
| GET | /categories/{categoryId}/products | Public | 200 |
| POST | /categories | Admin | 201 |
| PUT | /categories/{id} | Admin | 200 |
| DELETE | /categories/{id} | Admin | 204 |
| GET | /products | Public | 200 |
| GET | /products/{id} | Public | 200 |
| POST | /products | Admin | 201 |
| PUT | /products/{id} | Admin | 200 |
| DELETE | /products/{id} | Admin | 204 |
| GET | /cart | Authenticated | 200 |
| POST | /cart/products/{productId} | Authenticated | 201 |
| PUT | /cart/products/{productId} | Authenticated | 200 |
| DELETE | /cart/products/{productId} | Authenticated | 200 |
| DELETE | /cart | Authenticated | 200 |
| GET | /profile | Authenticated | 200 |
| PUT | /profile | Authenticated | 200 |
| POST | /orders | Authenticated | 201 |

## 1. Authentication

Controller: AuthenticationController

### POST /login

Authenticates an existing user and returns a JWT and user information.

Request example:

```json
{
  "username": "examplecustomer",
  "password": "YOUR_PASSWORD"
}
```

Response structure:

```json
{
  "token": "YOUR_JWT_TOKEN",
  "user": {
    "id": 1,
    "username": "examplecustomer"
  }
}
```

The response example shows selected fields only.

The JWT is also returned in the Authorization response header.

Responses:

- 200 OK: Authentication successful.
- 400 Bad Request: Missing or blank login fields.
- 401 Unauthorized: Invalid username or password.

### POST /register

Creates a user account and an associated customer profile.

Request example:

```json
{
  "username": "examplecustomer",
  "password": "YOUR_PASSWORD",
  "confirmPassword": "YOUR_PASSWORD",
  "role": "USER"
}
```

All four fields must be nonempty.

The password and confirmation must match.

The role field is retained for compatibility with the starter client. Public registration always assigns ROLE_USER, even if ROLE_ADMIN is requested.

The user account and associated profile are created within one transaction. A profile creation failure rolls back the registration.

Passwords are not included in the returned user information.

Responses:

- 201 Created: User account created.
- 400 Bad Request: Duplicate username, mismatched passwords or invalid request.

The examples use placeholders rather than actual account credentials.

## 2. Categories

Controller: CategoriesController

### GET /categories

Returns all categories.

The expanded Girar Market catalog contains nine categories.

### GET /categories/{id}

Returns a category by its identifier.

Returns 404 Not Found if the category does not exist.

### GET /categories/{categoryId}/products

Returns the products belonging to the specified category.

Returns 404 Not Found if the category does not exist.

An existing category without products returns an empty list.

### POST /categories

Creates a category. Administrator access is required.

Request example:

```json
{
  "name": "Example Department",
  "description": "Example category description"
}
```

Returns 201 Created with the saved category.

### PUT /categories/{id}

Updates an existing category. Administrator access is required.

Request example:

```json
{
  "name": "Updated Department",
  "description": "Updated category description"
}
```

Returns 200 OK with the updated category or 404 Not Found.

### DELETE /categories/{id}

Deletes an existing category. Administrator access is required.

Returns 204 No Content or 404 Not Found.

Database foreign key constraints may prevent deletion when products still reference the category.

## 3. Products

Controller: ProductsController

### GET /products

Returns products matching the supplied filters.

All query parameters are optional.

| Parameter | Type | Description |
| --- | --- | --- |
| cat | Integer | Category identifier |
| minPrice | Decimal | Minimum product price |
| maxPrice | Decimal | Maximum product price |
| subCategory | String | Product subcategory |

Examples:

```http
GET /products
GET /products?cat=1
GET /products?minPrice=10
GET /products?maxPrice=5
GET /products?minPrice=5&maxPrice=15
GET /products?subCategory=Organic
GET /products?cat=1&minPrice=5&maxPrice=15
```

Returns 200 OK with matching products.

Multiple filters can be combined.

The storefront also provides text search and validates the selected price range.

Text search is not a separate REST endpoint.

### GET /products/{id}

Returns a product by its identifier.

Returns 200 OK or 404 Not Found.

### POST /products

Creates a product. Administrator access is required.

Example request:

```json
{
  "name": "Example Grocery Product",
  "price": 8.99,
  "categoryId": 1,
  "description": "Example product description",
  "subCategory": "Grocery",
  "stock": 50,
  "featured": false,
  "imageUrl": "example.webp"
}
```

Use an existing category identifier and a valid image filename.

Returns 201 Created with the saved product.

### PUT /products/{id}

Updates an existing product. Administrator access is required.

Uses a product request body containing the updated values.

Returns 200 OK or 404 Not Found.

The product update bug was fixed so that editable product information is saved correctly.

### DELETE /products/{id}

Deletes an existing product. Administrator access is required.

Returns 204 No Content or 404 Not Found.

Database foreign key constraints may prevent deletion of referenced products.

## 4. Shopping Cart

Controller: ShoppingCartController

All shopping cart operations require authentication.

Each customer has an independent shopping cart.

### GET /cart

Returns the authenticated customer's shopping cart.

Returns 200 OK.

### POST /cart/products/{productId}

Adds a product to the customer's cart.

No request body is required.

Adding an existing product increases its quantity.

Returns 201 Created with the updated cart or 404 Not Found when the product cannot be found.

### PUT /cart/products/{productId}

Changes the quantity of a product already in the customer's cart.

Request example:

```json
{
  "quantity": 3
}
```

The quantity must be a positive integer.

Only the quantity is accepted by the quantity request DTO.

Responses:

- 200 OK: Quantity updated.
- 400 Bad Request: Missing or invalid quantity.
- 404 Not Found: Cart item not found.

### DELETE /cart/products/{productId}

Removes an individual product from the authenticated customer's cart.

Returns 200 OK with the resulting cart.

This is an additional feature implemented beyond the original cart requirements.

### DELETE /cart

Clears the authenticated customer's shopping cart.

Returns 200 OK with the resulting cart.

Other customers' shopping carts are not affected.

### Cart Data Integrity

The shopping_cart table contains a unique constraint on user_id and product_id.

This prevents duplicate database rows for the same customer and product.

Cart operations are scoped to the authenticated customer.

The Save for Later feature uses browser storage and is not a separate API endpoint.

## 5. Customer Profile

Controller: ProfileController

### GET /profile

Returns the authenticated customer's profile.

Returns 200 OK or 404 Not Found.

### PUT /profile

Updates the authenticated customer's profile.

Request example:

```json
{
  "firstName": "Example",
  "lastName": "Customer",
  "phone": "5550100",
  "email": "customer@example.com",
  "address": "100 Sample Street",
  "city": "Seattle",
  "state": "WA",
  "zip": "98101"
}
```

Returns 200 OK with the updated profile or 404 Not Found.

The customer cannot select another user's profile by supplying a different user ID.

The authenticated identity determines which profile is updated.

## 6. Checkout

Controller: OrderController

### POST /orders

Creates an order using the authenticated customer's shopping cart and profile.

No request body is required.

The checkout process:

1. Identifies the authenticated customer.
2. Retrieves the customer's cart items.
3. Rejects an empty cart.
4. Retrieves the customer's profile.
5. Validates the order address.
6. Creates the order.
7. Retrieves and validates each purchased product and quantity.
8. Saves the order line items.
9. Removes the purchased cart rows.
10. Completes the database transaction.
11. Returns the created order.

Responses:

- 201 Created: Order successfully created.
- 400 Bad Request: Checkout validation failed.
- 401 Unauthorized: Missing authenticated user.

Checkout validation includes:

- The cart cannot be empty.
- A customer profile must exist.
- The address cannot be null or exceed 100 characters.
- Purchased products must exist.
- Product quantities must be at least one.

OrderService uses a transaction to prevent partially saved orders.

The sales price is stored in each order line item to preserve historical purchase information.

Checkout does not process real payments or deduct inventory in the current version.

## HTTP Status Codes

| Code | Meaning |
| --- | --- |
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request without a response body |
| 400 | Invalid request or checkout validation failure |
| 401 | Authentication required or invalid credentials |
| 403 | Insufficient permissions |
| 404 | Requested resource not found |

These are the normal success responses and documented validation outcomes.

Unexpected database or application failures may produce other responses.

## Testing the API

The API was tested using Insomnia, Maven tests, MySQL Workbench and the Girar Market storefront.

Final regression results:

- Java automated tests: 30 of 30 passed.
- Insomnia assertions: 136 of 139 passed.
- Customer isolation checks: 5 of 5 passed.
- Live security checks: 10 of 10 passed.
- Isolated security verification: 9 of 9 passed.
- Final API smoke test: 5 of 5 passed.

The three Insomnia assertion differences were caused by the original collection expecting three categories instead of the expanded nine category catalog.

See testing_report.md for the complete testing summary.

## Related Documentation

- [System Architecture](architecture/system_architecture.svg)
- [UML Class Diagram](architecture/class_diagram.svg)
- [Use Case Diagram](architecture/use_case_diagram.svg)
- [Checkout Sequence Diagram](architecture/checkout_sequence.svg)
- [Database ER Diagram](architecture/database_erd.svg)

## Author

Nebiyu Mekonnen

Java Development Academy

Capstone 3
