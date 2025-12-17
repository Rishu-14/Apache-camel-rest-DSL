# Apache Camel REST DSL Project

A comprehensive demonstration of Apache Camel with REST DSL, camel-servlet, and advanced routing patterns.

## Features

✅ **REST DSL with camel-servlet** - HTTP endpoint handling
✅ **JSON File I/O** - Read and write user data to JSON files
✅ **pollEnrich Pattern** - Demonstrate data enrichment strategies
✅ **Direct Routes** - Internal synchronous routing
✅ **Dynamic Headers** - Custom header processing and injection
✅ **Content-Type Handling** - Proper JSON content-type management
✅ **Error Handling** - Comprehensive exception handling
✅ **Request/Response Logging** - Full request tracing

## Project Structure

```
├── src/main/java/com/example/camel/
│   ├── CamelRestApplication.java          # Spring Boot entry point
│   ├── User.java                          # POJO for User entity
│   ├── processor/
│   │   ├── DynamicHeaderProcessor.java    # Adds dynamic headers
│   │   └── ResponseEnrichmentProcessor.java # Enriches response
│   └── routes/
│       ├── RestRoute.java                 # REST endpoint configuration
│       ├── DirectRoute.java               # Business logic routes
│       └── UtilityRoute.java              # Error handling & utilities
├── src/main/resources/
│   └── application.properties              # Spring Boot configuration
├── data/
│   ├── input/                             # Sample JSON files
│   │   ├── user-001.json
│   │   ├── user-002.json
│   │   └── all-users.json
│   └── output/                            # Output directory for writes
└── pom.xml                                # Maven configuration

```

## REST API Endpoints

### 1. Get User by ID
```bash
GET http://localhost:8080/api/users/{id}
```

**Example:**
```bash
curl -X GET http://localhost:8080/api/users/001 \
  -H "Content-Type: application/json"
```

**Response:**
```json
{
  "id": "001",
  "name": "John Doe",
  "email": "john.doe@company.com",
  "department": "Engineering"
}
```

### 2. Get All Users (using pollEnrich)
```bash
GET http://localhost:8080/api/users/all
```

**Example:**
```bash
curl -X GET http://localhost:8080/api/users/all \
  -H "Content-Type: application/json"
```

**Response:**
```json
[
  {
    "id": "001",
    "name": "John Doe",
    "email": "john.doe@company.com",
    "department": "Engineering"
  },
  ...
]
```

### 3. Create New User
```bash
POST http://localhost:8080/api/users
Content-Type: application/json
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Cooper",
    "email": "alice.cooper@company.com",
    "department": "HR"
  }'
```

**Response:**
```json
{
  "status": "success",
  "userId": "20231217143025123"
}
```

### 4. Update User
```bash
PUT http://localhost:8080/api/users/{id}
Content-Type: application/json
```

**Example:**
```bash
curl -X PUT http://localhost:8080/api/users/001 \
  -H "Content-Type: application/json" \
  -d '{
    "id": "001",
    "name": "John Updated",
    "email": "john.updated@company.com",
    "department": "Engineering"
  }'
```

---

## Request Flow Inside Camel

### Flow Diagram

```
┌─────────────────┐
│  HTTP Request   │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────────────────┐
│ REST Endpoint (camel-servlet)                   │
│ - Receives HTTP request                         │
│ - Parses URL parameters & body                  │
│ - Sets up Exchange object                       │
└────────┬────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────┐
│ RestRoute.java                                  │
│ - Routes to appropriate handler                 │
│ - Calls DynamicHeaderProcessor                  │
│ - Sets headers & correlation ID                 │
└────────┬────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────┐
│ Direct Route                                    │
│ - direct:read-user-from-file                    │
│ - direct:write-user-to-file                     │
│ - Handles business logic                        │
│ - Reads/writes JSON files                       │
│ - Marshals/Unmarshals data                      │
└────────┬────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────┐
│ Response Enrichment                             │
│ - Adds processing time header                   │
│ - Includes correlation ID                       │
│ - Sets content-type                             │
└────────┬────────────────────────────────────────┘
         │
         ▼
┌─────────────────┐
│ HTTP Response   │
└─────────────────┘
```

---

## Detailed Request Processing

### Example: GET /api/users/001

**1. REST Endpoint Reception (RestRoute.java)**
```
GET /api/users/001
HTTP Headers:
  - Path parameter: id=001
  - Auto-set Content-Type: application/json
```

**2. REST Handler**
```
- Camel creates Exchange object
- Sets body to empty or provided
- Sets headers from HTTP request
```

**3. DynamicHeaderProcessor Processing**
```
Headers Added:
- X-Timestamp: 1702816800000
- X-Correlation-ID: ID-lenovo-12345-ABCDE
- Content-Type: application/json
```

**4. Direct Route Invocation**
```
to("direct:read-user-from-file")
  - Header filename set to: "user-001.json"
  - Route starts processing
```

**5. DirectRoute Processing (DirectRoute.java)**
```
from("direct:read-user-from-file")
  ├─ Log message
  ├─ Check if filename header exists
  ├─ Read file: file:data/input/user-001.json
  ├─ Unmarshal JSON to JsonNode
  └─ Body now contains: {"id":"001",...}
```

**6. Response Enrichment**
```
ResponseEnrichmentProcessor:
  - Calculate processing time
  - Add X-Processing-Time header
  - Maintain X-Correlation-ID
```

