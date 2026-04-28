# API Testing Guide with cURL

## Base URL
```
http://localhost:8080
```

## 1. Register a Customer User

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CUSTOMER"
  }'
```

## 2. Register an Admin User

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }'
```

## 3. Login as Customer

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "customer@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

## 4. Login as Admin

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }'
```

## 5. Create Videos (Admin Only)

```bash
# Save the admin token first
ADMIN_TOKEN="your_admin_token_here"

# Create video 1
curl -X POST http://localhost:8080/videos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "title": "Inception",
    "director": "Christopher Nolan",
    "genre": "Science Fiction"
  }'

# Create video 2
curl -X POST http://localhost:8080/videos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "title": "The Dark Knight",
    "director": "Christopher Nolan",
    "genre": "Action"
  }'

# Create video 3
curl -X POST http://localhost:8080/videos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "title": "Interstellar",
    "director": "Christopher Nolan",
    "genre": "Science Fiction"
  }'
```

## 6. Get All Videos (Public Endpoint)

```bash
curl -X GET http://localhost:8080/videos \
  -H "Content-Type: application/json"
```

## 7. Get Video by ID (Authenticated)

```bash
# Save the customer token
CUSTOMER_TOKEN="your_customer_token_here"

curl -X GET http://localhost:8080/videos/1 \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

## 8. Update Video (Admin Only)

```bash
curl -X PUT http://localhost:8080/videos/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "title": "Inception - Updated",
    "director": "Christopher Nolan",
    "genre": "Science Fiction"
  }'
```

## 9. Rent a Video (Customer Only)

```bash
curl -X POST http://localhost:8080/videos/1/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

**Response:**
```json
{
  "id": 1,
  "videoId": 1,
  "videoTitle": "Inception",
  "rentalDate": "2024-04-28T10:30:45.123456",
  "returnDate": null,
  "isActive": true
}
```

## 10. Rent Second Video

```bash
curl -X POST http://localhost:8080/videos/2/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

## 11. Try to Rent Third Video (Should Fail - Limit Exceeded)

```bash
curl -X POST http://localhost:8080/videos/3/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

**Response (Expected Error):**
```json
{
  "timestamp": "2024-04-28T10:31:00",
  "status": 400,
  "error": "Bad Request",
  "message": "User has reached maximum active rentals limit (2)"
}
```

## 12. Get Active Rentals

```bash
curl -X GET http://localhost:8080/rentals/active \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

## 13. Get All Rentals (Including Returned)

```bash
curl -X GET http://localhost:8080/rentals \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

## 14. Return a Video

```bash
curl -X POST http://localhost:8080/videos/1/return \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

**Response:**
```json
{
  "id": 1,
  "videoId": 1,
  "videoTitle": "Inception",
  "rentalDate": "2024-04-28T10:30:45.123456",
  "returnDate": "2024-04-28T15:45:30.654321",
  "isActive": false
}
```

## 15. Now Rent Third Video (Should Succeed)

```bash
curl -X POST http://localhost:8080/videos/3/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

## 16. Delete Video (Admin Only)

```bash
curl -X DELETE http://localhost:8080/videos/1 \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## Testing Common Error Scenarios

### 1. Unauthorized Access (Missing Token)

```bash
curl -X GET http://localhost:8080/videos/1
```

**Response:**
```json
{
  "timestamp": "2024-04-28T10:32:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Unauthorized access"
}
```

### 2. Forbidden Access (Customer trying to create video)

```bash
curl -X POST http://localhost:8080/videos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" \
  -d '{
    "title": "Fake Video",
    "director": "Fake Director",
    "genre": "Fake"
  }'
```

**Response:**
```json
{
  "timestamp": "2024-04-28T10:32:30",
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to access this resource"
}
```

### 3. Resource Not Found

```bash
curl -X GET http://localhost:8080/videos/999 \
  -H "Authorization: Bearer $CUSTOMER_TOKEN"
```

**Response:**
```json
{
  "timestamp": "2024-04-28T10:33:00",
  "status": 404,
  "error": "Not Found",
  "message": "Video not found with id: 999"
}
```

### 4. Duplicate Email Registration

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "differentpassword",
    "firstName": "Jane",
    "lastName": "Smith",
    "role": "CUSTOMER"
  }'
```

**Response:**
```json
{
  "timestamp": "2024-04-28T10:33:30",
  "status": 409,
  "error": "Conflict",
  "message": "Email already registered: customer@example.com"
}
```

### 5. Invalid Credentials

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "wrongpassword"
  }'
```

**Response:**
```json
{
  "timestamp": "2024-04-28T10:34:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

## Complete Test Workflow

Here's a complete workflow to test the entire system:

```bash
#!/bin/bash

# 1. Register as customer
echo "1. Registering customer..."
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CUSTOMER"
  }' && echo "\n"

# 2. Register as admin
echo "2. Registering admin..."
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }' && echo "\n"

# 3. Login as customer
echo "3. Logging in as customer..."
CUSTOMER_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "password123"
  }')
echo $CUSTOMER_RESPONSE | jq '.'
CUSTOMER_TOKEN=$(echo $CUSTOMER_RESPONSE | jq -r '.token')

# 4. Login as admin
echo "4. Logging in as admin..."
ADMIN_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
  }')
echo $ADMIN_RESPONSE | jq '.'
ADMIN_TOKEN=$(echo $ADMIN_RESPONSE | jq -r '.token')

# 5. Create videos
echo "5. Creating videos..."
for i in 1 2 3; do
  curl -s -X POST http://localhost:8080/videos \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer $ADMIN_TOKEN" \
    -d "{
      \"title\": \"Movie $i\",
      \"director\": \"Director $i\",
      \"genre\": \"Genre $i\"
    }" | jq '.id' > /tmp/video_id_$i.txt
done && echo "\n"

# 6. Get all videos
echo "6. Getting all videos..."
curl -s -X GET http://localhost:8080/videos | jq '.' && echo "\n"

# 7. Rent videos
echo "7. Renting videos..."
VIDEO_ID_1=$(cat /tmp/video_id_1.txt | tr -d '"')
VIDEO_ID_2=$(cat /tmp/video_id_2.txt | tr -d '"')
curl -s -X POST http://localhost:8080/videos/$VIDEO_ID_1/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq '.'
curl -s -X POST http://localhost:8080/videos/$VIDEO_ID_2/rent \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq '.' && echo "\n"

# 8. Get active rentals
echo "8. Getting active rentals..."
curl -s -X GET http://localhost:8080/rentals/active \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq '.' && echo "\n"

# 9. Return a video
echo "9. Returning a video..."
curl -s -X POST http://localhost:8080/videos/$VIDEO_ID_1/return \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq '.' && echo "\n"

# 10. Get all rentals
echo "10. Getting all rental history..."
curl -s -X GET http://localhost:8080/rentals \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" | jq '.'
```

## Notes

- Replace `your_admin_token_here` and `your_customer_token_here` with actual tokens
- Tokens are valid for 24 hours
- All timestamps are in ISO-8601 format
- Use `jq` for pretty-printing JSON responses (optional)
- For Windows, use `curl.exe` or install curl via Git Bash
