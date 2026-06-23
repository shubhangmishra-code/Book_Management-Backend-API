# Bookstore Management System - Setup Guide

## Prerequisites
- Java 17 or higher installed
- MySQL 8.0 or higher running
- Maven 3.6.0 or higher installed
- IDE: IntelliJ IDEA, Eclipse, or VS Code with Java extensions

## Step-by-Step Setup

### 1. Database Configuration

#### Create Database
```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE bookstore_db;

-- Verify creation
SHOW DATABASES;
```

#### Configure Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookstore_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 2. Build & Run

#### Using Maven
```bash
# Clean build
mvn clean install

# Run the application
mvn spring-boot:run
```

#### Using IDE
1. Open project in IDE
2. Right-click on `BookstoreManagementApplication.java`
3. Click "Run" or press `Shift+F10`

#### Verify Application Started
Open browser and navigate to:
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health Check: http://localhost:8080/actuator/health (if enabled)

### 3. Create Sample Data (Optional)

After application starts, register users and create books:

```bash
# Register Admin User
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@bookstore.com",
    "password": "AdminPass@123",
    "firstName": "Admin",
    "lastName": "User"
  }'

# Register Regular User
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "customer",
    "email": "customer@bookstore.com",
    "password": "Customer@123",
    "firstName": "John",
    "lastName": "Customer"
  }'
```

### 4. Project Customization

#### Change JWT Expiration
Edit `application.properties`:
```properties
jwt.expiration=86400000  # 24 hours in milliseconds
```

#### Change Server Port
```properties
server.port=9090
```

#### Enable SQL Logging
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## Troubleshooting

### Issue: "Connection refused" to MySQL
**Solution:**
```bash
# Check if MySQL is running
# Windows: Services > MySQL
# Linux/Mac: brew services list
# Start MySQL if needed
mysql.server start  # macOS
sudo service mysql start  # Linux
```

### Issue: "Port 8080 already in use"
**Solution:**
```bash
# Windows: Find process using port 8080
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac:
lsof -i :8080
kill -9 <PID>
```

### Issue: "Access denied for user 'root'@'localhost'"
**Solution:**
- Check MySQL username and password in `application.properties`
- Reset MySQL password if needed
- Create new MySQL user with bookstore access

### Issue: "Table doesn't exist" on startup
**Solution:**
Ensure `spring.jpa.hibernate.ddl-auto=update` is set in `application.properties`. Tables will be created automatically.

## Architecture Decisions

### Why JWT over Session?
- Stateless authentication suitable for microservices
- Easier to scale horizontally
- Better for mobile and API clients

### Why DTO Pattern?
- Decouples API from database schema
- Enables independent evolution
- Better validation control

### Why Pagination?
- Prevents loading large datasets
- Improves performance
- Better user experience

## Next Steps

1. **Add CORS Configuration** for frontend integration
2. **Implement Email Notifications** for order confirmations
3. **Add Payment Gateway Integration** (Stripe, PayPal)
4. **Implement Cart Management** with persistent cart
5. **Add Reviews and Ratings** system
6. **Implement Search Analytics** to track popular books
7. **Add User Profile Management** endpoints
8. **Implement Wishlist Feature** for books

## Production Deployment

### Before Deployment
1. [ ] Change JWT secret to a strong, random value
2. [ ] Use environment variables for sensitive data
3. [ ] Enable HTTPS/TLS
4. [ ] Set `spring.jpa.hibernate.ddl-auto=validate`
5. [ ] Configure proper logging
6. [ ] Set up database backups
7. [ ] Enable security headers
8. [ ] Implement rate limiting
9. [ ] Set up monitoring and alerts
10. [ ] Configure CORS properly

### Environment Variables
```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://prod-db:3306/bookstore_db
export SPRING_DATASOURCE_USERNAME=prod_user
export SPRING_DATASOURCE_PASSWORD=strong_password_here
export JWT_SECRET=your_secure_secret_key
export JWT_EXPIRATION=86400000
```

## Testing Checklist

- [ ] User Registration
- [ ] User Login
- [ ] Get all books
- [ ] Search books
- [ ] Create order
- [ ] Update order status
- [ ] Cancel order
- [ ] Admin can add book
- [ ] Admin can update book
- [ ] Admin can delete book
- [ ] Regular user cannot delete books
- [ ] Proper error messages for validation failures

## Support & Documentation

- Swagger/OpenAPI: http://localhost:8080/swagger-ui.html
- Spring Boot Docs: https://spring.io/projects/spring-boot
- Spring Security: https://spring.io/projects/spring-security
- JPA/Hibernate: https://hibernate.org/orm/

---

**Happy Coding! 🚀**
