# Database Setup Guide

## Creating the Database

Connect to your MySQL server and run the following commands:

```sql
-- Create the database
CREATE DATABASE IF NOT EXISTS hotelbooking_db;

-- Select the database
USE hotelbooking_db;

-- The application will automatically create tables using JPA/Hibernate
-- with the configuration: spring.jpa.hibernate.ddl-auto=update
```

## Initial Data Setup (Optional)

After the application runs and tables are created, you can insert initial data:

```sql
-- Insert an admin user (password: admin123)
INSERT INTO users (first_name, last_name, email, password, phone_number, role, enabled, created_at, updated_at)
VALUES ('Admin', 'User', 'admin@hotelbooking.com', '$2a$10$...bcrypt_hash...', '+1234567890', 'ADMIN', true, NOW(), NOW());

-- Insert a sample hotel
INSERT INTO hotels (name, description, address, city, country, phone_number, email, star_rating, active, manager_id, created_at, updated_at)
VALUES (
    'Luxury Hotel',
    'A premium luxury hotel with world-class amenities',
    '123 Main Street',
    'New York',
    'USA',
    '+1234567890',
    'info@luxuryhotel.com',
    4.5,
    true,
    NULL,
    NOW(),
    NOW()
);

-- Insert sample rooms
INSERT INTO rooms (room_number, room_type, status, capacity, price_per_night, description, amenities, floor_number, hotel_id, active, created_at, updated_at)
VALUES 
('101', 'SINGLE', 'AVAILABLE', 1, 100.00, 'Single room with modern amenities', 'TV, WiFi, AC', 1, 1, true, NOW(), NOW()),
('102', 'DOUBLE', 'AVAILABLE', 2, 150.00, 'Double room with king bed', 'TV, WiFi, AC, Minibar', 1, 1, true, NOW(), NOW()),
('201', 'SUITE', 'AVAILABLE', 4, 250.00, 'Luxury suite with living area', 'TV, WiFi, AC, Minibar, Jacuzzi', 2, 1, true, NOW(), NOW());
```

## Database Tables

The application will create the following tables:

- **users**: User accounts and profiles
- **hotels**: Hotel information
- **rooms**: Room details
- **bookings**: Booking records
- **payments**: Payment transactions
- **reviews**: User reviews and ratings
- **notifications**: Email notifications

## Flyway Migration (Optional)

For production, consider using Flyway for database migrations.

Add dependency to pom.xml:
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

Create migration files in `src/main/resources/db/migration/`:
- V1__Initial_Schema.sql
- V2__Insert_Sample_Data.sql

