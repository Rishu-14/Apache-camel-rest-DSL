# File Reference Guide

Complete reference of all files in the Apache Camel REST DSL project.

---

## 📋 Project Files Overview

### Root Configuration Files

#### `pom.xml`
- **Purpose**: Maven project configuration and dependency management
- **Contains**:
  - Project metadata (groupId, artifactId, version)
  - Java version: 11
  - Camel version: 3.20.1
  - Spring Boot version: 2.7.0
  - All required dependencies (camel-rest, camel-servlet, camel-file, camel-jackson, jackson)
  - Build plugins (spring-boot-maven-plugin, maven-compiler-plugin)
- **Key Dependencies**:
  - camel-core, camel-rest, camel-servlet, camel-jackson, camel-file
  - spring-boot-starter-web, camel-spring-boot-starter
  - jackson-databind for JSON processing
- **Commands**:
  ```bash
  mvn clean install    # Build the project
  mvn spring-boot:run  # Run the application
  ```

---

### Documentation Files

#### `README.md`
- **Purpose**: Comprehensive project documentation
- **Sections**:
  - Features overview
  - Project structure
  - REST API endpoints with cURL examples
  - Detailed request flow documentation
  - Camel components explanation
  - Patterns demonstrated (dynamic headers, direct routes, pollEnrich, content-type)
  - Running instructions
  - Troubleshooting guide
  - Testing with cURL
  - Logging examples
  - Exchange object explanation
  - Dependencies summary
- **Read when**: You need complete project understanding

#### `QUICKSTART.md`
- **Purpose**: Fast setup and basic usage guide
- **Sections**:
  - Prerequisites
  - Installation & setup (build, run)
  - Quick API tests
  - Project structure overview
  - Endpoint summary table
  - Understanding the flow (simple diagram)
  - Key files to modify
  - Troubleshooting
  - Viewing logs
  - Next steps
- **Read when**: You want to get started quickly

#### `ARCHITECTURE.md`
- **Purpose**: Deep dive into architecture and request flows
- **Sections**:
  - System architecture diagram
  - Detailed request/response flows (3 complete examples)
  - Complete flow visualization with step-by-step processing
  - Camel Exchange object structure
  - Component interactions
  - Header flow through routes
  - Error handling flow
  - Performance characteristics
  - Thread model explanation
  - Configuration flow
- **Read when**: You need to understand HOW everything works

#### `API_TESTING.md`
- **Purpose**: API testing guide with examples
- **Sections**:
  - Test prerequisites
  - 10 different test examples (with cURL and PowerShell)
  - Batch testing script (PowerShell)
  - Monitoring application logs
  - Troubleshooting API calls table
  - Performance testing script
  - Summary of supported endpoints
- **Read when**: You want to test the APIs or write your own tests

#### `PROJECT_SUMMARY.md`
- **Purpose**: High-level project overview
- **Sections**:
  - What has been created
  - Project files structure
  - Features implemented
  - REST endpoints summary
  - Request flow architecture
  - Technologies used
  - Design patterns used
  - Documentation included
  - How to run
  - Understanding request flow
  - Key components explained
  - Learning outcomes
  - Production considerations
  - Next steps
- **Read when**: You need quick overview of the entire project

#### `FILE_REFERENCE.md` (This file)
- **Purpose**: Reference guide for all files in the project
- **Contains**: Complete file listing with descriptions

---

## 🔧 Source Code Files

### Main Application

#### `src/main/java/com/example/camel/CamelRestApplication.java`
- **Purpose**: Spring Boot application entry point
- **Code Length**: ~30 lines
- **Key Features**:
  - `@SpringBootApplication` annotation
  - `@ComponentScan` to find Camel routes
  - `main()` method
  - Application startup logic
- **What it does**: Starts Spring Boot and initializes Camel context
- **Dependencies**: Spring Boot, Camel

