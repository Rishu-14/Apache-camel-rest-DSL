# Apache Camel REST DSL - Architecture & Flow Documentation

## System Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                     HTTP Client Layer                           │
│  (Browser, cURL, REST Client, Postman, etc.)                    │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ HTTP Request
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Spring Boot Application                       │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              Servlet Container (Tomcat)                 │  │
│  │  Listens on port 8080, context path: /api               │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────┬────────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│           Camel Integration Framework (v3.20.1)                 │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  REST DSL Component (camel-rest)                        │   │
│  │  • Defines REST endpoints                               │   │
│  │  • Maps HTTP methods (GET, POST, PUT, DELETE)           │   │
│  │  • Handles content negotiation                          │   │
│  └────────────────┬────────────────────────────────────────┘   │
│                   │                                             │
│  ┌────────────────▼────────────────────────────────────────┐   │
│  │  Servlet Component (camel-servlet)                      │   │
│  │  • HTTP request/response handling                       │   │
│  │  • Maps to camel endpoints                              │   │
│  └────────────────┬────────────────────────────────────────┘   │
│                   │                                             │
│  ┌────────────────▼────────────────────────────────────────┐   │
│  │  Camel Routes (DSL)                                     │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │ RestRoute.java                                   │   │   │
│  │  │ • GET /users/{id}                                │   │   │
│  │  │ • GET /users/all                                 │   │   │
│  │  │ • POST /users                                    │   │   │
│  │  │ • PUT /users/{id}                                │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │ DirectRoute.java                                 │   │   │
│  │  │ • direct:read-user-from-file                     │   │   │
│  │  │ • direct:write-user-to-file                      │   │   │
│  │  │ • direct:update-user-file                        │   │   │
│  │  │ • direct:enrich-data                             │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  │  ┌──────────────────────────────────────────────────┐   │   │
│  │  │ UtilityRoute.java                                │   │   │
│  │  │ • Error handling                                 │   │   │
│  │  │ • Health check                                   │   │   │
│  │  └──────────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                   │                                             │
│  ┌────────────────▼────────────────────────────────────────┐   │
│  │  Processors (Business Logic)                            │   │
│  │  • DynamicHeaderProcessor                               │   │
│  │  • ResponseEnrichmentProcessor                          │   │
│  └────────────────┬────────────────────────────────────────┘   │
│                   │                                             │
│  ┌────────────────▼────────────────────────────────────────┐   │
│  │  Camel Components                                       │   │
│  │  • File Component (camel-file)                          │   │
│  │  • Jackson Component (camel-jackson)                    │   │
│  │  • Direct Component (internal routing)                  │   │
│  │  • Log Component                                        │   │
│  └────────────────┬────────────────────────────────────────┘   │
└────────────────┬─────────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│              File System Layer                                  │
│  ├─ data/input/      ← Read user JSON files                     │
│  ├─ data/output/     ← Write user JSON files                    │
│  └─ logs/            ← Application logs                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## Detailed Request/Response Flow

### Flow 1: GET /api/users/001 (Read User by ID)

