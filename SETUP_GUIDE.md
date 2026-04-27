# Quick Start Setup Guide

## Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+**
- **Git** (optional)

## Step 1: Clone/Download the Project

```bash
# If using git
git clone <repository-url>
cd hotelbooking
```

## Step 2: Install Dependencies

```bash
# Verify Java installation
java -version

# Verify Maven installation
mvn -version

# Install project dependencies
mvn clean install
```

## Step 3: Database Setup

### Create MySQL Database

```bash
# Open MySQL terminal
mysql -u root -p

# Create database
CREATE DATABASE hotelbooking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Grant permissions (if needed)
GRANT ALL PRIVILEGES ON hotelbooking_db.* TO 'root'@'localhost';
FLUSH PRIVILEGES;

# Exit MySQL
EXIT;
```

## Step 4: Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/hotelbooking_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# JWT Configuration
jwt.secret=your-super-secret-key-at-least-32-characters-long-9876543210
jwt.expiration=86400000

# Email Configuration (Gmail example)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-specific-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Stripe Configuration
stripe.api.key=sk_test_your_stripe_test_key_here
stripe.webhook.secret=whsec_your_webhook_secret_here

# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Application Name
spring.application.name=hotelbooking
```

### Important Configuration Notes:

**JWT Secret**: Generate a strong secret key:
```bash
# Using OpenSSL
openssl rand -base64 32

# Using Java
java -cp . -XstartOnFirstThread com.sun.crypto.provider.SunJCE
```

**Email Configuration (Gmail)**:
1. Enable 2-Factor Authentication on your Gmail account
2. Generate an App Password: https://myaccount.google.com/apppasswords
3. Use the generated password in `spring.mail.password`

**Stripe Setup**:
1. Create account at https://stripe.com
2. Get test API key from Dashboard → Developers → API Keys
3. Add keys to application.properties

## Step 5: Run the Application

### Option 1: Using Maven

```bash
# Development mode
mvn spring-boot:run

# The application will start on http://localhost:8080
# Swagger UI: http://localhost:8080/api/swagger-ui.html
```

### Option 2: Build and Run JAR

```bash
# Build the JAR file
mvn clean package

# Run the JAR
java -jar target/hotelbooking-0.0.1-SNAPSHOT.jar
```

### Option 3: Using IDE

1. Open project in IntelliJ IDEA or Eclipse
2. Right-click on `HotelbookingApplication.java`
3. Select "Run" or "Debug"

## Step 6: Verify Installation

### Check Application Status

```bash
# Access Swagger UI
curl http://localhost:8080/api/swagger-ui.html

# Check API health
curl http://localhost:8080/api/v3/api-docs
```

### Test Registration

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com",
    "password": "password123",
    "confirmPassword": "password123",
    "phoneNumber": "+1234567890",
    "address": "123 Test St",
    "city": "Test City",
    "country": "USA"
  }'
```

## Step 7: Create First Admin User (Optional)

After running the application, create an admin user via direct database insertion:

```bash
# Connect to MySQL
mysql -u root -p hotelbooking_db

# Generate a bcrypt hash for a password (use an online tool or Java)
# Example: password123 = $2a$10$slYQmyNdGzin7olVN3p5be3DlH.PKZbv5H8KnzzVgXXbVxzy2QIDM

INSERT INTO users 
(first_name, last_name, email, password, phone_number, role, enabled, created_at, updated_at) 
VALUES 
('Admin', 'User', 'admin@example.com', '$2a$10$slYQmyNdGzin7olVN3p5be3DlH.PKZbv5H8KnzzVgXXbVxzy2QIDM', '+1234567890', 'ADMIN', true, NOW(), NOW());
```

Login with:
- Email: `admin@example.com`
- Password: `password123`

## Port Configuration

To use a different port, add to `application.properties`:

```properties
server.port=9090
```

Or run with:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

## Troubleshooting

### Database Connection Error

```
error: Communications link failure
```

**Solution**:
- Verify MySQL is running: `mysql -u root -p`
- Check database URL in properties
- Verify username and password
- Ensure database exists

### Port Already in Use

```
error: Port 8080 already in use
```

**Solution**:
```bash
# Find process using port 8080
netstat -ano | findstr :8080  # Windows
lsof -i :8080                  # macOS/Linux

# Kill the process or use different port
```

### JWT Token Errors

```
error: JWT token validation failed
```

**Solution**:
- Clear browser cache
- Ensure jwt.secret is set correctly
- Use Bearer prefix: `Authorization: Bearer <token>`

### Email Configuration Error

```
error: Authentication failed for SMTP
```

**Solution**:
- Enable "Less secure app access" (Gmail)
- Use App Password instead of regular password
- Check SMTP settings match provider

## Performance Optimization

For production, consider:

1. **Database Connection Pooling**:
   ```properties
   spring.datasource.hikari.maximum-pool-size=20
   spring.datasource.hikari.minimum-idle=5
   ```

2. **JPA Query Optimization**:
   ```properties
   spring.jpa.properties.hibernate.jdbc.batch_size=20
   spring.jpa.properties.hibernate.order_inserts=true
   spring.jpa.properties.hibernate.order_updates=true
   ```

3. **Caching** (add Redis):
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-data-redis</artifactId>
   </dependency>
   ```

## Next Steps

1. Read the main [README.md](README.md)
2. Check [API_EXAMPLES.md](API_EXAMPLES.md) for API usage
3. Review [DATABASE_SETUP.md](DATABASE_SETUP.md) for schema details
4. Access Swagger UI for interactive API documentation

## Support

For issues or questions:
- Check application logs: `tail -f logs/application.log`
- Review Spring Boot documentation: https://spring.io/projects/spring-boot
- Contact: support@hotelbooking.com

