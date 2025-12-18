# Advanced-Programming-DB-Project

A RESTful backend application that simulates a simple food ordering system.  
The system supports CRUD operations for products and orders and provides reporting endpoints such as top-selling products and revenue over time.

This project was developed as part of the **Advanced Programming** module and demonstrates layered backend architecture, database design, transactional logic, and structured error handling.

---

## Tech Stack

- Java 21
- Spring Boot (Web, Data JPA)
- MySQL 8+
- Maven Wrapper (`./mvnw`)

---

## Project Structure

```
src/main/java/com/example/onlineorder
├── controller
│   ├── ProductController.java
│   ├── OrderController.java
│   └── ReportController.java
├── service
│   ├── ProductService.java
│   ├── OrderService.java
│   └── ReportService.java
├── repository
│   ├── ProductRepository.java
│   ├── OrderRepository.java
│   ├── OrderItemRepository.java
│   ├── ReportRepository.java
│   ├── TopProductRow.java
│   └── DailyRevenueRow.java
├── entity
│   ├── Product.java
│   ├── Order.java
│   └── OrderItem.java
├── exception
│   ├── GlobalExceptionHandler.java
│   └── NotFoundException.java
├── DbHealthController.java
└── OnlineOrderApplication.java
```

SQL and CSV files (project root):

- `1-create_tables` – database schema (tables, constraints, indexes)
- `2-load_and_transform.sql` – staging tables and CSV data loading
- `restaurant-2-orders 2.csv`
- `restaurant-2-products-price.csv`

---

## Prerequisites

- Java 21
- MySQL 8+
- (Optional) MySQL Workbench

---

## Database Configuration

The application uses:

```
spring.jpa.hibernate.ddl-auto=validate
```

This means **the database schema must already exist** before running the application.

Update the following properties in  
`src/main/resources/application.properties`:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

⚠️ Do **not** commit real database credentials to GitHub.

---

## Create Database and Tables

### Option A — MySQL Workbench

1. Open MySQL Workbench
2. Connect to your MySQL instance
3. Open `1-create_tables`
4. Execute the script

### Option B — MySQL CLI

```
mysql -u root -p < 1-create_tables
```

This creates:

- Database: `restaurant_db`
- Tables: `products`, `orders`, `order_items`
- Primary keys, foreign keys, and indexes

---

## Load Data from CSV (Staging + Transform)

CSV data is imported using **staging tables** followed by SQL transformations.

### Step 1 — Update CSV file paths

Open `2-load_and_transform.sql` and replace the CSV paths with absolute paths on your system:

```
LOAD DATA LOCAL INFILE '/absolute/path/to/restaurant-2-orders 2.csv'
LOAD DATA LOCAL INFILE '/absolute/path/to/restaurant-2-products-price.csv'
```

### Step 2 — Enable LOCAL INFILE (if required)

Client side:

```
mysql --local-infile=1 -u root -p
```

Server side (if permitted):

```
SET GLOBAL local_infile = 1;
```

### Step 3 — Run the load script

Using MySQL Workbench:

- Open `2-load_and_transform.sql`
- Execute the script

Using CLI:

```
mysql --local-infile=1 -u root -p restaurant_db < 2-load_and_transform.sql
```

The script performs the following steps:

- Loads raw CSV data into staging tables
- Inserts normalized data into core tables
- Aggregates order items
- Updates order totals

---

## Run the Application

### Option A — Maven Wrapper (recommended)

```
./mvnw spring-boot:run
```

### Option B — Build and run JAR

```
./mvnw clean package
java -jar target/online-order-*.jar
```

The application runs at:

```
http://localhost:8080
```

---

## API Endpoints

### Products

```
GET    /products
GET    /products/{id}
POST   /products
PUT    /products/{id}
DELETE /products/{id}
```

### Orders

```
POST   /orders
GET    /orders/{id}
DELETE /orders/{id}
PATCH  /orders/{id}/status?value=Pending|Completed|Cancelled
```

### Reports

```
GET /reports/top-products?type=quantity|revenue&limit=10
GET /reports/revenue-by-day?from=YYYY-MM-DD&to=YYYY-MM-DD
```

### Database Health

```
GET /db/health
```

---

## Quick Test Commands (curl)

List products:

```
curl http://localhost:8080/products
```

Top products by quantity:

```
curl "http://localhost:8080/reports/top-products?type=quantity&limit=10"
```

Revenue by day:

```
curl "http://localhost:8080/reports/revenue-by-day?from=2024-01-01&to=2024-12-31"
```

---

## Notes

- The project follows a layered architecture: **Controller → Service → Repository → Database**
- Business logic is implemented in the service layer
- Reporting endpoints use aggregation queries for analytics
- Error handling is centralized using a global exception handler

---

## License

For academic use (Advanced Programming module and Database).
