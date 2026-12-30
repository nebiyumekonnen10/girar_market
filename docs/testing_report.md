# Girar Market Testing Report

## Overview

I tested Girar Market throughout development and completed a final
regression review after implementing the required features, optional
phases and additional improvements.

The goal was to make sure the application worked correctly across
the REST API, database and customer website.

Final regression date: December 29, 2026.

## Testing Environment

| Component | Environment |
| --- | --- |
| Java | Amazon Corretto 17 |
| Framework | Spring Boot 4.0.2 |
| IDE | IntelliJ IDEA |
| Build tool | Maven |
| Production style local database | MySQL |
| Automated test database | H2 |
| API testing | Insomnia |
| Database verification | MySQL Workbench |
| Frontend testing | Web browser |
| Backend URL | http://localhost:8080 |

## Final Results

| Testing Area | Passed | Total |
| --- | --- | --- |
| Java automated tests | 30 | 30 |
| Insomnia assertions | 136 | 139 |
| Frontend acceptance checks | 11 | 11 |
| Customer isolation checks | 5 | 5 |
| New product image file checks | 31 | 31 |
| Final website checks | 6 | 6 |
| Live security checks | 10 | 10 |
| Isolated security verification | 9 | 9 |
| Full catalog image availability | 87 | 87 |
| Final API smoke test | 5 | 5 |
| Final storefront verification | 6 | 6 |

These results represent different types of verification and are
reported separately rather than combined into one test count.

## 1. Java Automated Tests

The automated tests were executed using Maven.

| Test Class | Passed | Failed |
| --- | --- | --- |
| ProductRepositoryTest | 1 | 0 |
| ProductServiceTest | 2 | 0 |
| ShoppingCartServiceTest | 10 | 0 |
| ProfileServiceTest | 5 | 0 |
| OrderServiceTest | 6 | 0 |
| AuthenticationControllerTest | 6 | 0 |
| Total | 30 | 0 |

Result: PASS

The tests cover product filtering, product updates, shopping cart
operations, profile management and checkout behavior.

H2 and Mockito were used in the automated testing environment.

The MySQL database was also tested separately because an in-memory
database does not reproduce every MySQL behavior.

## 2. Insomnia API Regression

I used the official Capstone 3 Insomnia collection to verify the
REST API.

| Test Batch | Passed | Total |
| --- | --- | --- |
| Authentication, category reads and initial search | 22 | 23 |
| Product price filters | 9 | 9 |
| Category administration | 20 | 22 |
| Product update and restoration | 12 | 12 |
| Shopping cart | 37 | 37 |
| Customer profile | 20 | 20 |
| Checkout | 15 | 15 |
| Empty cart checkout | 1 | 1 |
| Total | 136 | 139 |

Assertion pass rate: 97.84 percent.

### Documented Assertion Differences

The original grocery store database contains three categories.
Girar Market expands the catalog to nine categories.

Three assertions in the original Insomnia collection use fixed
category counts.

| Scenario | Expected | Actual |
| --- | --- | --- |
| Retrieve existing categories | 3 | 9 |
| Retrieve categories after creating one | 4 | 10 |
| Retrieve categories after deleting the test category | 3 | 9 |

Category creation, retrieval, updating and deletion worked correctly.

The original collection was preserved rather than changing its
expected results to make every assertion pass.

The three differences are explained by the customized catalog.
No functional defect was identified in these three scenarios.

## 3. Required Capstone Features

| Requirement | Result |
| --- | --- |
| Category retrieval | PASS |
| Category retrieval by ID | PASS |
| Products by category | PASS |
| Administrator category creation | PASS |
| Administrator category update | PASS |
| Administrator category deletion | PASS |
| Product search bug fix | PASS |
| Product update bug fix | PASS |

## 4. Optional Features and Additional Improvements

| Feature | Result |
| --- | --- |
| Retrieve customer shopping cart | PASS |
| Add products to cart | PASS |
| Update product quantity | PASS |
| Clear shopping cart | PASS |
| Remove individual cart product | PASS |
| Retrieve customer profile | PASS |
| Update customer profile | PASS |
| Create order | PASS |
| Create order line items | PASS |
| Clear purchased cart items | PASS |
| Reject empty cart checkout | PASS |

## 5. Frontend Acceptance Testing

The updated Girar Market storefront was tested against the
running backend API.

| Check | Result |
| --- | --- |
| Display all 87 products | PASS |
| Prioritize Ethiopian products | PASS |
| Display nine departments | PASS |
| Minimum price filter | PASS |
| Maximum price filter | PASS |
| Combined price range | PASS |
| Invalid price range validation | PASS |
| Reset filters | PASS |
| Combined category and subcategory filtering | PASS |
| Cart and saved product behavior | PASS |
| Checkout | PASS |

Result: 11 of 11 passed.

## 6. Customer Isolation

Two customer accounts were used to verify that customer data
remained separate.

| Check | Result |
| --- | --- |
| First customer can access their cart | PASS |
| Second customer cannot see first customer's cart | PASS |
| Second customer can add products independently | PASS |
| First customer's cart remains unchanged | PASS |
| Each customer can access their own profile | PASS |

Result: 5 of 5 passed.

