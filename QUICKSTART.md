# Quick Start Guide - Apache Camel REST DSL

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Git (optional)

## Installation & Setup

### 1. Extract the Project
Navigate to the project directory:
```bash
cd "Apache camel Rest DSL"
```

### 2. Build the Project
```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile Java sources
- Run tests
- Package the application

### 3. Run the Application
```bash
mvn spring-boot:run
```

Or run the JAR directly after build:
```bash
java -jar target/camel-rest-dsl-1.0.0.jar
```

You should see output like:
```
Started CamelRestApplication in 5.234 seconds
Camel REST DSL application started successfully
Application running on http://localhost:8080
```

---

## Quick API Tests

### Test in Command Prompt (Windows)

**1. Get User by ID:**
```cmd
curl http://localhost:8080/api/users/001
```

**2. Get All Users:**
```cmd
curl http://localhost:8080/api/users/all
```

**3. Create New User:**
```cmd
curl -X POST http://localhost:8080/api/users ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test User\",\"email\":\"test@example.com\",\"department\":\"IT\"}"
```

**4. Update User:**
```cmd
curl -X PUT http://localhost:8080/api/users/001 ^
  -H "Content-Type: application/json" ^
  -d "{\"id\":\"001\",\"name\":\"Updated\",\"email\":\"updated@example.com\",\"department\":\"Engineering\"}"
```

### Test in PowerShell

**1. Get User:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/users/001" -Method Get
```

**2. Create User:**
```powershell
$body = @{
    name = "Test User"
    email = "test@example.com"
    department = "IT"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post -Body $body -ContentType "application/json"
```

---

## Project Structure Overview

```
Apache camel Rest DSL/
├── data/
│   ├── input/              ← Sample JSON files to read
│   └── output/             ← Directory for written files
├── src/main/java/
│   └── com/example/camel/
│       ├── CamelRestApplication.java     (Main entry point)
│       ├── User.java                     (User POJO)
│       ├── processor/
│       │   ├── DynamicHeaderProcessor.java
│       │   └── ResponseEnrichmentProcessor.java
│       └── routes/
│           ├── RestRoute.java            (REST endpoints)
│           ├── DirectRoute.java          (Business logic)
│           └── UtilityRoute.java         (Error handling)
├── src/main/resources/
│   └── application.properties            (Config)
├── pom.xml                               (Maven config)
└── README.md                             (Full documentation)
```

---

## Endpoint Summary

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/users/{id}` | Read user from file |
| GET | `/api/users/all` | Get all users (pollEnrich) |
| POST | `/api/users` | Create new user |
| PUT | `/api/users/{id}` | Update user |

---

## Understanding the Flow

### Simple GET Request Flow:

```
1. HTTP GET /api/users/001
    ↓
2. REST endpoint receives request
    ↓
3. DynamicHeaderProcessor adds headers (correlation ID, timestamp)
    ↓
4. Routes to: direct:read-user-from-file
    ↓
5. DirectRoute reads: data/input/user-001.json
    ↓
6. Unmarshals JSON content
    ↓
7. ResponseEnrichmentProcessor adds response headers
    ↓
8. HTTP 200 OK with JSON body
```

---

## Key Files to Modify

### Add New REST Endpoint:
Edit: `src/main/java/com/example/camel/routes/RestRoute.java`

### Add Business Logic:
Edit: `src/main/java/com/example/camel/routes/DirectRoute.java`

### Change Server Port:
Edit: `src/main/resources/application.properties`
```properties
server.port=9090
```

---

## Troubleshooting

### Issue: "Port 8080 already in use"
**Solution:** Change port in `application.properties`:
```properties
server.port=8081
```

### Issue: "Cannot find file user-001.json"
**Solution:** Ensure sample files exist in `data/input/` directory

### Issue: "JSON parsing error"
**Solution:** Verify JSON format in files is valid (use online JSON validator)

### Issue: "405 Method Not Allowed"
**Solution:** Check HTTP method matches route definition (GET, POST, PUT)

---

## Viewing Logs

Logs will show in console. Look for:
- `DynamicHeaderProcessor` - Request header setup
- `DirectRoute` - File operations
- `ResponseEnrichmentProcessor` - Response headers
- `ERROR` - Any processing errors

---

## Stop the Application

Press `Ctrl + C` in the terminal where the application is running.

---

## Next Steps

1. **Read Full Documentation:** See [README.md](README.md)
2. **Explore Code:** Check the Java source files
3. **Add New Endpoints:** Modify RestRoute.java
4. **Add Persistence:** Use database instead of files
5. **Add Security:** Implement Spring Security

---

**Happy Camel Programming! 🐪**