#### `src/main/java/com/example/camel/User.java`
- **Purpose**: User entity POJO (Plain Old Java Object)
- **Code Length**: ~60 lines
- **Fields**:
  - `id`: String
  - `name`: String
  - `email`: String
  - `department`: String
- **Key Methods**:
  - Constructor (default and parameterized)
  - Getters and setters
  - toString()
- **What it does**: Represents user data for JSON serialization/deserialization
- **Used by**: REST endpoints, JSON marshalling/unmarshalling

#### `src/main/java/com/example/camel/CamelRestApplicationTest.java`
- **Purpose**: Basic unit/integration tests
- **Code Length**: ~30 lines
- **Test Methods**:
  - `testApplicationContextLoads()` - Verifies Spring context loads
  - `testDirectRouteInitialization()` - Verifies Camel context initializes
- **What it does**: Basic smoke tests for application startup
- **Annotations**: `@SpringBootTest`, `@ActiveProfiles("test")`

---

### Processors

#### `src/main/java/com/example/camel/processor/DynamicHeaderProcessor.java`
- **Purpose**: Add dynamic headers to each request
- **Code Length**: ~40 lines
- **Implements**: `Processor` interface
- **Key Logic**:
  - Adds `Content-Type: application/json`
  - Adds `X-Timestamp: <current_time>`
  - Adds `X-Correlation-ID: <unique_id>` (or uses existing)
- **What it does**: Enriches each request with metadata headers
- **When called**: Early in REST route processing
- **Used by**: RestRoute.java

#### `src/main/java/com/example/camel/processor/ResponseEnrichmentProcessor.java`
- **Purpose**: Add processing metrics to responses
- **Code Length**: ~35 lines
- **Implements**: `Processor` interface
- **Key Logic**:
  - Calculates processing time (current time - X-Timestamp)
  - Adds `X-Processing-Time` header
  - Maintains `X-Correlation-ID` for tracking
- **What it does**: Enriches response with performance metrics
- **When called**: Late in REST route processing (before response)
- **Used by**: RestRoute.java

---

### Routes

#### `src/main/java/com/example/camel/routes/RestRoute.java`
- **Purpose**: REST endpoint definitions using Camel DSL
- **Code Length**: ~150 lines
- **Extends**: `RouteBuilder`
- **Key Methods**:
  - `configure()`: Defines REST endpoints
- **REST Endpoints Defined** (4 total):
  1. **GET /users/{id}** → direct:read-user-from-file
     - Path parameter: id
     - Response: User object
     - Reads from: data/input/user-{id}.json
  
  2. **GET /users/all** → pollEnrich file endpoint
     - No parameters
     - Response: Array of users
     - Uses pollEnrich pattern
     - Reads from: data/input/all-users.json
  
  3. **POST /users** → direct:write-user-to-file
     - Request body: User object
     - Response: Success status with generated ID
     - Writes to: data/output/user-{timestamp}.json
  
  4. **PUT /users/{id}** → direct:update-user-file
     - Path parameter: id
     - Request body: User object
     - Response: Success status with user ID
     - Updates: data/output/user-{id}.json

- **REST Configuration**:
  ```java
  restConfiguration()
    .component("servlet")
    .bindingMode(RestBindingMode.json)
    .enableCORS(true)
  ```

- **What it does**: Defines all HTTP endpoints and routes
- **Used by**: HTTP clients (browsers, cURL, etc.)

#### `src/main/java/com/example/camel/routes/DirectRoute.java`
- **Purpose**: Business logic routes using direct component
- **Code Length**: ~120 lines
- **Extends**: `RouteBuilder`
- **Direct Routes Defined** (4 total):
  1. **direct:read-user-from-file**
     - Reads JSON file from data/input/
     - Unmarshals to JsonNode
     - Returns file content as body
  
  2. **direct:write-user-to-file**
     - Converts body to User object
     - Marshals to JSON string
     - Writes to data/output/ with timestamp filename
     - Returns success response
  
  3. **direct:update-user-file**
     - Converts body to User object
     - Marshals to JSON string
     - Overwrites existing file in data/output/
     - Returns updated response
  
  4. **direct:enrich-data**
     - Demonstrates pollEnrich within direct route
     - Example of data enrichment pattern

