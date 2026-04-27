# API Usage Examples

## Authentication

### Register a New User

```bash
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "password123",
  "confirmPassword": "password123",
  "phoneNumber": "+1234567890",
  "address": "123 Main St",
  "city": "New York",
  "country": "USA"
}

Response (201 Created):
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "role": "CUSTOMER",
  "address": "123 Main St",
  "city": "New York",
  "country": "USA",
  "enabled": true,
  "createdAt": "2024-04-27T10:00:00",
  "updatedAt": "2024-04-27T10:00:00"
}
```

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}

Response (200 OK):
{
  "token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER",
  "expiresIn": 86400
}
```

## Hotel Management

### Search Hotels by City

```bash
GET /api/hotels/search?city=New%20York
Authorization: Bearer <token>

Response (200 OK):
[
  {
    "id": 1,
    "name": "Luxury Hotel",
    "description": "A premium luxury hotel",
    "address": "123 Main Street",
    "city": "New York",
    "country": "USA",
    "phoneNumber": "+1234567890",
    "email": "info@luxuryhotel.com",
    "starRating": 4.5,
    "active": true,
    "managerId": null,
    "createdAt": "2024-04-27T10:00:00",
    "updatedAt": "2024-04-27T10:00:00"
  }
]
```

### Create Hotel (Admin Only)

```bash
POST /api/hotels
Content-Type: application/json
Authorization: Bearer <admin_token>

{
  "name": "Grand Hotel",
  "description": "5-star luxury hotel",
  "address": "456 Park Avenue",
  "city": "Los Angeles",
  "country": "USA",
  "phoneNumber": "+1987654321",
  "email": "info@grandhotel.com",
  "starRating": 5.0
}

Response (201 Created):
{
  "id": 2,
  "name": "Grand Hotel",
  "description": "5-star luxury hotel",
  "address": "456 Park Avenue",
  "city": "Los Angeles",
  "country": "USA",
  "phoneNumber": "+1987654321",
  "email": "info@grandhotel.com",
  "starRating": 5.0,
  "active": true,
  "managerId": null,
  "createdAt": "2024-04-27T11:00:00",
  "updatedAt": "2024-04-27T11:00:00"
}
```

## Room Management

### Get Available Rooms in a Hotel

```bash
GET /api/rooms/hotel/1/available
Authorization: Bearer <token>

Response (200 OK):
[
  {
    "id": 1,
    "roomNumber": "101",
    "roomType": "SINGLE",
    "status": "AVAILABLE",
    "capacity": 1,
    "pricePerNight": 100.00,
    "description": "Single room with modern amenities",
    "amenities": "TV, WiFi, AC",
    "floorNumber": 1,
    "active": true,
    "hotelId": 1,
    "createdAt": "2024-04-27T10:00:00",
    "updatedAt": "2024-04-27T10:00:00"
  }
]
```

### Create Room (Admin Only)

```bash
POST /api/rooms
Content-Type: application/json
Authorization: Bearer <admin_token>

{
  "roomNumber": "301",
  "roomType": "DELUXE",
  "capacity": 2,
  "pricePerNight": 200.00,
  "description": "Deluxe room with premium amenities",
  "amenities": "TV, WiFi, AC, Minibar, Jacuzzi",
  "floorNumber": 3,
  "hotelId": 1
}

Response (201 Created):
{
  "id": 4,
  "roomNumber": "301",
  "roomType": "DELUXE",
  "status": "AVAILABLE",
  "capacity": 2,
  "pricePerNight": 200.00,
  "description": "Deluxe room with premium amenities",
  "amenities": "TV, WiFi, AC, Minibar, Jacuzzi",
  "floorNumber": 3,
  "active": true,
  "hotelId": 1,
  "createdAt": "2024-04-27T11:30:00",
  "updatedAt": "2024-04-27T11:30:00"
}
```

## Booking

### Create a Booking

```bash
POST /api/bookings
Content-Type: application/json
Authorization: Bearer <customer_token>

{
  "roomId": 1,
  "checkInDate": "2024-05-15",
  "checkOutDate": "2024-05-18",
  "numberOfGuests": 1,
  "specialRequests": "Early check-in requested"
}