The application identifies the customer through the authenticated
security principal rather than accepting an arbitrary user ID.

## 7. Database Verification

The live MySQL database was inspected using MySQL Workbench.

| Item | Verified Result |
| --- | --- |
| Database tables | 7 |
| Database columns | 43 |
| Primary keys | 7 |
| Foreign keys | 7 |
| Products | 87 |
| Categories | 9 |
| Test orders at final database checkpoint | 4 |
| Order line items at final database checkpoint | 9 |

The order and order line counts represent the final regression
checkpoint rather than permanent expected database totals.

The shopping cart table also contains a composite unique constraint
on user_id and product_id.

This prevents duplicate rows for the same customer and product.

### Checkout Verification

A final Insomnia checkout created an order containing:

| Product | Quantity | Unit Price | Line Total |
| --- | --- | --- | --- |
| Organic Bananas | 1 | $3.99 | $3.99 |
| Organic Carrots | 1 | $2.79 | $2.79 |
| Total | 2 | | $6.78 |

The order and both order line items were verified in MySQL.

An additional checkout request with an empty cart returned
HTTP 400 Bad Request and did not create another order.

## 8. Database Setup and Seed Testing

The database setup and Girar Market seed script were tested in
an isolated test database.

| Stage | Products | Categories |
| --- | --- | --- |
| Original grocery store database | 62 | 3 |
| After Girar Market seed | 87 | 9 |
| After running seed again | 87 | 9 |

The seed script was verified to avoid duplicate insertions when
executed more than once.

Six proposed product additions were skipped because matching
products already existed in the original catalog.

The original product records were preserved.

A database backup was created before catalog modifications.
A complete restoration of that backup was not tested.

## 9. Product Image Verification

All 31 new product image files were confirmed to exist in the
frontend project.

The final website review also included visual product image checks.

The expanded catalog contains 25 newly inserted products because
six proposed additions already existed in the original database.

## 10. Final Website Verification

| Check | Result |
| --- | --- |
| Homepage, logo and banner | PASS |
| Product and department counts | PASS |
| Product image display | PASS |
| Mobile layout | PASS |
| Browser console application errors | PASS |
| Cart cleanup after testing | PASS |

Result: 6 of 6 passed.

## 11. Authentication and Security Verification

Six additional automated tests cover customer registration, prevention of administrator registration, password confirmation, duplicate usernames, unknown users and password redaction.

Ten live security checks passed, including invalid login attempts and unauthorized access to protected endpoints.

### Isolated Security Testing

The separate girar_market_test database was used with the API on port 8081.

| Verification | Result |
| --- | --- |
| Test database isolation | PASS |
| Isolated API startup | PASS |
| Database connection verification | PASS |
| Administrator privilege prevention | PASS |
| Customer profile creation | PASS |
| Password response protection | PASS |
| Administrator endpoint restrictions | PASS |
| Registration transaction rollback | PASS |
| Working database count preservation | PASS |

### Registration Transaction Rollback

A temporary MySQL trigger deliberately rejected profile creation in the isolated database.

The registration request returned HTTP 500. Subsequent database checks confirmed that no failed account remained.

| Verification | Actual |
| --- | --- |
| Failed registration accounts remaining | 0 |
| Temporary triggers remaining | 0 |
| Working database users | 4 |
| Working database profiles | 4 |
| Working database orders | 4 |
| Test database users | 4 |
| Test database profiles | 4 |
| Test database orders | 0 |

The temporary trigger was removed. One successful security test account remains in the isolated database.

The HTTP response and database counts support successful rollback. The intentional trigger error log was not retained in this report.

### Final Application Verification

After restoring the working API on port 8080, all five smoke checks passed.

The API returned 87 products and nine categories. Customer login succeeded, and the profile and cart endpoints returned HTTP 200.

All six final storefront checks also passed.

## 12. Testing Limitations

The project is an academic ecommerce application.

The following areas were not fully tested or implemented:

- Real payment processing.
- Inventory deduction during checkout.
- Simultaneous checkout stress testing.
- Production load and performance testing.
- Complete database backup restoration.
- Comprehensive authentication security testing.
- Cross browser and device compatibility testing.
- Integration with the Girar POS application.

Registration role restrictions, password confirmation and password redaction were improved and tested.

The security checks are not a comprehensive penetration test.

Strict Hibernate schema validation remains unresolved. The application uses the existing schema with automatic schema management disabled.

The historical credential audit was limited in scope.

## 13. Conclusion

All required Capstone features, optional phases and implemented
additional features passed their recorded functional checks.

All 30 automated Java tests passed.

The official Insomnia collection passed 136 of 139 assertions.
The remaining three differences are documented catalog count
expectations.

The application was also verified through the customer website,
MySQL database and customer isolation checks.

Testing helped me understand that a feature working in the browser
does not automatically mean that the backend and database are
working correctly. Checking all three layers helped me find
problems and confirm that the application behaved as expected.

## Related Documentation

- [API Reference](api_reference.md)
- [System Architecture](architecture/system_architecture.svg)
- [Checkout Sequence](architecture/checkout_sequence.svg)
- [Database ER Diagram](architecture/database_erd.svg)

## Author

Nebiyu Mekonnen

Java Development Academy

Capstone 3