- **Components Used**:
  - `file:` for file I/O
  - `marshal().json()` for serialization
  - `unmarshal().json()` for deserialization
  - `choice()` for conditional logic

- **What it does**: Implements actual business logic for file operations
- **Used by**: REST routes via direct: endpoints

#### `src/main/java/com/example/camel/routes/UtilityRoute.java`
- **Purpose**: Error handling and utility routes
- **Code Length**: ~35 lines
- **Extends**: `RouteBuilder`
- **Key Features**:
  - Error handler configuration
  - Exception handling
  - Dead letter channel setup
  - Health check endpoint (direct:health-check)

- **What it does**: Handles errors and provides utilities
- **Used by**: Camel framework for error cases

---

## 📁 Resource Files

#### `src/main/resources/application.properties`
- **Purpose**: Spring Boot application configuration
- **Content**:
  ```properties
  server.port=8080                                    # Tomcat port
  server.servlet.context-path=/                      # Root context
  camel.servlet.mapping.context-path=/api/*          # Camel servlet path
  camel.springboot.name=CamelRestDSL                 # Camel context name
  logging.level.root=INFO                            # Root log level
  logging.level.com.example.camel=DEBUG              # App log level
  logging.level.org.apache.camel=INFO                # Camel log level
  spring.jackson.serialization.indent-output=true    # Pretty JSON
  spring.servlet.multipart.max-file-size=10MB        # File upload limit
  ```

- **What it does**: Configures application behavior
- **Modify when**: You want to change port, log levels, etc.

---

## 📊 Sample Data Files

### Input Data (data/input/)

#### `user-001.json`
```json
{
  "id": "001",
  "name": "John Doe",
  "email": "john.doe@company.com",
  "department": "Engineering"
}
```
- **Purpose**: Sample user data for testing GET endpoint
- **Used by**: GET /api/users/001

#### `user-002.json`
```json
{
  "id": "002",
  "name": "Jane Smith",
  "email": "jane.smith@company.com",
  "department": "Product"
}
```
- **Purpose**: Additional sample user for testing
- **Used by**: GET /api/users/002

#### `all-users.json`
```json
[
  {"id": "001", "name": "John Doe", ...},
  {"id": "002", "name": "Jane Smith", ...},
  {"id": "003", "name": "Bob Johnson", ...}
]
```
- **Purpose**: Collection of users for pollEnrich pattern
- **Used by**: GET /api/users/all

### Output Data (data/output/)
- **Purpose**: Directory where POST/PUT operations write JSON files
- **Auto-generated**: When you create or update users
- **File naming**: `user-{timestamp}.json` or `user-{id}.json`

---

## 🗂️ Directory Structure

```
Apache camel Rest DSL/
│
├── pom.xml                                           (Maven build file)
│
├── README.md                                         (Complete documentation)
├── QUICKSTART.md                                     (Quick start guide)
├── ARCHITECTURE.md                                   (Architecture & flows)
├── API_TESTING.md                                    (Testing guide)
├── PROJECT_SUMMARY.md                                (Project overview)
├── FILE_REFERENCE.md                                 (This file)
│
├── src/main/java/com/example/camel/
│   ├── CamelRestApplication.java                    (Entry point)
│   ├── User.java                                    (Entity POJO)
│   ├── CamelRestApplicationTest.java                (Tests)
│   │
│   ├── processor/
│   │   ├── DynamicHeaderProcessor.java              (Header enrichment)
│   │   └── ResponseEnrichmentProcessor.java         (Response metrics)
│   │
│   └── routes/
│       ├── RestRoute.java                           (REST endpoints)
│       ├── DirectRoute.java                         (Business logic)
│       └── UtilityRoute.java                        (Error handling)
│
├── src/main/resources/
│   └── application.properties                       (Configuration)
│
└── data/
    ├── input/                                       (Input JSON files)
    │   ├── user-001.json
    │   ├── user-002.json
    │   └── all-users.json
    └── output/                                      (Output directory)
        └── (generated files after POST/PUT)
```