```
STEP 1: HTTP Request Reception
─────────────────────────────
Client Browser/cURL
    │
    ├─ Method: GET
    ├─ URL: http://localhost:8080/api/users/001
    ├─ Headers:
    │  ├─ Host: localhost:8080
    │  ├─ User-Agent: curl/7.x
    │  └─ Accept: */*
    │
    └─► Tomcat Servlet Container


STEP 2: REST Endpoint Mapping
─────────────────────────────
RestRoute.java (REST DSL Configuration)
    │
    ├─ Matches: GET /api/users/{id}
    │  └─ Path parameter extraction: id=001
    │
    ├─ REST DSL creates Camel Exchange
    │  └─ Exchange {
    │      In Message {
    │        body: null
    │        headers: {
    │          CamelHttpMethod: GET
    │          CamelHttpUrl: /api/users/001
    │          id: 001
    │        }
    │      }
    │    }
    │
    └─► Route execution begins


STEP 3: Dynamic Header Processing
──────────────────────────────────
DynamicHeaderProcessor.java
    │
    ├─ process(Exchange exchange)
    │  │
    │  ├─ Add: Content-Type = application/json
    │  ├─ Add: X-Timestamp = 1702816215345
    │  ├─ Add: X-Correlation-ID = ID-lenovo-57E8-1702816215345
    │  │
    │  └─ Exchange headers now: {
    │      CamelHttpMethod: GET
    │      Content-Type: application/json
    │      X-Timestamp: 1702816215345
    │      X-Correlation-ID: ID-lenovo-57E8-1702816215345
    │      id: 001
    │    }
    │
    └─► Logging: "Dynamic headers added - Correlation ID: ID-lenovo-57E8-1702816215345"


STEP 4: Route to Direct Endpoint
────────────────────────────────
RestRoute.java (DSL)
    │
    ├─ .log("Incoming GET request for user: ${header.id}")
    │  └─► Console: "Incoming GET request for user: 001"
    │
    ├─ .setHeader("filename", simple("user-${header.id}.json"))
    │  └─ Exchange header: filename = "user-001.json"
    │
    └─ .to("direct:read-user-from-file")
       └─► Route execution delegates to DirectRoute


STEP 5: Direct Route Execution (Read from File)
────────────────────────────────────────────────
DirectRoute.java - from("direct:read-user-from-file")
    │
    ├─ .log("Starting file read operation for: ${header.filename}")
    │  └─► Console: "Starting file read operation for: user-001.json"
    │
    ├─ .choice()
    │  └─ .when(header("filename").isNotNull())
    │     │
    │     ├─ .log("Reading file: data/input/${header.filename}")
    │     │  └─► Console: "Reading file: data/input/user-001.json"
    │     │
    │     ├─ .to("file:data/input?noop=true")
    │     │  │
    │     │  └─► File Component Action:
    │     │      ├─ Location: C:\...\data\input\
    │     │      ├─ Filename: user-001.json
    │     │      ├─ noop=true: Don't delete file
    │     │      │
    │     │      └─ Exchange body now contains:
    │     │         {
    │     │           "id": "001",
    │     │           "name": "John Doe",
    │     │           "email": "john.doe@company.com",
    │     │           "department": "Engineering"
    │     │         }
    │     │
    │     ├─ .log("File content (raw): ${body}")
    │     │  └─► Console: "File content (raw): {"id":"001",...}"
    │     │
    │     ├─ .unmarshal().json(JsonNode.class)
    │     │  │
    │     │  └─► Jackson Transformation:
    │     │      ├─ Input: Raw JSON String
    │     │      ├─ Parser: Jackson ObjectMapper
    │     │      └─ Output: JsonNode object
    │     │
    │     └─ .log("File unmarshalled successfully")
    │        └─► Console: "File unmarshalled successfully"
    │
    └─► Route returns with processed body


STEP 6: Response Enrichment
───────────────────────────
ResponseEnrichmentProcessor.java
    │
    ├─ Calculate: processingTime = System.currentTimeMillis() - timestamp
    │  └─ processingTime = 1702816215398 - 1702816215345 = 53ms
    │
    ├─ Add: X-Processing-Time = 53ms
    │
    └─ Console: "Response enriched - Processing Time: 53ms, Correlation ID: ID-lenovo-57E8-1702816215345"


STEP 7: HTTP Response Formatting
─────────────────────────────────
REST DSL / Servlet Component
    │
    ├─ Content-Type: application/json (from headers)
    ├─ Status Code: 200 OK
    ├─ Headers:
    │  ├─ Content-Type: application/json
    │  ├─ X-Correlation-ID: ID-lenovo-57E8-1702816215345
    │  ├─ X-Processing-Time: 53ms
    │  └─ X-Timestamp: 1702816215345
    │
    └─ Body: (Exchange body)
       └─ {
            "id": "001",
            "name": "John Doe",
            "email": "john.doe@company.com",
            "department": "Engineering"
          }


STEP 8: HTTP Response Transmission
──────────────────────────────────
HTTP Response
    │
    ├─ HTTP/1.1 200 OK
    ├─ Content-Type: application/json
    ├─ X-Correlation-ID: ID-lenovo-57E8-1702816215345
    ├─ X-Processing-Time: 53ms
    ├─ Content-Length: 126
    │
    └─ Body:
       {
         "id": "001",
         "name": "John Doe",
         "email": "john.doe@company.com",
         "department": "Engineering"
       }

Client receives response ✓
```

---

### Flow 2: GET /api/users/all (Using pollEnrich)

