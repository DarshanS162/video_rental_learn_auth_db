# Video Rental System - RESTful API

A comprehensive Spring Boot RESTful API service for managing an online video rental system with JWT-based authentication and role-based authorization.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Setup Instructions](#setup-instructions)
- [API Endpoints](#api-endpoints)
- [Authentication](#authentication)
- [Authorization](#authorization)
- [Design Decisions](#design-decisions)
- [Running Tests](#running-tests)

## Features

### 1. User Management
- User registration with email, password, first name, last name, and role
- Password hashing using BCrypt
- JWT token-based authentication
- Two roles: CUSTOMER and ADMIN
- Default role is CUSTOMER if not specified during registration

### 2. Video Management
- Create, read, update, and delete videos (Admin only)
- Browse all available videos (Public)
- Store video details: Title, Director, Genre, Availability Status
- All videos are assumed to be available initially

### 3. Rental Management
- Customers can rent videos (max 2 active rentals per user)
- Customers can return rented videos
- Track rental history with rental date and return date
- Prevent rental limit exceedance

## Technology Stack

- **Framework**: Spring Boot 4.0.6
- **Language**: Java 17
- **Database**: MySQL 8.0
- **Authentication**: JWT (JSON Web Token)
- **Password Encoding**: BCrypt
- **ORM**: Spring Data JPA with Hibernate
- **Testing**: JUnit 5 with Mockito
- **Build Tool**: Gradle

## Project Structure

```
src/main/java/com/crio/rentalvdoauth/learnjwtauth/
├── config/
│   └── SecurityConfig.java           # Spring Security Configuration
├── controller/
│   ├── AuthController.java           # Authentication endpoints
│   ├── VideoController.java          # Video management endpoints
│   ├── RentalController.java         # Rental endpoints
│   └── RentalHistoryController.java  # Rental history endpoints
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   ├── VideoRequest.java
│   ├── VideoResponse.java
│   └── RentalResponse.java
├── entity/
│   ├── User.java
│   ├── Video.java
│   ├── Rental.java
│   └── Role.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── EmailAlreadyExistsException.java
│   ├── RentalLimitExceededException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── UserRepository.java
│   ├── VideoRepository.java
│   └── RentalRepository.java
├── security/
│   ├── CustomUserDetails.java
│   ├── CustomUserDetailsService.java
│   └── JwtAuthenticationFilter.java
├── service/
│   ├── AuthService.java
│   ├── VideoService.java
│   └── RentalService.java
├── serviceImpl/
│   ├── AuthServiceImpl.java
│   ├── VideoServiceImpl.java
│   └── RentalServiceImpl.java
├── util/
│   └── JwtUtil.java
└── LearnjwtauthApplication.java
```

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    role ENUM('CUSTOMER', 'ADMIN') NOT NULL
);
```

### Videos Table
```sql
CREATE TABLE videos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255) NOT NULL,
    genre VARCHAR(255) NOT NULL,
    available BOOLEAN NOT NULL
);
```

### Rentals Table
```sql
CREATE TABLE rentals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    rental_date DATETIME NOT NULL,
    return_date DATETIME,
    is_active BOOLEAN NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (video_id) REFERENCES videos(id)
);
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Gradle 7.0 or higher

### Step 1: Create MySQL Database

```sql
CREATE DATABASE video_rental_db;
USE video_rental_db;
```

### Step 2: Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/video_rental_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Step 3: Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication Endpoints (Public)

#### 1. Register User
```
POST /auth/register
Content-Type: application/json

{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CUSTOMER"  // Optional, defaults to CUSTOMER
}

Response: 201 Created
"User registered successfully. Email: user@example.com"
```

#### 2. Login User
```
POST /auth/login
Content-Type: application/json

{
    "email": "user@example.com",
    "password": "password123"
}

Response: 200 OK
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CUSTOMER"
}
```

### Video Endpoints

#### 1. Get All Videos (Public)
```
GET /videos
Authorization: Optional

Response: 200 OK
[
    {
        "id": 1,
        "title": "Inception",
        "director": "Christopher Nolan",
        "genre": "Science Fiction",
        "available": true
    },
    ...
]
```

#### 2. Get Video by ID (Private)
```
GET /videos/{videoId}
Authorization: Bearer {token}

Response: 200 OK
{
    "id": 1,
    "title": "Inception",
    "director": "Christopher Nolan",
    "genre": "Science Fiction",
    "available": true
}
```

#### 3. Create Video (Admin Only)
```
POST /videos
Authorization: Bearer {adminToken}
Content-Type: application/json

{
    "title": "Inception",
    "director": "Christopher Nolan",
    "genre": "Science Fiction"
}

Response: 201 Created
{
    "id": 1,
    "title": "Inception",
    "director": "Christopher Nolan",
    "genre": "Science Fiction",
    "available": true
}
```

#### 4. Update Video (Admin Only)
```
PUT /videos/{videoId}
Authorization: Bearer {adminToken}
Content-Type: application/json

{
    "title": "Inception Updated",
    "director": "Christopher Nolan",
    "genre": "Science Fiction"
}

Response: 200 OK
{
    "id": 1,
    "title": "Inception Updated",
    "director": "Christopher Nolan",
    "genre": "Science Fiction",
    "available": true
}
```

#### 5. Delete Video (Admin Only)
```
DELETE /videos/{videoId}
Authorization: Bearer {adminToken}

Response: 200 OK
"Video deleted successfully"
```

### Rental Endpoints

#### 1. Rent a Video (Customer Only)
```
POST /videos/{videoId}/rent
Authorization: Bearer {customerToken}

Response: 201 Created
{
    "id": 1,
    "videoId": 1,
    "videoTitle": "Inception",
    "rentalDate": "2024-04-28T10:30:00",
    "returnDate": null,
    "isActive": true
}

Error: 400 Bad Request (if rental limit exceeded)
{
    "timestamp": "2024-04-28T10:30:00",
    "status": 400,
    "error": "Bad Request",
    "message": "User has reached maximum active rentals limit (2)"
}
```

#### 2. Return a Video (Customer Only)
```
POST /videos/{videoId}/return
Authorization: Bearer {customerToken}

Response: 200 OK
{
    "id": 1,
    "videoId": 1,
    "videoTitle": "Inception",
    "rentalDate": "2024-04-28T10:30:00",
    "returnDate": "2024-04-28T15:45:00",
    "isActive": false
}
```

#### 3. Get User Rentals (Authenticated)
```
GET /rentals
Authorization: Bearer {token}

Response: 200 OK
[
    {
        "id": 1,
        "videoId": 1,
        "videoTitle": "Inception",
        "rentalDate": "2024-04-28T10:30:00",
        "returnDate": null,
        "isActive": true
    },
    {
        "id": 2,
        "videoId": 2,
        "videoTitle": "The Matrix",
        "rentalDate": "2024-04-27T14:00:00",
        "returnDate": "2024-04-28T12:00:00",
        "isActive": false
    }
]
```

#### 4. Get Active Rentals (Authenticated)
```
GET /rentals/active
Authorization: Bearer {token}

Response: 200 OK
[
    {
        "id": 1,
        "videoId": 1,
        "videoTitle": "Inception",
        "rentalDate": "2024-04-28T10:30:00",
        "returnDate": null,
        "isActive": true
    }
]
```

## Authentication

### JWT Token Format

The JWT token consists of three parts separated by dots:
- **Header**: Contains algorithm and token type
- **Payload**: Contains user email and token issued/expiration times
- **Signature**: HMAC-SHA256 signature

### Token Properties
- **Expiration**: 24 hours (86400000 milliseconds)
- **Algorithm**: HS256 (HMAC with SHA-256)
- **Subject**: User email

### Using the Token

Include the token in the Authorization header:
```
Authorization: Bearer {token}
```

## Authorization

### Role-Based Access Control

#### CUSTOMER Role
- Access public endpoints (register, login, view all videos)
- Access private endpoints (view specific videos, get rentals)
- **Can**: Rent and return videos
- **Cannot**: Create, update, or delete videos

#### ADMIN Role
- Access all endpoints
- **Can**: Create, update, and delete videos
- **Can**: View all videos and their rental status
- **Cannot**: Rent videos directly (designed for administrative purposes)

### Authorization Rules

| Endpoint | Method | Public | Customer | Admin |
|----------|--------|--------|----------|-------|
| /auth/register | POST | ✓ | ✓ | ✓ |
| /auth/login | POST | ✓ | ✓ | ✓ |
| /videos | GET | ✓ | ✓ | ✓ |
| /videos | POST | ✗ | ✗ | ✓ |
| /videos/{id} | GET | ✓ | ✓ | ✓ |
| /videos/{id} | PUT | ✗ | ✗ | ✓ |
| /videos/{id} | DELETE | ✗ | ✗ | ✓ |
| /videos/{id}/rent | POST | ✗ | ✓ | ✗ |
| /videos/{id}/return | POST | ✗ | ✓ | ✗ |
| /rentals | GET | ✗ | ✓ | ✓ |
| /rentals/active | GET | ✗ | ✓ | ✓ |

## Design Decisions

### 1. Role Assignment During Registration
- Users can optionally specify their role during registration
- If role is not specified, defaults to CUSTOMER
- This design allows for flexibility: both customers and admins can register through the same endpoint
- **Justification**: In a real-world scenario, you might want to restrict admin registration to an admin-only endpoint, but for this system, this approach is simpler and still effective

### 2. Rental Limit
- Maximum 2 active rentals per user
- This prevents abuse and encourages content turnover
- **Justification**: Balances user experience with resource management

### 3. Video Availability Field
- All videos are created as available
- No automatic status changes based on rental count
- **Justification**: Simplified requirement states "assume all videos are available to rent"

### 4. Rental vs Return Endpoints
- Used `/videos/{videoId}/rent` and `/videos/{videoId}/return` instead of `/rentals` CRUD
- **Justification**: More descriptive REST semantics for domain operations

### 5. Separate Rental History Endpoints
- Created `/rentals` and `/rentals/active` endpoints
- **Justification**: Allows customers to view both complete history and current active rentals

### 6. Email as Unique Identifier
- Used email instead of username for authentication
- **Justification**: More practical and user-friendly for this use case

### 7. JWT Token Configuration
- 24-hour expiration
- Stateless authentication
- **Justification**: Balances security with user convenience for a video rental system

## Running Tests

### Execute All Tests
```bash
./gradlew test
```

### Execute Specific Test Class
```bash
./gradlew test --tests AuthServiceTests
./gradlew test --tests VideoServiceTests
./gradlew test --tests RentalServiceTests
```

### Test Coverage

The test suite covers:

#### AuthServiceTests
- User registration success
- Duplicate email registration failure
- Successful login
- Invalid password handling
- Default role assignment

#### VideoServiceTests
- Video creation
- Retrieve video by ID
- Retrieve all videos
- Video update
- Video deletion
- Not found scenarios

#### RentalServiceTests
- Rent video successfully
- Rental limit exceeded
- Return video
- Get user rentals
- Get active rentals

## Error Handling

The system returns appropriate HTTP status codes and error messages:

- **200 OK**: Successful GET, PUT, POST (login)
- **201 Created**: Successful POST (register, create video, rent video)
- **400 Bad Request**: Invalid input or rental limit exceeded
- **404 Not Found**: Resource not found
- **409 Conflict**: Email already exists
- **403 Forbidden**: Insufficient permissions
- **500 Internal Server Error**: Server-side error

### Example Error Response
```json
{
    "timestamp": "2024-04-28T10:30:00",
    "status": 404,
    "error": "Not Found",
    "message": "Video not found with id: 999"
}
```

## Security Considerations

1. **Password Security**: All passwords are hashed using BCrypt with salt
2. **JWT Validation**: Every request is validated against JWT signature and expiration
3. **Role-Based Access Control**: Endpoints are protected based on user roles
4. **SQL Injection Protection**: Using JPA prevents SQL injection
5. **CSRF Protection**: Disabled for stateless API (can be enabled for web endpoints)

## Future Enhancements

1. Implement refresh token mechanism
2. Add email verification for registration
3. Implement penalty fees for late returns
4. Add video rating and review system
5. Implement pagination for list endpoints
6. Add logging and monitoring
7. Implement caching strategies
8. Add integration tests with test database
9. Implement API rate limiting
10. Add Swagger/OpenAPI documentation

## License

This project is open-source and available for educational purposes.
