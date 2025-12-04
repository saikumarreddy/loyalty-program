# Loyalty Program Platform

A production-ready backend system for managing customer reward points lifecycle using Spring Boot 3.x, MongoDB, and Apache Kafka.

## 🚀 Features

- **Customer Management**: Register customers, manage profiles, and tier-based reward multipliers
- **Transaction Processing**: Capture transactions and automatically calculate reward points
- **Points Ledger**: Track earning, spending, expiration, and balance with complete audit trail
- **Redemption Engine**: Process redemptions against catalog of products/services
- **Event-Driven Architecture**: Kafka-based async processing for scalability
- **Dual API Support**: RESTful endpoints + GraphQL for flexible querying
- **Production-Ready**: Comprehensive monitoring, logging, and error handling

## 📋 Technology Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.2.0
- **Database**: MongoDB 7.0
- **Message Broker**: Apache Kafka 7.5
- **API Documentation**: Swagger/OpenAPI 3.0
- **Monitoring**: Spring Boot Actuator + Prometheus
- **Testing**: JUnit 5, Testcontainers
- **Build Tool**: Maven 3.9
- **Containerization**: Docker & Docker Compose

## 🏗️ Architecture

### Domain-Driven Design

```
├── Customer Domain      # Customer profiles and tier management
├── Transaction Domain   # Financial transactions and points calculation
├── Rewards Domain       # Points ledger and balance tracking
└── Redemption Domain    # Catalog and redemption processing
```

### Event Flow

```
Transaction Created → Kafka Event → Points Issued → Ledger Updated
Redemption Request → Points Validated → Points Deducted → Kafka Event
```

## 🛠️ Prerequisites

- Java 21 or higher
- Docker Desktop
- Maven 3.9+ (optional, Maven wrapper included)
- 8GB RAM minimum
- Ports available: 8080, 8081, 9092, 27017

## 🚀 Quick Start

### 1. Clone and Navigate

```bash
cd C:\Users\aakaa\.gemini\antigravity\scratch\loyalty-program-platform
```

### 2. Start Infrastructure with Docker Compose

```bash
# Start all services (MongoDB, Kafka, Application)
docker-compose up -d

# View logs
docker-compose logs -f loyalty-app

# Check service health
docker-compose ps
```

### 3. Verify Services

- **Application**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **GraphQL Playground**: http://localhost:8080/graphiql
- **Actuator Health**: http://localhost:8080/actuator/health
- **MongoDB Admin**: http://localhost:8081 (user: admin, pass: admin123)

## 📚 API Documentation

### REST API Endpoints

#### Customer Management
```bash
# Register a new customer
POST /api/v1/customers
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "tier": "BRONZE"
}

# Get customer profile
GET /api/v1/customers/{customerId}

# Update customer tier
PUT /api/v1/customers/{customerId}/tier?tier=SILVER
```

#### Transaction Processing
```bash
# Create a transaction (automatically calculates points)
POST /api/v1/transactions
{
  "customerId": "CUST-SAMPLE01",
  "amount": 100.00,
  "type": "PURCHASE",
  "merchantName": "Amazon"
}

# Get customer transactions
GET /api/v1/transactions/customer/{customerId}
```

#### Points Management
```bash
# Get points balance
GET /api/v1/points/customer/{customerId}/balance

# Get points history
GET /api/v1/points/customer/{customerId}/history

# Manual points adjustment (admin)
POST /api/v1/points/adjust?customerId=CUST-001&points=500&reason=Bonus
```

#### Redemption
```bash
# Get redemption catalog
GET /api/v1/redemptions/catalog

# Create redemption
POST /api/v1/redemptions
{
  "customerId": "CUST-SAMPLE01",
  "catalogItemId": "ITEM-001",
  "pointsToRedeem": 1000.0
}

# Get customer redemptions
GET /api/v1/redemptions/customer/{customerId}
```

### GraphQL Examples

```graphql
# Query customer with points balance
query {
  customer(customerId: "CUST-SAMPLE01") {
    firstName
    lastName
    tier
    totalPointsEarned
  }
  pointsBalance(customerId: "CUST-SAMPLE01") {
    currentBalance
    lifetimeEarned
  }
}

# Create transaction mutation
mutation {
  createTransaction(input: {
    customerId: "CUST-SAMPLE01"
    amount: 150.00
    type: PURCHASE
    merchantName: "Best Buy"
  }) {
    transactionId
    pointsEarned
  }
}
```

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Generate Coverage Report
```bash
mvn test jacoco:report
# Open: target/site/jacoco/index.html
```

