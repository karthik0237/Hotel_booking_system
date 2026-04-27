# Hotel Booking System - Spring Boot Backend

A comprehensive Spring Boot backend application for a hotel booking system with user authentication, hotel and room management, booking system, payment integration, reviews, and email notifications.

## Project Features

### 1. **User Authentication & Authorization**
- User registration with email verification
- JWT token-based authentication
- Role-based access control (CUSTOMER, ADMIN, STAFF)
- Secure password encryption using BCrypt
- Token expiration and refresh mechanisms

### 2. **Hotel Management**
- Add, update, delete hotel information
- Hotel search by city, name, and location
- Hotel ratings and reviews aggregation
- Hotel status management (active/inactive)
- Manager assignment

### 3. **Room Management**
- Create and manage different room types (SINGLE, DOUBLE, SUITE, DELUXE, PENTHOUSE, FAMILY)
- Room pricing and availability management
- Room capacity and amenities tracking
- Room status management (AVAILABLE, BOOKED, OCCUPIED, MAINTENANCE, UNAVAILABLE)
- Floor number tracking

### 4. **Booking Management**
- Search and filter available hotels and rooms
- Create bookings with date range validation
- Conflict detection for overlapping bookings
- Booking confirmation and cancellation
- Automatic booking reference generation
- View booking history

### 5. **Payment Integration**
- Stripe payment gateway integration
- Multiple payment methods support
- Payment status tracking (PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED)
- Secure transaction management
- Refund processing

### 6. **Review & Rating System**
- Users can leave reviews and ratings (1-5 stars)
- Review verification by admins
- Aggregate hotel ratings
- Review count tracking
- Moderation capabilities

### 7. **Notification System**
- Email notifications for booking confirmations
- Booking cancellation notifications
- Payment confirmation emails
- Admin notifications for new bookings
- Unsent notification management and retry

### 8. **API Documentation**
- Swagger/OpenAPI integration
- Interactive API documentation
- API endpoint examples and schemas

## Technology Stack

- **Java 17**: Programming language
- **Spring Boot 4.0.6**: Framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Data persistence
- **MySQL**: Database
- **JWT (JJWT)**: Token management
- **Stripe Java SDK**: Payment processing
- **Spring Mail**: Email notifications
- **Lombok**: Reduce boilerplate code
- **Springdoc OpenAPI**: API documentation
- **Maven**: Build tool

## Project Structure

```
hotelbooking/
├── src/main/java/com/karthik/hotelbooking/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Data access layer
│   ├── model/               # Entity models
│   ├── dto/                 # Data transfer objects
│   ├── security/            # Security configuration and JWT
│   ├── config/              # Application configuration
│   ├── exception/           # Custom exceptions and handlers
│   └── HotelbookingApplication.java
├── src/main/resources/
│   └── application.properties  # Configuration properties
└── pom.xml                  # Maven dependencies
```

## Models and Entities

### User
- User registration and profile management
- Roles: ADMIN, CUSTOMER, STAFF
- Contact information and address

### Hotel
- Hotel information and contact details
- Manager assignment
- Star rating aggregation
- Active/inactive status

### Room
- Room type, capacity, and pricing
- Amenities and floor number
- Status tracking
- Association with hotels

### Booking
- User and room association
- Check-in and check-out dates
- Status tracking
- Special requests
- Automatic price calculation

### Payment
- Transaction management
- Stripe integration
- Multiple payment methods
- Status tracking

### Review
- User ratings (1-5 stars)
- Review text and title
- Verification by admins
- Hotel association

### Notification
- Email notifications
- Type-based categorization
- Status tracking (sent/unsent)
- Booking association

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Hotels
- `GET /api/hotels` - Get all hotels
- `GET /api/hotels/{id}` - Get hotel details
- `POST /api/hotels` - Create hotel (ADMIN)
- `PUT /api/hotels/{id}` - Update hotel (ADMIN)
- `DELETE /api/hotels/{id}` - Delete hotel (ADMIN)
- `GET /api/hotels/search?city=` - Search by city
- `GET /api/hotels/search/name?name=` - Search by name
- `GET /api/hotels/search/location?city=&country=` - Search by location
- `PUT /api/hotels/{id}/activate` - Activate hotel (ADMIN)
- `PUT /api/hotels/{id}/deactivate` - Deactivate hotel (ADMIN)

### Rooms
- `GET /api/rooms` - Get all rooms
- `GET /api/rooms/{id}` - Get room details
- `POST /api/rooms` - Create room (ADMIN)
- `PUT /api/rooms/{id}` - Update room (ADMIN)
- `DELETE /api/rooms/{id}` - Delete room (ADMIN)
- `GET /api/rooms/hotel/{hotelId}` - Get rooms by hotel
- `GET /api/rooms/hotel/{hotelId}/available` - Get available rooms
- `GET /api/rooms/hotel/{hotelId}/type?roomType=` - Get rooms by type
- `GET /api/rooms/hotel/{hotelId}/capacity?capacity=` - Get rooms by capacity
- `PUT /api/rooms/{id}/status?status=` - Update room status (ADMIN)
- `PUT /api/rooms/{id}/activate` - Activate room (ADMIN)
- `PUT /api/rooms/{id}/deactivate` - Deactivate room (ADMIN)

