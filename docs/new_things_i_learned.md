# New Things I Learned

## Overview

During Girar Market, I had the opportunity to apply what I learned
in class while exploring additional tools and techniques.

I wanted to understand not only how to make the application work,
but also how to make it reliable, maintainable and easier to use.

## 1. Independent Learning

### Pessimistic Database Locking

Location: ShoppingCartRepository.java and OrderService.java

I explored how database locking can protect records when multiple
requests attempt to access the same data.

During checkout, cart rows are locked to help prevent two requests
from purchasing the same cart items simultaneously.

This helped me understand concurrency and why database operations
need to account for more than one request at a time.

Concurrent checkout stress testing remains a future improvement.

### Idempotent SQL Scripts

Location: database/seed_girar_market.sql

I learned how to create a database seed script that can be executed
multiple times without inserting duplicate records.

Instead of replacing the original grocery store database, I
preserved the existing products and added Ethiopian groceries.

The original database contained 62 products and three categories.
After running the seed script, it contained 87 products and nine
categories.

Running the script again produced the same totals.

This taught me how to introduce new data without unnecessarily
destroying existing information.

### GitHub CLI Automation

Tool: GitHub CLI and PowerShell

In class, we learned Git, GitHub, branches, commits and project
management.

For Girar Market, I explored using GitHub CLI to manage project
issues, pull requests and project board status from the terminal.

Commands I worked with include:

- gh auth login
- gh issue list
- gh issue close
- gh pr create
- gh pr merge
- gh project item-list
- gh project item-edit

This helped me understand how repetitive development tasks can
be automated and how larger projects can be managed efficiently.

### Browser Local Storage

Location: Frontend market.js

I explored how a website can store information in the browser
without creating an additional backend endpoint.

The Save for Later feature allows customers to temporarily move
products out of their active shopping cart.

Saved products can be accessed again using the same browser.

I also learned that browser storage has limitations. It does not
automatically synchronize between devices or provide the same
customer isolation as a server side database.

### WebP Image Optimization

Location: Frontend images/products

I explored using WebP images for the expanded product catalog.

Product images are an important part of an ecommerce website,
but large image files can increase loading times.

I used optimized images to keep the storefront visually appealing
while reducing unnecessary image file sizes.

This helped me understand that frontend performance depends on
more than JavaScript and backend response times.

## 2. Advanced Application of Classroom Concepts

### Transactional Checkout

Location: OrderService.java

I applied Spring transaction management to the checkout process.

Checkout involves creating an order, saving its order line items
and removing purchased items from the shopping cart.

These operations belong to one transaction.

If a runtime exception occurs during checkout, the transaction
can roll back rather than leaving an incomplete order.

This helped me understand why related database operations should
be treated as one business operation.

### Composite Unique Constraints

Location: shopping_cart database table

The shopping cart uses a unique constraint containing both
user_id and product_id.

This means that the same customer cannot have multiple database
rows for the same product.

Instead, the application updates the quantity of the existing
cart item.

I learned how database constraints and Java business logic can
work together to protect data integrity.

### Customer Data Isolation

Location: ShoppingCartController.java, ProfileController.java
and OrderController.java

I applied authentication concepts to make sure customers can
access their own cart, profile and checkout information.

The application identifies the customer using the authenticated
security principal instead of trusting a user ID supplied by
the frontend.

I tested this behavior using two separate customer accounts.

All five customer isolation checks passed.

### Database Backup and Isolated Testing

Before modifying the product catalog, I created a database backup.

I also used a separate test database to verify the original
database setup and the custom seed script.

This allowed me to test changes without putting my existing
application data at unnecessary risk.

The backup was created successfully, although a complete restore
test was not performed.

### Layered Testing and Regression Testing

I applied classroom testing concepts to a larger application.

I used Mockito for service tests, H2 for database tests,
Insomnia for API testing and MySQL Workbench for live database
verification.

I also tested the actual customer website.

Final results included:

- 30 of 30 automated Java tests passed.
- 136 of 139 Insomnia assertions passed.
- 11 of 11 frontend acceptance checks passed.
- 5 of 5 customer isolation checks passed.

The three Insomnia assertion differences were caused by the
expanded category catalog.

This taught me to investigate why a test fails instead of
assuming that every failed assertion means the application
has a functional defect.

### Responsive Frontend Design

Location: Frontend market.css, market.js and index.html

I applied frontend development concepts to create a storefront
that works on desktop and mobile screens.

I also improved the product filtering experience, shopping cart
interaction, category navigation and checkout layout.

This helped me understand how frontend design decisions affect
the usability of a backend application.

### Secure Account Registration

Location: AuthenticationController.java

I learned why an application should not trust the role requested by a customer during registration.

I changed registration to assign the customer role on the server and added password confirmation validation.

This helped me understand the difference between authenticating a user and deciding what that user is allowed to do.

### Controlled Transaction Failure Testing

I used an isolated MySQL database to deliberately cause profile creation to fail during registration.

After the request failed, I checked the database to confirm that the user account had not been partially saved.

This helped me understand how to verify transaction rollback rather than assuming that a transaction annotation guarantees the expected behavior.

### Environment Based Configuration

I learned how to keep database credentials and JWT signing keys outside tracked source files.

I also worked with separate IntelliJ run configurations for the working application and isolated testing.

This helped me understand how configuration can change between environments without modifying Java source code.

## 3. Connection to Classroom Learning

The following concepts were introduced in the classroom or
provided through the Capstone starter project:

- Java and object oriented programming.
- Maven and dependency management.
- Spring Boot and REST APIs.
- Controllers, services and repositories.
- Spring Data JPA.
- SQL and relational databases.
- Authentication and authorization.
- Git and GitHub.
- Mockito and H2 testing.
- Insomnia API testing.

Girar Market gave me an opportunity to combine these concepts
into a complete ecommerce application.

## 4. Classroom References

- Workbook 1b: Git and GitHub.
- Workbook 7a: Introduction to SQL.
- Workbook 8a: Getting to Know Spring Boot.
- Workbook 9a: REST and Spring Boot.
- Capstone 3: E-Commerce API and Site.
- Capstone 3: Testing with Insomnia.

Workbook 8a covers Mockito service testing and H2 data layer
testing on pages 111 through 119.

Workbook 1b introduces Git command line concepts and GitHub
project management features.

The independent learning section describes techniques explored
during this project rather than claiming that every related
concept was absent from the entire curriculum.

## 5. Personal Reflection

Girar Market helped me understand how the different parts of
a software application work together.

I became more comfortable working with APIs, databases,
authentication, testing and frontend integration.

One of the most important things I learned was that completing
a feature is only part of the development process. I also need
to verify that it works correctly, protects existing data and
does not break other features.

I want to continue developing these skills by eventually
connecting Girar Market to my previous Girar POS project.

## Author

Nebiyu Mekonnen

Java Development Academy

Capstone 3
