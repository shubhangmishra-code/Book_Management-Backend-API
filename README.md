# Bookstore Management System

A comprehensive, production-ready REST API for managing an online bookstore built with **Spring Boot 3.2**, **Java 21**, **Spring Security 6**, **JWT Authentication**, and **Spring Data JPA**.

## 🚀 Features

- **User Authentication & Authorization**
  - User registration and login with JWT tokens
  - Role-based access control (USER, ADMIN)
  - Secure password encoding with BCrypt

- **Book Management**
  - CRUD operations for books
  - Advanced search and filtering by title, author, or genre
  - Pagination support
  - Admin-only operations

- **Order Management**
  - Create and manage orders
  - Track order status (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
  - Automatic stock management
  - Order cancellation with stock restoration

- **Security**
  - JWT-based stateless authentication
  - Global exception handling with meaningful error messages
  - Role-based access control using Spring Security
  - Validation at DTOs level

- **API Documentation**
  - Swagger/OpenAPI 3.0 integration
  - Interactive API explorer at `/swagger-ui.html`

## 🛠 Technology Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Security 6**
- **Spring Data JPA**
- **MySQL 8.0**
- **JWT (JJWT 0.11.5)**
- **Lombok**
- **Swagger/OpenAPI 3.0**
- **H2 (in-memory DB for tests)**
- **Maven**

## 📋 Prerequisites

- Java 21 or higher
- MySQL 8.0 or higher
- Maven 3.6.0 or higher

## 🔧 Setup & Installation

### 1. Clone or Extract the Project
```bash
cd bookstore
```

### 2. Configure Database

Create a MySQL database:
```sql
CREATE DATABASE bookstore_db;
```

Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookstore_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build the Project
```bash
mvn clean install
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📚 API Endpoints

### Authentication (`/api/auth`)

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "1234567890"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "username": "johndoe",
  "email": "john@example.com"
}
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
```

### Book Management (`/api/books`)

#### Get All Books (Public)
```http
GET /api/books?search=Java&page=0&size=10
```

#### Get Book by ID (Public)
```http
GET /api/books/{id}
```

#### Add Book (Admin Only)
```http
POST /api/books
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Java Programming",
  "author": "Joshua Bloch",
  "genre": "Technology",
  "isbn": "978-0-134-68599-1",
  "price": 45.99,
  "description": "Effective Java programming guide",
  "stockQuantity": 50,
  "imageUrl": "https://..."
}
```

#### Update Book (Admin Only)
```http
PUT /api/books/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "genre": "Technology",
  "isbn": "978-0-134-68599-1",
  "price": 49.99,
  "description": "Best practices in Java programming",
  "stockQuantity": 45,
  "imageUrl": "https://..."
}
```

#### Delete Book (Admin Only)
```http
DELETE /api/books/{id}
Authorization: Bearer <token>
```

#### Search by Genre
```http
GET /api/books/search/genre?genre=Technology&page=0&size=10
```

### Order Management (`/api/orders`)

#### Create Order
```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "items": [
    {
      "bookId": 1,
      "quantity": 2
    },
    {
      "bookId": 3,
      "quantity": 1
    }
  ]
}
```

#### Get User's Orders
```http
GET /api/orders?page=0&size=10
Authorization: Bearer <token>
```

#### Get Order Details
```http
GET /api/orders/{id}
Authorization: Bearer <token>
```

#### Update Order Status (Admin Only)
```http
PATCH /api/orders/{id}/status?status=SHIPPED
Authorization: Bearer <token>
```

Valid statuses: `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`

#### Cancel Order
```http
DELETE /api/orders/{id}
Authorization: Bearer <token>
```

## 📖 API Documentation

Interactive Swagger UI is available at:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON specification:
```
http://localhost:8080/v3/api-docs
```

## 🔐 Security

### Authentication Flow
1. User registers with email and password
2. Password is hashed using BCrypt
3. User logs in with email and password
4. Server returns JWT token valid for 24 hours
5. Client includes token in `Authorization: Bearer <token>` header
6. Server validates token for each request

### Role-Based Access
- **USER**: Can browse books, create and manage own orders
- **ADMIN**: Full access to books management and order status updates

### CORS Configuration
By default, CORS is enabled for all origins. Modify `SecurityConfig` to restrict as needed.

## 🗄 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(50),
  last_name VARCHAR(50),
  phone_number VARCHAR(20),
  role ENUM('USER', 'ADMIN') NOT NULL,
  enabled BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Books Table
```sql
CREATE TABLE books (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NOT NULL,
  genre VARCHAR(100),
  isbn VARCHAR(20) UNIQUE NOT NULL,
  price DECIMAL(10, 2) NOT NULL,
  description VARCHAR(1000),
  stock_quantity INT NOT NULL,
  image_url VARCHAR(500),
  created_at BIGINT NOT NULL,
  updated_at BIGINT
);
```

### Orders Table
```sql
CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  total_price DECIMAL(10, 2) NOT NULL,
  status ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
  created_at BIGINT NOT NULL,
  updated_at BIGINT,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Order Items Table
```sql
CREATE TABLE order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10, 2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);
```

## 🧪 Testing

### Using cURL

**Register:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"testuser",
    "email":"test@example.com",
    "password":"Test@123",
    "firstName":"Test",
    "lastName":"User"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test@example.com",
    "password":"Test@123"
  }'
```