---

## 📚 File Usage Quick Reference

| Task | Files to Read |
|------|---|
| Get started quickly | QUICKSTART.md |
| Understand architecture | ARCHITECTURE.md |
| Test APIs | API_TESTING.md |
| Implement new endpoint | RestRoute.java + DirectRoute.java |
| Add custom logic | Processors directory |
| Configure app | application.properties |
| Build and run | pom.xml |
| Overall understanding | PROJECT_SUMMARY.md |

---

## 🔄 File Dependencies

```
pom.xml
  └─► Dependencies for all files

CamelRestApplication.java
  ├─► Loads Spring context
  └─► Initializes all routes

RestRoute.java
  ├─► Uses DynamicHeaderProcessor
  ├─► Uses ResponseEnrichmentProcessor
  └─► Routes to DirectRoute

DirectRoute.java
  ├─► Reads/writes data/input and data/output
  ├─► Uses User.java for marshalling
  └─► Uses Jackson (pom.xml dependency)

User.java
  └─► Used by RestRoute and DirectRoute for JSON mapping

application.properties
  └─► Read by Spring Boot on startup
```

---

## 📝 Code Statistics

| File | Type | Lines | Purpose |
|------|------|-------|---------|
| pom.xml | Config | 150+ | Maven configuration |
| CamelRestApplication.java | Java | 30 | Entry point |
| User.java | Java | 60 | Entity POJO |
| RestRoute.java | Java | 150 | REST endpoints |
| DirectRoute.java | Java | 120 | Business logic |
| DynamicHeaderProcessor.java | Java | 40 | Header processor |
| ResponseEnrichmentProcessor.java | Java | 35 | Response enrichment |
| UtilityRoute.java | Java | 35 | Error handling |
| CamelRestApplicationTest.java | Java | 30 | Tests |
| application.properties | Config | 20 | App configuration |
| **Total Code** | **Java** | **~530** | **Production code** |
| **Documentation** | **Markdown** | **~2000** | **Complete docs** |

---

## 🚀 Which Files to Modify for Common Tasks

### Add New REST Endpoint
1. **RestRoute.java** - Add new `rest()` block
2. **DirectRoute.java** - Add corresponding direct route
3. Test with API_TESTING.md examples

### Change API Port
1. **application.properties** - Change `server.port=8080` to desired port

### Add Custom Processor
1. Create new file in **processor/** directory
2. Implement `Processor` interface
3. Inject in **RestRoute.java**

### Change File Paths
1. **DirectRoute.java** - Modify `file:` endpoints
2. **application.properties** - Add new properties if needed

### Add Logging
1. **Any route file** - Add `.log()` in route definition
2. **application.properties** - Adjust logging.level values

### Handle New Data Format
1. **User.java** - Add new fields
2. **RestRoute.java** - Update bindings if needed
3. **Data files** - Update sample JSON files

---

## ✅ Verification Checklist

After setup, verify these files exist:

- [ ] pom.xml
- [ ] All 6 Java source files in src/main/java/com/example/camel/
- [ ] All 3 route files in routes/ subdirectory
- [ ] Both processor files
- [ ] application.properties
- [ ] All 3 sample JSON files in data/input/
- [ ] data/output/ directory (empty initially)
- [ ] All 5 documentation files

---

**Total Files: 18 (5 docs + 9 Java + 1 properties + 3 sample data)**

**Ready to run? → See QUICKSTART.md**

**Need deep understanding? → See ARCHITECTURE.md**

**Want to test? → See API_TESTING.md**