```
STEP 1-3: Same as Flow 1 (Request Reception & Header Processing)

STEP 4: pollEnrich Execution
─────────────────────────────
RestRoute.java
    │
    ├─ .setHeader("filename", constant("all-users.json"))
    │
    └─ .pollEnrich("file:data/input?noop=true&fileName=all-users.json", 2000)
       │
       ├─ Polls file source for 2000ms (2 seconds timeout)
       │
       ├─ Source: file:data/input/all-users.json
       │  │
       │  └─► File Component reads:
       │      [
       │        {"id":"001","name":"John Doe",...},
       │        {"id":"002","name":"Jane Smith",...},
       │        {"id":"003","name":"Bob Johnson",...}
       │      ]
       │
       ├─ Enrichment aggregation:
       │  ├─ Original Exchange body: null/empty
       │  ├─ Enriched data: JSON array from file
       │  └─ Result: New Exchange with file content
       │
       └─ Returns with enriched body


STEP 5-8: Same as Flow 1 (Response Enrichment & Transmission)
```

---

### Flow 3: POST /api/users (Write User to File)

```
STEP 1-3: Request Reception & Header Processing (modified)

HTTP Request:
POST /api/users
Content-Type: application/json

{
  "name": "Alice Cooper",
  "email": "alice.cooper@company.com",
  "department": "HR"
}

STEP 4: Body Deserialization
──────────────────────────────
REST DSL (with bindingMode = json)
    │
    ├─ Receive JSON body
    ├─ Jackson deserializes to User.class
    │
    └─ Exchange body: User {
        name: "Alice Cooper",
        email: "alice.cooper@company.com",
        department: "HR"
       }


STEP 5: Direct Route - Write to File
──────────────────────────────────────
from("direct:write-user-to-file")
    │
    ├─ .convertBodyTo(User.class)
    │  └─► Ensure body is User object
    │
    ├─ .setHeader("filename", simple("user-${header.generated-id}.json"))
    │  └─ filename = "user-20231217143025123.json"
    │
    ├─ .marshal().json()
    │  │
    │  └─► Jackson serialization:
    │      {
    │        "name": "Alice Cooper",
    │        "email": "alice.cooper@company.com",
    │        "department": "HR"
    │      }
    │
    ├─ .to("file:data/output?fileName=${header.filename}")
    │  │
    │  └─► File Component:
    │      ├─ Target: data/output/user-20231217143025123.json
    │      ├─ Write mode: overwrite
    │      └─ File created with JSON content
    │
    ├─ .setBody(simple("{\"status\": \"success\", \"userId\": \"${header.generated-id}\"}"))
    │  │
    │  └─ Response body:
    │     {
    │       "status": "success",
    │       "userId": "20231217143025123"
    │     }
    │
    └─ Return to REST endpoint


STEP 6-8: Response Enrichment & Transmission
──────────────────────────────────────────────
HTTP Response:
    │
    ├─ HTTP/1.1 201 Created (or 200 OK)
    ├─ Content-Type: application/json
    ├─ X-Processing-Time: 34ms
    │
    └─ {
         "status": "success",
         "userId": "20231217143025123"
       }

File created in data/output/ ✓
```

---

## Camel Exchange Object Details

```java
Exchange (Camel's Message Container)
│
├─ Exchange ID: ID-lenovo-57E8-1702816215345
│  └─ Unique identifier for this request
│
├─ In Message (Incoming Request)
│  │
│  ├─ Headers: Map<String, Object>
│  │  ├─ CamelHttpMethod: "GET"
│  │  ├─ CamelHttpUrl: "/api/users/001"
│  │  ├─ Content-Type: "application/json"
│  │  ├─ X-Timestamp: 1702816215345
│  │  ├─ X-Correlation-ID: "ID-lenovo-57E8-1702816215345"
│  │  ├─ id: "001" (path parameter)
│  │  └─ filename: "user-001.json"
│  │
│  ├─ Body: Object
│  │  └─ Content (can be String, JsonNode, User, etc.)
│  │
│  └─ Attachments: Map<String, DataHandler>
│     └─ Optional file attachments
│
├─ Out Message (Outgoing Response) [optional]
│  │
│  ├─ Headers: (inherited from In if not modified)
│  │  └─ Added: X-Processing-Time: "53ms"
│  │
│  └─ Body: Response data
│
├─ Properties: Map<String, Object>
│  ├─ Exchange-level properties
│  └─ Accessible across routes
│
└─ Exception: Throwable
   └─ If error occurred during processing
```