Response (201 Created):
{
  "id": 1,
  "bookingReference": "BK3A7F2E1",
  "roomId": 1,
  "checkInDate": "2024-05-15",
  "checkOutDate": "2024-05-18",
  "status": "PENDING",
  "totalPrice": 300.00,
  "specialRequests": "Early check-in requested",
  "numberOfGuests": 1,
  "createdAt": "2024-04-27T12:00:00",
  "updatedAt": "2024-04-27T12:00:00",
  "bookedAt": "2024-04-27T12:00:00",
  "cancelledAt": null,
  "userId": 1,
  "userEmail": "john@example.com",
  "hotelName": "Luxury Hotel",
  "roomNumber": "101"
}
```

## Payments

### Initialize Payment

```bash
POST /api/payments/initialize/1
Authorization: Bearer <customer_token>

Response (201 Created):
{
  "id": 1,
  "transactionId": "TXN3A7F2E1B2C",
  "bookingId": 1,
  "userId": 1,
  "amount": 300.00,
  "paymentMethod": null,
  "status": "PENDING",
  "stripePaymentIntentId": null,
  "description": "Payment for booking: BK3A7F2E1",
  "createdAt": "2024-04-27T12:05:00",
  "updatedAt": "2024-04-27T12:05:00",
  "processedAt": null
}
```

### Process Stripe Payment

```bash
POST /api/payments/1/stripe
Authorization: Bearer <customer_token>

{
  "stripeToken": "tok_visa"
}

Response (200 OK):
{
  "id": 1,
  "transactionId": "TXN3A7F2E1B2C",
  "bookingId": 1,
  "userId": 1,
  "amount": 300.00,
  "paymentMethod": "STRIPE",
  "status": "COMPLETED",
  "stripePaymentIntentId": "pi_1234567890",
  "description": "Payment for booking: BK3A7F2E1",
  "createdAt": "2024-04-27T12:05:00",
  "updatedAt": "2024-04-27T12:06:00",
  "processedAt": "2024-04-27T12:06:00"
}
```

## Reviews

### Create a Review

```bash
POST /api/reviews
Content-Type: application/json
Authorization: Bearer <customer_token>

{
  "hotelId": 1,
  "bookingId": 1,
  "rating": 5,
  "title": "Excellent stay!",
  "reviewText": "The hotel was amazing with great service and comfortable rooms. Highly recommended!"
}

Response (201 Created):
{
  "id": 1,
  "hotelId": 1,
  "userId": 1,
  "bookingId": 1,
  "rating": 5,
  "title": "Excellent stay!",
  "reviewText": "The hotel was amazing with great service and comfortable rooms. Highly recommended!",
  "verified": false,
  "createdAt": "2024-04-27T14:00:00",
  "updatedAt": "2024-04-27T14:00:00",
  "userName": "John Doe",
  "hotelName": "Luxury Hotel"
}
```

### Get Hotel Reviews

```bash
GET /api/reviews/hotel/1
Authorization: Bearer <token>

Response (200 OK):
[
  {
    "id": 1,
    "hotelId": 1,
    "userId": 1,
    "bookingId": 1,
    "rating": 5,
    "title": "Excellent stay!",
    "reviewText": "The hotel was amazing...",
    "verified": true,
    "createdAt": "2024-04-27T14:00:00",
    "updatedAt": "2024-04-27T14:00:00",
    "userName": "John Doe",
    "hotelName": "Luxury Hotel"
  }
]
```

## Error Responses

### 404 Not Found

```json
{
  "timestamp": "2024-04-27T10:00:00",
  "message": "Hotel not found with id : '999'",
  "details": "uri=/api/hotels/999"
}
```

### 400 Bad Request - Validation

```json
{
  "timestamp": "2024-04-27T10:00:00",
  "message": "Validation failed",
  "details": "uri=/api/auth/register",
  "errors": {
    "email": "Email should be valid",
    "password": "Password should have at least 6 characters"
  }
}
```

### 401 Unauthorized

```json
{
  "timestamp": "2024-04-27T10:00:00",
  "status": 401,
  "message": "Unauthorized: Authentication is required",
  "error": "Full authentication is required to access this resource",
  "path": "/api/bookings"
}
```

### 403 Forbidden

```json
{
  "timestamp": "2024-04-27T10:00:00",
  "message": "Access denied",
  "details": "uri=/api/hotels (only ADMIN can access)"
}
```

## Common HTTP Status Codes

- **200 OK**: Successful GET request
- **201 Created**: Successful POST request (resource created)
- **204 No Content**: Successful DELETE request
- **400 Bad Request**: Validation error or invalid parameters
- **401 Unauthorized**: Missing or invalid token
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists or booking conflict
- **500 Internal Server Error**: Server error