### Bookings
- `POST /api/bookings` - Create booking (CUSTOMER)
- `GET /api/bookings/{id}` - Get booking details
- `GET /api/bookings/reference/{reference}` - Get booking by reference
- `GET /api/bookings/user/{userId}` - Get user bookings
- `GET /api/bookings/hotel/{hotelId}` - Get hotel bookings (ADMIN)
- `GET /api/bookings/status/{status}` - Get bookings by status (ADMIN)
- `PUT /api/bookings/{id}/status?status=` - Update booking status (ADMIN)
- `PUT /api/bookings/{id}/confirm` - Confirm booking (ADMIN)
- `PUT /api/bookings/{id}/cancel` - Cancel booking

### Payments
- `POST /api/payments/initialize/{bookingId}` - Initialize payment (CUSTOMER)
- `POST /api/payments/{paymentId}/stripe` - Process Stripe payment (CUSTOMER)
- `POST /api/payments/{paymentId}/complete` - Complete payment
- `POST /api/payments/{paymentId}/refund` - Refund payment (ADMIN)
- `GET /api/payments/{id}` - Get payment details
- `GET /api/payments/booking/{bookingId}` - Get booking payments
- `GET /api/payments/user/{userId}` - Get user payments
- `GET /api/payments/status/{status}` - Get payments by status (ADMIN)
- `GET /api/payments/hotel/{hotelId}` - Get hotel payments (ADMIN)

### Reviews
- `POST /api/reviews` - Create review (CUSTOMER)
- `GET /api/reviews/{id}` - Get review details
- `GET /api/reviews/hotel/{hotelId}` - Get hotel reviews
- `GET /api/reviews/user/{userId}` - Get user reviews
- `GET /api/reviews` - Get all reviews
- `GET /api/reviews/unverified/all` - Get unverified reviews (ADMIN)
- `PUT /api/reviews/{id}` - Update review (CUSTOMER)
- `DELETE /api/reviews/{id}` - Delete review
- `PUT /api/reviews/{id}/verify` - Verify review (ADMIN)
- `PUT /api/reviews/{id}/reject` - Reject review (ADMIN)
- `GET /api/reviews/hotel/{hotelId}/rating` - Get hotel average rating
- `GET /api/reviews/hotel/{hotelId}/count` - Get hotel review count

### Users
- `GET /api/users/{id}` - Get user profile
- `GET /api/users/email/{email}` - Get user by email (ADMIN)
- `PUT /api/users/{id}` - Update user profile
- `GET /api/users/admins/all` - Get all admins (ADMIN)
- `GET /api/users/customers/all` - Get all customers (ADMIN)
- `PUT /api/users/{id}/enable` - Enable user (ADMIN)
- `PUT /api/users/{id}/disable` - Disable user (ADMIN)

## Configuration

### Database Configuration
Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotelbooking_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### JWT Configuration
```properties
jwt.secret=your-super-secret-key-that-should-be-at-least-32-characters-long-for-security
jwt.expiration=86400000
```

### Email Configuration
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### Stripe Configuration
```properties
stripe.api.key=sk_test_your_stripe_secret_key
stripe.webhook.secret=whsec_your_webhook_secret
```

## Running the Application

### Prerequisites
- Java 17
- MySQL Server
- Maven

### Build and Run
```bash
# Clone the repository
git clone <repository-url>

# Navigate to project directory
cd hotelbooking

# Build the project
mvn clean build

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### API Documentation
Access Swagger UI at: `http://localhost:8080/api/swagger-ui.html`
OpenAPI JSON at: `http://localhost:8080/api/v3/api-docs`

## Security Features

1. **Password Security**: BCrypt hashing
2. **JWT Authentication**: Token-based stateless authentication
3. **Role-Based Access Control**: Three roles with specific permissions
4. **CORS**: Configurable cross-origin resource sharing
5. **CSRF Protection**: Disabled for API (stateless)
6. **Input Validation**: Comprehensive validation on all inputs

## Error Handling

The application includes comprehensive error handling with:
- Custom exception classes for different scenarios
- Global exception handler with appropriate HTTP status codes
- Detailed error messages and validation feedback
- Field-level validation error reporting

## Future Enhancements

1. Payment refund history tracking
2. Booking modifications (change dates/room)
3. Cancellation policy enforcement
4. Loyalty program
5. Admin dashboard analytics
6. Real-time availability updates
7. Multi-language support
8. SMS notifications
9. Room images and gallery
10. Advanced search filters

## License

This project is licensed under the MIT License.

## Support

For support, please contact: support@hotelbooking.com

