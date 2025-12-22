# Banking-API

A simple REST API for basic banking operations built with Spring Boot. This project implements account management with deposit, withdraw, and transfer functionalities.

## Technologies

- Java 21
- Spring Boot 3.2.0
- Maven
- JUnit 5 & MockMvc for testing
- Docker for containerization

---

## API Endpoints

### GET /balance
Get account balance by ID.

**Query Parameters:**
- `account_id` (string): Account identifier

**Response:**
- `200 OK`: Returns balance as integer
- `404 Not Found`: Returns 0 if account doesn't exist

### POST /event
Process banking events (deposit, withdraw, transfer).

**Response:**
- `201 Created`: Returns affected account(s)
- `404 Not Found`: Returns 0 if origin account doesn't exist

### POST /reset
Clear all accounts (for testing purposes).

**Response:**
- `200 OK`: Returns "OK"

---

## Running in Development Mode

**Prerequisites:**
- Java 21 or higher
- Maven 3.6+

To run the application in development mode, use: 

```shell script
./mvnw spring-boot:run
```

The API will be available at http://localhost:8080

## Packaging the Application

To build the project and create an executable JAR:

```shell script
./mvnw clean package
```

This will produce a JAR file at `target/banking-api-0.0.1-SNAPSHOT.jar`.

Run the application with `java -jar target/banking-api-0.0.1-SNAPSHOT.jar`

## Running Tests

Run all tests:

```shell script
mvn test
```

### Test Coverage
- ✅ Unit tests for AccountService (business logic)
- ✅ Integration tests for BalanceController
- ✅ Integration tests for EventController
- ✅ Coverage of happy paths and error scenarios

---

## Docker

This project includes a `Dockerfile` for cloud deployment platforms.

**Configuration:**
- **Base image**: `eclipse-temurin:21-jdk-alpine` (lightweight and secure)
- **Exposed port**: 8080
- **Platform**: Deployed on Render

---

## Deployment

**Platform**: Render  
**Status**: ✅ Live and running  
**URL**: https://banking-api-implementation.onrender.com

### Docker Support
The application is containerized using Docker with `eclipse-temurin:21-jdk-alpine` base image for optimal performance and security.

---

## 📝 Complete Test Sequence

Here's the complete test sequence matching the specification (run against the live API):
```bash
# 1. Reset state before starting tests
curl -X POST https://banking-api-implementation.onrender.com/reset
# Expected: 200 OK

# 2. Get balance for non-existing account
curl "https://banking-api-implementation.onrender.com/balance?account_id=1234"
# Expected: 404 with body 0

# 3. Create account with initial balance
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"deposit", "destination":"100", "amount":10}'
# Expected: 201 {"destination": {"id":"100", "balance":10}}

# 4. Deposit into existing account
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"deposit", "destination":"100", "amount":10}'
# Expected: 201 {"destination": {"id":"100", "balance":20}}

# 5. Get balance for existing account
curl "https://banking-api-implementation.onrender.com/balance?account_id=100"
# Expected: 200 with body 20

# 6. Withdraw from non-existing account
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"withdraw", "origin":"200", "amount":10}'
# Expected: 404 with body 0

# 7. Withdraw from existing account
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"withdraw", "origin":"100", "amount":5}'
# Expected: 201 {"origin": {"id":"100", "balance":15}}

# 8. Transfer from existing account
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"transfer", "origin":"100", "amount":15, "destination":"300"}'
# Expected: 201 {"origin": {"id":"100", "balance":0}, "destination": {"id":"300", "balance":15}}

# 9. Transfer from non-existing account
curl -X POST https://banking-api-implementation.onrender.com/event \
  -H "Content-Type: application/json" \
  -d '{"type":"transfer", "origin":"200", "amount":15, "destination":"300"}'
# Expected: 404 with body 0
```

---

## 👤 Author

**Natalia Etsuko Ruppell Anzai**
- GitHub: [@nataliaanzai](https://github.com/nataliaanzai)

---

## 📄 License

This project was developed as part of a technical assessment.

---