**7. HTTP Response**
```
HTTP/1.1 200 OK
Content-Type: application/json
X-Correlation-ID: ID-lenovo-12345-ABCDE
X-Processing-Time: 45ms

{
  "id": "001",
  "name": "John Doe",
  "email": "john.doe@company.com",
  "department": "Engineering"
}
```

---

## Understanding Camel Components

### 1. **REST DSL (camel-rest)**
- Provides fluent API for defining REST endpoints
- Auto-generates servlet routes
- Handles HTTP method mapping (GET, POST, PUT, DELETE)
- Manages content negotiation

### 2. **camel-servlet**
- Embedded servlet container support
- HTTP endpoint handling
- Request/response mapping
- Integration with Spring Boot

### 3. **File Component (camel-file)**
- Reads from `file:data/input/`
- Writes to `file:data/output/`
- Options:
  - `noop=true` - Don't delete file after reading
  - `fileName=${header.filename}` - Dynamic filename

### 4. **Direct Component**
- Synchronous in-VM routing
- No persistence or retry
- Fast route chaining
- Same thread execution

### 5. **pollEnrich**
```java
.pollEnrich("file:data/input?noop=true", 2000)
```
- Polls an external source for additional data
- 2000ms timeout
- Useful for enriching messages with external data
- Used in "Get All Users" endpoint

### 6. **JSON Marshalling**
```java
.marshal().json()    // Object → JSON String
.unmarshal().json()  // JSON String → Object
```
- Handled by camel-jackson
- Automatic POJO conversion
- Content-Type negotiation

---

## Key Patterns Demonstrated

### Pattern 1: Dynamic Headers
```java
exchange.getIn().setHeader("X-Correlation-ID", correlationId);
exchange.getIn().setHeader("X-Timestamp", System.currentTimeMillis());
```
- Track requests across systems
- Correlation for debugging
- Custom metadata

### Pattern 2: Direct Routes
```java
.to("direct:read-user-from-file")
```
- Synchronous processing
- Reusable business logic
- Clean separation of concerns

### Pattern 3: pollEnrich
```java
.pollEnrich("file:data/input?noop=true&fileName=all-users.json", 2000)
```
- Fetch additional data from source
- Add enrichment data to message
- Timeout after 2 seconds

### Pattern 4: Content-Type Handling
```java
.setHeader("Content-Type", constant("application/json"))
exchange.setHeader(Exchange.CONTENT_TYPE, "application/json");
```
- Ensure proper MIME type
- Client understands response format
- Framework auto-negotiation

---

## Running the Application

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Or execute the JAR:
```bash
java -jar target/camel-rest-dsl-1.0.0.jar
```

### Access
- Application: `http://localhost:8080/api/users`
- Camel Console (if enabled): `http://localhost:8080/actuator`

---

## Testing with cURL

### Test 1: Read User
```bash
curl -v http://localhost:8080/api/users/001
```

### Test 2: Get All Users (pollEnrich)
```bash
curl -v http://localhost:8080/api/users/all
```

### Test 3: Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@example.com","department":"IT"}'
```

### Test 4: Update User
```bash
curl -X PUT http://localhost:8080/api/users/001 \
  -H "Content-Type: application/json" \
  -d '{"id":"001","name":"Updated Name","email":"updated@example.com","department":"Engineering"}'
```

---

## Logging Output Example

When making requests, you'll see logs like:

```
2023-12-17 10:30:15 - DynamicHeaderProcessor - Dynamic headers added - Correlation ID: ID-lenovo-57E8-1702816215345
2023-12-17 10:30:15 - RestRoute - Incoming GET request for user: 001
2023-12-17 10:30:15 - DirectRoute - Starting file read operation for: user-001.json
2023-12-17 10:30:15 - DirectRoute - Reading file: data/input/user-001.json
2023-12-17 10:30:15 - ResponseEnrichmentProcessor - Response enriched - Processing Time: 23ms, Correlation ID: ID-lenovo-57E8-1702816215345
```

---

## Exchange Object in Camel

The Exchange object carries data through routes:

```java
Exchange
├─ In Message (Request)
│  ├─ Headers
│  │  ├─ X-Correlation-ID
│  │  ├─ X-Timestamp
│  │  ├─ Content-Type
│  │  └─ Custom headers
│  ├─ Body
│  └─ Attachments
├─ Out Message (Response)
│  ├─ Headers
│  └─ Body
├─ Properties
└─ Exceptions
```

---

## Advanced Features Used

1. **Route IDs** - Easy identification in logs and monitoring
2. **Route Parameters** - `/users/{id}` extraction
3. **Route Choices** - Conditional routing
4. **Logging** - Debug and production logging
5. **Exception Handling** - Global error management
6. **JSON Binding** - Automatic serialization
7. **File Endpoints** - Read/write operations
8. **Header Manipulation** - Dynamic metadata

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| File not found | Check `data/input/` directory contains JSON files |
| 404 Error | Ensure context path `/api` is correct in URL |
| JSON parsing error | Validate JSON format in input files |
| Port already in use | Change `server.port` in application.properties |
| Headers missing | Check DynamicHeaderProcessor is autowired |

---

## Dependencies Summary

- **Camel 3.20.1** - Integration framework
- **Spring Boot 2.7.0** - Application framework
- **Jackson 2.15.2** - JSON processing
- **Servlet 4.0** - HTTP handling
- **JUnit 5** - Testing

---

## Next Steps

1. Extend with database persistence
2. Add authentication/authorization
3. Implement caching strategies
4. Add API documentation (Swagger)
5. Deploy to Kubernetes
6. Add monitoring with Prometheus

---

**Author:** Camel REST DSL Project
**Version:** 1.0.0
**License:** Apache 2.0