---

## Component Interactions

### 1. REST Component
```
HTTP Request
    ↓
REST DSL Parser
    ├─ Extracts path parameters
    ├─ Maps HTTP methods
    ├─ Creates Exchange
    └─► Camel Route
```

### 2. Servlet Component
```
HTTP Servlet Container (Tomcat)
    ↓
Camel Servlet Transport
    ├─ Listens on configured port/path
    ├─ Converts HTTP to Camel Exchange
    ├─ Routes through Camel
    └─► HTTP Response
```

### 3. File Component
```
Exchange
    ↓
File Component Endpoint
    ├─ Reads: file:data/input?noop=true
    ├─ Writes: file:data/output?fileName=...
    ├─ Options applied (noop, overwrite, etc.)
    └─► Exchange body updated
```

### 4. Jackson Component
```
String/Object Exchange Body
    ↓
Jackson Marshaller/Unmarshaller
    ├─ marshal(): Object → JSON String
    ├─ unmarshal(): JSON String → Object
    └─► Exchange body updated
```

### 5. Direct Component
```
.to("direct:route-name")
    ↓
Direct Endpoint Registry
    ├─ Lookup: from("direct:route-name")
    ├─ Same thread execution
    ├─ Synchronous call
    └─► Process in target route
        └─► Return with modified Exchange
```

---

## Header Flow Through Routes

```
HTTP Headers
    ↓
REST Endpoint (creates Exchange)
    ├─ CamelHttpMethod: GET
    ├─ CamelHttpUrl: /api/users/001
    └─ [REST path parameters as headers]
    ↓
RestRoute: process(dynamicHeaderProcessor)
    └─ Add: X-Timestamp
    └─ Add: X-Correlation-ID
    └─ Add: Content-Type
    ↓
DirectRoute
    ├─ Add: filename
    └─ [unchanged headers pass through]
    ↓
ResponseEnrichmentProcessor
    └─ Add: X-Processing-Time
    ↓
HTTP Response Headers
    └─ All headers set in Exchange.getIn()
```

---

## Error Handling Flow

```
Exception in Route
    ↓
Camel Exception Handler
    ├─ onException(Exception.class)
    │  └─ handled(true) - don't rethrow
    │
    ├─ Log error message
    │
    ├─ Set body: {"error": "message"}
    │
    └─ Set Content-Type: application/json
    ↓
HTTP Response (still 200, but with error body)
```

---

## Performance Characteristics

### Request Processing Time
```
REST endpoint receives:           1ms
DynamicHeaderProcessor:          <1ms
File I/O (read):                10-50ms (depends on file size)
JSON marshalling:                 2-5ms
ResponseEnrichmentProcessor:     <1ms
Total:                          15-60ms
```

### Memory Usage
```
Per Request:
- Exchange object:               ~1KB
- Headers:                       ~500B
- JSON parsing:                  ~5-10KB (depends on data size)
Total per request:               ~7-15KB
```

---

## Thread Model

```
HTTP Request arrives
    ↓
Tomcat thread pool (default: 10-200 threads)
    ├─ Thread serves request
    ├─ Creates Camel Exchange
    ├─ Processes all routes SYNCHRONOUSLY (same thread)
    │  ├─ direct: component
    │  ├─ file: component
    │  ├─ Processors
    │  └─ All use same thread
    └─► Thread returns response
        └─ Thread released to pool
```

**Key Point:** All routes are synchronous in this configuration, using the same thread from start to finish.

---

## Configuration Flow

```
application.properties
    │
    ├─ server.port=8080
    ├─ server.servlet.context-path=/
    ├─ camel.servlet.mapping.context-path=/api/*
    │
    └─► Spring Boot loads properties
        └─► Tomcat starts on :8080
            └─► Camel initializes routes
                └─► Servlet endpoint ready at /api
```

---

## Summary

The request flow can be summarized as:

```
HTTP → Servlet → REST Endpoint → Dynamic Headers → Direct Route → 
File I/O → JSON Processing → Response Enrichment → HTTP Response
```

Each component plays a specific role:
- **REST DSL**: Endpoint definition
- **Servlet**: HTTP transport
- **Processors**: Business logic injection
- **Direct**: Internal routing
- **File**: Persistence
- **Jackson**: Serialization
- **Camel**: Orchestration
