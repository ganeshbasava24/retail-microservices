# Retail Microservices Project

A Spring Boot microservices architecture for a simple retail platform with API Gateway, Product Service, Order Service, Kafka messaging, and PostgreSQL database.

## Project Structure

```
retail-microservices/
├── api-gateway/          # API Gateway with rate limiting and filters
├── product-service/      # Product management service
├── order-service/        # Order management service
├── common/               # Common classes and models
├── docker-compose.yml    # Docker Compose for PostgreSQL and Kafka
└── pom.xml              # Parent POM
```

## Features

- **API Gateway**: Routes requests to microservices with rate limiting and filters
- **Product Service**: CRUD operations for products
- **Order Service**: CRUD operations for orders with Kafka integration
- **Kafka**: Asynchronous messaging for order events
- **PostgreSQL**: Relational database for data persistence
- **Rate Limiting**: Request rate limiting using Bucket4j
- **URL Mapping & Filters**: Gateway filters for request/response manipulation

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker and Docker Compose
- PostgreSQL (or use Docker)
- Kafka (or use Docker)

## Getting Started

### 1. Start Infrastructure (PostgreSQL & Kafka)

```bash
docker-compose up -d
```

This will start:
- PostgreSQL on `localhost:5432`
- Kafka on `localhost:9092`
- Zookeeper on `localhost:2181`

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run Services

#### API Gateway (Port 8080)
```bash
cd api-gateway
mvn spring-boot:run
```

#### Product Service (Port 8081)
```bash
cd product-service
mvn spring-boot:run
```

#### Order Service (Port 8082)
```bash
cd order-service
mvn spring-boot:run
```

## API Endpoints

### Product Service

**Base URL**: `http://localhost:8080/api/products` (through Gateway) or `http://localhost:8081/products`

- `GET /products` - Get all products
- `GET /products/{id}` - Get product by ID
- `POST /products` - Create new product
- `PUT /products/{id}` - Update product
- `DELETE /products/{id}` - Delete product

**Example Request**:
```json
POST /api/products
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 999.99,
  "stock": 50
}
```

### Order Service

**Base URL**: `http://localhost:8080/api/orders` (through Gateway) or `http://localhost:8082/orders`

- `GET /orders` - Get all orders
- `GET /orders/{id}` - Get order by ID
- `GET /orders/customer/{customerId}` - Get orders by customer
- `POST /orders` - Create new order
- `PATCH /orders/{id}/status` - Update order status
- `DELETE /orders/{id}` - Delete order

**Example Request**:
```json
POST /api/orders
{
  "productId": 1,
  "quantity": 2,
  "totalPrice": 1999.98,
  "customerId": "CUST001"
}
```

## Kafka Topics

The application creates and uses the following Kafka topic:
- `order-events` - Order creation and status update events

### Event Format
```json
{
  "orderId": "ORD-12345abc",
  "productId": 1,
  "quantity": 2,
  "totalPrice": 1999.98,
  "customerId": "CUST001",
  "status": "PENDING",
  "eventType": "ORDER_CREATED"
}
```

## Database Schema

### Products Table
```sql
CREATE TABLE products (
  id BIGINT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  price DECIMAL(19,2) NOT NULL,
  stock INTEGER NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP
);
```

### Orders Table
```sql
CREATE TABLE orders (
  id BIGINT PRIMARY KEY,
  order_id VARCHAR(100) NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INTEGER NOT NULL,
  total_price DECIMAL(19,2) NOT NULL,
  customer_id VARCHAR(100) NOT NULL,
  status VARCHAR(50) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP
);
```

## Rate Limiting

The API Gateway implements rate limiting with the following configuration:
- **Replenish Rate**: 10 requests per minute
- **Burst Capacity**: 20 requests

This is configurable in the `application.yml` file.

## Testing

```bash
# Test Product Service
curl -X GET http://localhost:8080/api/products

# Test Order Service
curl -X GET http://localhost:8080/api/orders

# Create a Product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Product","description":"Test","price":99.99,"stock":10}'

# Create an Order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"totalPrice":199.98,"customerId":"CUST001"}'
```

## Configuration

### Database Configuration
Edit the `application.yml` in each service:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/retail_db
    username: postgres
    password: postgres
```

### Kafka Configuration
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
```

## Monitoring

### Check Service Health
- API Gateway: `http://localhost:8080`
- Product Service: `http://localhost:8081/products/health`
- Order Service: `http://localhost:8082/orders/health`

### View Kafka Topics
```bash
docker exec retail-kafka kafka-topics.sh --list --bootstrap-server localhost:9092
```

## Troubleshooting

1. **Database connection errors**: Ensure PostgreSQL is running and the database `retail_db` exists
2. **Kafka connection errors**: Ensure Kafka and Zookeeper are running
3. **Port already in use**: Change the port numbers in `application.yml` files
4. **Build errors**: Ensure Java 17+ is installed: `java -version`

## Dependencies

- Spring Boot 3.1.5
- Spring Cloud 2022.0.4
- Spring Data JPA
- Spring Kafka
- PostgreSQL Driver
- Bucket4j (Rate Limiting)
- Lombok

## License

MIT License

## Author

Ganesh Raj