**Get Books:**
```bash
curl -X GET "http://localhost:8080/api/books?search=Java&page=0&size=10"
```

**Create Order (with token):**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {"bookId": 1, "quantity": 2}
    ]
  }'
```

## 🐛 Error Handling

All errors are returned in a consistent JSON format:

```json
{
  "error": "Error message description",
  "status": 400,
  "timestamp": 1234567890
}
```

Validation errors:
```json
{
  "errors": {
    "email": "Email must be valid",
    "password": "Password must be at least 6 characters"
  },
  "status": 400,
  "timestamp": 1234567890
}
```

## 📝 Project Structure

```
bookstore/
├── src/
│   ├── main/
│   │   ├── java/com/bookstore/
│   │   │   ├── BookstoreManagementApplication.java
│   │   │   ├── config/
│   │   │   │   ├── ApplicationConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── BookController.java
│   │   │   │   └── OrderController.java
│   │   │   ├── dto/
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── BookDTO.java
│   │   │   │   ├── BookResponseDTO.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── OrderItemRequest.java
│   │   │   │   ├── OrderItemResponseDTO.java
│   │   │   │   ├── OrderRequest.java
│   │   │   │   ├── OrderResponseDTO.java
│   │   │   │   └── RegisterRequest.java
│   │   │   ├── entity/
│   │   │   │   ├── Book.java
│   │   │   │   ├── User.java
│   │   │   │   ├── Order.java
│   │   │   │   ├── OrderItem.java
│   │   │   │   └── Role.java
│   │   │   ├── exception/
│   │   │   │   ├── BookOutOfStockException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidCredentialsException.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   ├── BookRepository.java
│   │   │   │   ├── OrderItemRepository.java
│   │   │   │   ├── OrderRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/
│   │   │   │   ├── JwtService.java
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   └── service/
│   │   │       ├── AuthService.java
│   │   │       ├── BookService.java
│   │   │       └── OrderService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/bookstore/
│       │   └── BookstoreManagementApplicationTests.java
│       └── resources/
│           └── application-test.properties
└── pom.xml
```

## 🚀 Deployment

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/bookstore-management-system-1.0.0.jar
```

### Docker (Optional)

Create `Dockerfile`:
```dockerfile
FROM eclipse-temurin:21-jdk-jammy
COPY target/bookstore-management-system-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:
```bash
docker build -t bookstore-app .
docker run -p 8080:8080 bookstore-app
```

## 📄 License

This project is open source and available under the MIT License.

## 💬 Support

For issues or questions, please create an issue in the repository.

## 📋 Changelog

### Latest
- Upgraded to **Java 21**
- Added **H2** in-memory database dependency for tests (fixes context load failure)
- Fixed `LazyInitializationException` in `OrderService.getOrderById()` and `getUserOrders()` by adding `@Transactional(readOnly = true)`
- Fixed `createOrder` returning an empty items list in the response
- Added `@NotNull`, `@NotEmpty`, and `@Valid` validation to `OrderRequest.items`

---

**Created by Shubhang Mishra**

**Built with ❤️ using Spring Boot 3.2 & Java 21**