### Test with Sample Data

The application automatically seeds sample data on startup:
- 4 sample customers (CUST-SAMPLE01 to CUST-SAMPLE04)
- 8 catalog items (gift cards, coffee, movie tickets, etc.)

## 📊 Monitoring & Observability

### Actuator Endpoints

```bash
# Health check
curl http://localhost:8080/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics

# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Application info
curl http://localhost:8080/actuator/info
```

### Kafka Topics

Monitor Kafka topics for event processing:

```bash
# List topics
docker exec -it loyalty-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Consume transaction events
docker exec -it loyalty-kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic transaction-events \
  --from-beginning
```

## 🔧 Configuration

### Environment Profiles

- **dev**: Development (default) - localhost MongoDB and Kafka
- **staging**: Staging environment - external services
- **prod**: Production - optimized settings, security hardening

```bash
# Run with specific profile
java -jar target/loyalty-program-platform-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

### Key Configuration Properties

```yaml
# Points calculation
loyalty.transaction.points-per-dollar: 10
loyalty.points.expiration-days: 365

# Tier multipliers
loyalty.points.tier-multipliers:
  BRONZE: 1.0
  SILVER: 1.5
  GOLD: 2.0
  PLATINUM: 3.0
```

## 🏗️ Development

### Local Development (without Docker)

1. Start MongoDB:
```bash
mongod --dbpath /path/to/data
```

2. Start Kafka:
```bash
# Start Zookeeper
zookeeper-server-start config/zookeeper.properties

# Start Kafka
kafka-server-start config/server.properties
```

3. Run Application:
```bash
mvn spring-boot:run
```

### Build Application

```bash
# Build JAR
mvn clean package

# Skip tests
mvn clean package -DskipTests

# Build Docker image
docker build -t loyalty-program-platform:latest .
```

## 📁 Project Structure

```
loyalty-program-platform/
├── src/main/java/com/loyalty/platform/
│   ├── config/              # Configuration classes
│   ├── controller/v1/       # REST controllers
│   ├── domain/              # Domain models (DDD)
│   │   ├── customer/
│   │   ├── transaction/
│   │   ├── rewards/
│   │   └── redemption/
│   ├── dto/                 # Data Transfer Objects
│   ├── exception/           # Exception handling
│   ├── graphql/             # GraphQL resolvers
│   ├── kafka/               # Kafka producers/consumers
│   ├── repository/          # MongoDB repositories
│   └── service/             # Business logic
├── src/main/resources/
│   ├── application.yml      # Base configuration
│   ├── application-dev.yml  # Dev configuration
│   └── graphql/schema.graphqls
├── src/test/               # Tests
├── scripts/                # Data seeding scripts
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## 🔐 Security Considerations

For production deployment:

1. Enable authentication for MongoDB
2. Configure Kafka SSL/SASL
3. Add API authentication (JWT/OAuth2)
4. Enable HTTPS/TLS
5. Configure CORS policies
6. Set up rate limiting
7. Use secrets management (Vault, AWS Secrets Manager)

## 🐛 Troubleshooting

### Application won't start

```bash
# Check if ports are available
netstat -an | findstr "8080 9092 27017"

# Check Docker logs
docker-compose logs loyalty-app
```

### Kafka connection issues

```bash
# Verify Kafka is running
docker-compose ps kafka

# Check Kafka logs
docker-compose logs kafka
```

### MongoDB connection issues

```bash
# Verify MongoDB is running
docker-compose ps mongodb

# Connect to MongoDB shell
docker exec -it loyalty-mongodb mongosh loyalty_program_db
```

## 📈 Performance Tuning

- **MongoDB Indexes**: Automatically created on customerId, email, tier
- **Kafka Partitions**: 3 partitions per topic for parallelism
- **Connection Pooling**: Configured for MongoDB and Kafka
- **JVM Options**: Adjust heap size for production: `-Xmx2g -Xms1g`

## 🤝 Contributing

1. Follow Domain-Driven Design principles
2. Write tests for new features (>80% coverage)
3. Update API documentation
4. Follow existing code style
5. Add logging for important operations

## 📝 License

MIT License - See LICENSE file for details

## 📞 Support

For issues and questions:
- Email: support@loyaltyprogram.com
- Documentation: http://localhost:8080/swagger-ui.html
- Health Status: http://localhost:8080/actuator/health

---

**Built with ❤️ using Spring Boot, MongoDB, and Kafka**
