# E-Commerce Platform

A full-featured e-commerce backend API built with Spring Boot, providing secure authentication, product management, shopping cart functionality, order processing, and Stripe payment integration.

## Features

- **User Authentication**: JWT-based authentication with role-based access control (User/Admin)
- **Product Management**: Full CRUD operations for products with pagination, sorting, and search
- **Shopping Cart**: Add, update, and remove items from cart with real-time calculations
- **Order Management**: Create orders from cart, view order history, track order status
- **Payment Processing**: Stripe integration for secure payment handling
- **Database**: MySQL with JPA/Hibernate for data persistence
- **API Documentation**: RESTful APIs with validation and proper error handling

## Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.4.4 |
| Spring Security | 6.x |
| Spring Data JPA | 3.x |
| MySQL | 8.x |
| JWT (JJWT) | 0.12.3 |
| Stripe Java SDK | 23.3.0 |
| MapStruct | 1.5.5 |
| Lombok | 1.18.38 |
| Maven | 3.x |

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- MySQL 8.0+
- Stripe account (for payment processing)

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd e-commerce
```

### 2. Configure Database

Create a MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce;
```

Update database credentials in `src/main/resources/application.properties` or use environment variables:

```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Configure Environment Variables

Create a `.env` file or set environment variables:

```bash
# JWT Configuration
export JWT_SECRET=your-256-bit-secret-key-here
export JWT_EXPIRATION=86400000

# Stripe Configuration
export STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key
export STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret

# Database
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
```

### 4. Build and Run

```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Products
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/products` | Get all products (paginated) | No |
| GET | `/api/products/{id}` | Get product by ID | No |
| GET | `/api/products/category/{category}` | Get products by category | No |
| GET | `/api/products/search?keyword={query}` | Search products | No |
| POST | `/api/products` | Create new product | Admin |
| PUT | `/api/products/{id}` | Update product | Admin |
| DELETE | `/api/products/{id}` | Soft delete product | Admin |
| DELETE | `/api/products/{id}/permanent` | Permanent delete | Admin |

### Cart
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/cart` | Get user's cart | User |
| POST | `/api/cart/add` | Add item to cart | User |
| PUT | `/api/cart/update/{itemId}` | Update cart item quantity | User |
| DELETE | `/api/cart/remove/{itemId}` | Remove item from cart | User |
| DELETE | `/api/cart/clear` | Clear entire cart | User |

### Orders
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/orders` | Get user orders | User |
| GET | `/api/orders/{id}` | Get order details | User |
| POST | `/api/orders` | Create order from cart | User |
| PUT | `/api/orders/{id}/cancel` | Cancel order | User |
| GET | `/api/orders/all` | Get all orders (admin) | Admin |
| PUT | `/api/orders/{id}/status` | Update order status | Admin |

### Payments
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/payments/create-intent` | Create Stripe payment intent | User |
| POST | `/api/payments/confirm` | Confirm payment | User |
| POST | `/api/payments/webhook` | Stripe webhook handler | No |

## Request/Response Examples

### Register User

**Request:**
```json
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "phone": "+1234567890",
  "address": "123 Main St, City, Country"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "type": "Bearer",
  "id": 1,
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["ROLE_USER"]
}
```

### Create Product (Admin Only)

**Request:**
```json
POST /api/products
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "name": "Wireless Headphones",
  "description": "High-quality wireless headphones with noise cancellation",
  "price": 199.99,
  "quantity": 50,
  "category": "Electronics",
  "imageUrl": "https://example.com/images/headphones.jpg"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Wireless Headphones",
  "description": "High-quality wireless headphones with noise cancellation",
  "price": 199.99,
  "quantity": 50,
  "category": "Electronics",
  "imageUrl": "https://example.com/images/headphones.jpg",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Add to Cart

**Request:**
```json
POST /api/cart/add
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "productId": 1,
  "quantity": 2
}
```

**Response:**
```json
{
  "id": 1,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Wireless Headphones",
      "productImage": "https://example.com/images/headphones.jpg",
      "quantity": 2,
      "unitPrice": 199.99,
      "totalPrice": 399.98
    }
  ],
  "totalItems": 2,
  "totalAmount": 399.98
}
```

### Create Payment Intent

**Request:**
```json
POST /api/payments/create-intent
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "amount": 399.98,
  "currency": "usd"
}
```

**Response:**
```json
{
  "clientSecret": "pi_3Oxxxxxxxxxxxxxxxxxx_secret_xxxxxxxx",
  "paymentIntentId": "pi_3Oxxxxxxxxxxxxxxxxxx"
}
```

## Project Structure

```
src/main/java/com/ecommerce/
├── config/                 # Configuration classes
│   ├── JpaConfig.java
│   ├── SecurityConfig.java
│   └── StripeConfig.java
├── controller/             # REST API controllers
│   ├── AuthController.java
│   ├── CartController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── ProductController.java
├── dto/                    # Data Transfer Objects
│   ├── AuthResponse.java
│   ├── CartDTO.java
│   ├── LoginRequest.java
│   ├── OrderDTO.java
│   ├── PaymentRequestDTO.java
│   ├── ProductDTO.java
│   └── RegisterRequest.java
├── entity/                 # JPA Entities
│   ├── Cart.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Product.java
│   └── User.java
├── exception/              # Custom exceptions
│   ├── BadRequestException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── repository/             # Spring Data JPA repositories
│   ├── CartItemRepository.java
│   ├── CartRepository.java
│   ├── OrderItemRepository.java
│   ├── OrderRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
├── security/               # Security configuration
│   ├── JwtAuthenticationEntryPoint.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtTokenProvider.java
├── service/                # Business logic
│   ├── CartService.java
│   ├── OrderService.java
│   ├── PaymentService.java
│   ├── ProductService.java
│   └── UserService.java
└── ECommerceApplication.java
```

## Configuration Profiles

### Development (`dev`)
- MySQL database
- Debug logging enabled
- Auto-create/update database schema

### Test (`test`)
- H2 in-memory database
- Useful for running tests without MySQL

```bash
# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Security

- **JWT Token**: Stateless authentication with configurable expiration
- **Role-Based Access**: USER and ADMIN roles
- **Password Security**: BCrypt encryption
- **Input Validation**: Bean Validation for all DTOs
- **CORS**: Configured for frontend integration

## Testing

```bash
# Run unit tests
./mvnw test

# Run with test profile
./mvnw test -Dspring.profiles.active=test
```

## Stripe Webhook Setup

1. Install Stripe CLI
2. Forward webhook events to local server:

```bash
stripe listen --forward-to localhost:8080/api/payments/webhook
```

3. Copy the webhook signing secret and update environment variables

## Deployment

### Docker (Optional)

Create a `Dockerfile`:

```dockerfile
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/ecommerce-platform-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
# Build JAR
./mvnw clean package -DskipTests

# Build Docker image
docker build -t ecommerce-platform .

# Run container
docker run -p 8080:8080 \
  -e DB_PASSWORD=your_password \
  -e JWT_SECRET=your_secret \
  -e STRIPE_SECRET_KEY=sk_test_xxx \
  ecommerce-platform
```

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License.

## Support

For questions or issues, please open an issue on the repository or contact the maintainers.

---

Built with Spring Boot.
