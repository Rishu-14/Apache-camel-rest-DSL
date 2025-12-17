# Visual Guide - Apache Camel REST DSL Request Flow

This document provides visual representations of how requests flow through the system.

---

## 🎯 Complete Request Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                                                                             │
│                     CLIENT (Browser, cURL, Postman)                        │
│                                                                             │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │ HTTP Request                                                        │   │
│  │ GET /api/users/001                                                  │   │
│  │ Headers: {Accept: application/json, User-Agent: curl, ...}         │   │
│  │ Body: (empty for GET)                                              │   │
│  └──────────────────────────────┬──────────────────────────────────────┘   │
│                                 │                                           │
└─────────────────────────────────┼───────────────────────────────────────────┘
                                  │
                    ┌─────────────┴─────────────┐
                    │                           │
                    ▼                           ▼
        ┌──────────────────────┐   ┌──────────────────────┐
        │    Port 8080         │   │   Network Layer      │
        │   (HTTP Listener)    │   │  (Socket, Protocol)  │
        └──────────┬───────────┘   └──────────────────────┘
                   │
                   ▼
        ┌──────────────────────────────────────┐
        │     Tomcat Servlet Container         │
        │ (Spring Boot Embedded)               │
        │                                      │
        │ ┌────────────────────────────────┐  │
        │ │ Servlet Filter Chain           │  │
        │ │ 1. Character encoding          │  │
        │ │ 2. Request logging             │  │
        │ │ 3. Security (if configured)    │  │
        │ └────────────┬───────────────────┘  │
        └──────────────┼──────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────────────┐
        │  Camel Servlet Transport             │
        │  (Bridge between HTTP and Camel)     │
        │                                      │
        │  ┌────────────────────────────────┐ │
        │  │ Extract HTTP information:      │ │
        │  │ - Method: GET                  │ │
        │  │ - Path: /api/users/001         │ │
        │  │ - Headers                      │ │
        │  │ - Body                         │ │
        │  └────────────┬───────────────────┘ │
        └──────────────┼──────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────────────┐
        │  Camel Exchange Creation             │
        │                                      │
        │ Exchange {                           │
        │   In Message {                       │
        │     body: null                       │
        │     headers: {                       │
        │       CamelHttpMethod: GET           │
        │       CamelHttpUrl: /api/users/001   │
        │       id: 001 (path param)           │
        │       ... other http headers ...     │
        │     }                                │
        │   }                                  │
        │ }                                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  REST DSL Endpoint Matching          │
        │  (RestRoute.java)                    │
        │                                      │
        │  Match: GET /users/{id}              │
        │         ✓ Method matches             │
        │         ✓ Path matches               │
        │         ✓ Extract id=001             │
        │                                      │
        │  Binding Mode: json                  │
        │  - Auto content negotiation          │
        │  - Body transformation               │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Route Execution Begins              │
        │  (RouteId: get-user-by-id)           │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ 1. process(dynamicHeaderProcessor)   │
        │                                      │
        │  Add headers:                        │
        │  - X-Timestamp: 1702816215345       │
        │  - X-Correlation-ID: ID-...         │
        │  - Content-Type: application/json   │
        │                                      │
        │ Exchange.In.headers += {             │
        │   X-Timestamp,                       │
        │   X-Correlation-ID,                  │
        │   Content-Type                       │
        │ }                                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ 2. .log("Incoming GET request...")   │
        │                                      │
        │ Console Output:                      │
        │ [INFO] Incoming GET request for      │
        │        user: 001                     │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ 3. .setHeader("filename", ...)       │
        │                                      │
        │ Exchange.In.header[filename] =       │
        │   "user-001.json"                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ 4. .to("direct:read-user...")        │
        │                                      │
        │  Route from REST endpoint to         │
        │  direct endpoint                     │
        │  (Same thread, synchronous)          │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Direct Route Execution              │
        │  (DirectRoute.java)                  │
        │  RouteId: direct-read-user           │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 1: .log("Starting file read")   │
        │                                      │
        │ Console Output:                      │
        │ [INFO] Starting file read operation  │
        │        for: user-001.json            │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 2: .choice() ... .when() ...     │
        │                                      │
        │ Check if filename header exists      │
        │ ✓ Yes: proceed                       │
        │ ✗ No: handle error                   │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 3: .log("Reading file: ...")    │
        │                                      │
        │ Console Output:                      │
        │ [INFO] Reading file:                 │
        │        data/input/user-001.json      │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 4: .to("file:data/input...")    │
        │                                      │
        │  File Component:                     │
        │  - Component: file                   │
        │  - Path: data/input/                 │
        │  - Filename: user-001.json           │
        │  - Options: noop=true (no delete)    │
        │                                      │
        │  File System Action:                 │
        │  1. Navigate to: C:\...\data\input\  │
        │  2. Open file: user-001.json         │
        │  3. Read content into memory         │
        │  4. Set as Exchange.In.body          │
        │                                      │
        │ Exchange.In.body =                   │
        │   "{\"id\":\"001\",\"name\":...}"   │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 5: .log("File content (raw)")   │
        │                                      │
        │ Console Output:                      │
        │ [INFO] File content (raw):           │
        │   {\"id\":\"001\",\"name\":\"John\"} │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 6: .unmarshal().json(...)       │
        │                                      │
        │  Jackson JSON Unmarshalling:         │
        │                                      │
        │  Input:  "{\"id\":\"001\",..."       │
        │  Parser: Jackson ObjectMapper        │
        │  Transform: JSON String → JsonNode   │
        │                                      │
        │  Output: JsonNode object             │
        │                                      │
        │ Exchange.In.body = JsonNode {        │
        │   "id": "001",                       │
        │   "name": "John Doe",                │
        │   "email": "john.doe@...",           │
        │   "department": "Engineering"        │
        │ }                                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ Step 7: .log("File unmarshalled")    │
        │                                      │
        │ Console Output:                      │
        │ [INFO] File unmarshalled             │
        │        successfully                  │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Return to REST Route                │
        │  (Exchange with processed body)      │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │ 5. process(responseEnrichmentProc)   │
        │                                      │
        │  Calculate:                          │
        │  processingTime =                    │
        │    now - header[X-Timestamp]         │
        │  = 1702816215398 - 1702816215345     │
        │  = 53 milliseconds                   │
        │                                      │
        │  Add header:                         │
        │  X-Processing-Time: "53ms"           │
        │                                      │
        │ Console Output:                      │
        │ [INFO] Response enriched -           │
        │   Processing Time: 53ms,             │
        │   Correlation ID: ID-...             │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Final Exchange State                │
        │                                      │
        │ Exchange {                           │
        │   In Message {                       │
        │     body: JsonNode {                 │
        │       "id": "001",                   │
        │       "name": "John Doe",            │
        │       ...                            │
        │     }                                │
        │     headers: {                       │
        │       X-Timestamp: 1702816215345    │
        │       X-Correlation-ID: ID-...      │
        │       X-Processing-Time: "53ms"     │
        │       Content-Type: application/json│
        │       ... (other headers)            │
        │     }                                │
        │   }                                  │
        │ }                                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  REST DSL Response Formation         │
        │                                      │
        │  ContentType from header:            │
        │  application/json                    │
        │                                      │
        │  Status Code: 200 OK                 │
        │  (No exception, successful)          │
        │                                      │
        │  Body: Exchange.In.body              │
        │  (JsonNode serialized to JSON)       │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Camel → Servlet Transform           │
        │                                      │
        │  Convert Exchange to HttpResponse    │
        │  - Status: 200                       │
        │  - Headers: All from Exchange        │
        │  - Body: JSON string                 │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Tomcat Servlet Container            │
        │  - Apply Response Filters            │
        │  - Set Response Headers              │
        │  - Write response body               │
        │  - Commit response                   │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  HTTP Response                       │
        │                                      │
        │ HTTP/1.1 200 OK                      │
        │ Content-Type: application/json       │
        │ X-Timestamp: 1702816215345           │
        │ X-Correlation-ID: ID-lenovo-...      │
        │ X-Processing-Time: 53ms              │
        │ Content-Length: 126                  │
        │ Connection: keep-alive               │
        │                                      │
        │ {                                    │
        │   "id": "001",                       │
        │   "name": "John Doe",                │
        │   "email": "john.doe@company.com",   │
        │   "department": "Engineering"        │
        │ }                                    │
        └────────────┬─────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────────────┐
        │  Network Transmission                │
        │  (HTTP over TCP/IP)                  │
        └────────────┬─────────────────────────┘
                     │
└─────────────────────┼───────────────────────────────────────────────────────┘
                      │
                      ▼
        ┌─────────────────────────────┐
        │  CLIENT RECEIVES RESPONSE   │
        │                             │
        │ Status: 200 OK ✓            │
        │ Body: User JSON ✓           │
        │ Headers: Custom headers ✓   │
        │                             │
        │ Process Complete! ✓         │
        └─────────────────────────────┘
```

---

## 🔄 Component Interaction Diagram

```
┌──────────────────────────────────────────────────────────────────────────┐
│                       CAMEL INTEGRATION FRAMEWORK                        │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐ │
│  │                    REST DSL Component                             │ │
│  │  - Defines HTTP endpoints                                         │ │
│  │  - Maps REST verbs (GET, POST, PUT, DELETE)                      │ │
│  │  - Performs content negotiation                                   │ │
│  │                                                                   │ │
│  │  Endpoints:                                                       │ │
│  │  ├─ GET /users/{id}    → direct:read-user-from-file             │ │
│  │  ├─ GET /users/all     → pollEnrich file endpoint               │ │
│  │  ├─ POST /users        → direct:write-user-to-file              │ │
│  │  └─ PUT /users/{id}    → direct:update-user-file                │ │
│  └────────────────┬─────────────────────────────────────────────────┘ │
│                   │                                                     │
│  ┌────────────────▼─────────────────────────────────────────────────┐ │
│  │                   SERVLET COMPONENT                              │ │
│  │  - HTTP transport layer                                          │ │
│  │  - Converts HTTP ↔ Camel Exchange                               │ │
│  │  - Embedded in Spring Boot (Tomcat)                              │ │
│  └────────────────┬─────────────────────────────────────────────────┘ │
│                   │                                                     │
│  ┌────────────────▼─────────────────────────────────────────────────┐ │
│  │                   PROCESSORS                                     │ │
│  │                                                                   │ │
│  │  DynamicHeaderProcessor                                          │ │
│  │  ├─ Adds X-Timestamp                                             │ │
│  │  ├─ Adds X-Correlation-ID                                        │ │
│  │  └─ Adds Content-Type                                            │ │
│  │                                                                   │ │
│  │  ResponseEnrichmentProcessor                                     │ │
│  │  └─ Adds X-Processing-Time                                       │ │
│  └────────────────┬─────────────────────────────────────────────────┘ │
│                   │                                                     │
│  ┌────────────────▼─────────────────────────────────────────────────┐ │
│  │                   ROUTE BUILDER                                  │ │
│  │                                                                   │ │
│  │  RestRoute                        DirectRoute                    │ │
│  │  ├─ .process(processor)           ├─ from(direct:read)          │ │
│  │  ├─ .log()                        ├─ from(direct:write)         │ │
│  │  ├─ .setHeader()                  ├─ from(direct:update)        │ │
│  │  ├─ .to(direct:...)               ├─ from(direct:enrich)        │ │
│  │  └─ REST endpoint def             └─ .to(file:...)              │ │
│  │                                                                   │ │
│  │  UtilityRoute                                                    │ │
│  │  ├─ Error handling                                               │ │
│  │  ├─ onException()                                                │ │
│  │  └─ Health check                                                 │ │
│  └────────────────┬─────────────────────────────────────────────────┘ │
│                   │                                                     │
│  ┌────────────────▼─────────────────────────────────────────────────┐ │
│  │                CAMEL COMPONENTS                                  │ │
│  │                                                                   │ │
│  │  Direct Component          File Component                        │ │
│  │  ├─ Same thread            ├─ Read: file:data/input/            │ │
│  │  ├─ Synchronous            ├─ Write: file:data/output/          │ │
│  │  ├─ Fast                   ├─ Noop mode                         │ │
│  │  └─ No external             └─ Delete after read                │ │
│  │                                                                   │ │
│  │  Jackson Component         Log Component                        │ │
│  │  ├─ marshal()              ├─ INFO level                        │ │
│  │  ├─ unmarshal()            ├─ DEBUG level                       │ │
│  │  ├─ JSON serialization     └─ Correlation tracking              │ │
│  │  └─ Type conversion                                             │ │
│  └────────────────┬─────────────────────────────────────────────────┘ │
│                   │                                                     │
│  ┌────────────────▼─────────────────────────────────────────────────┐ │
│  │            EXTERNAL CONNECTIONS                                 │ │
│  │                                                                   │ │
│  │  Exchange                     Message Headers                   │ │
│  │  ├─ Unique ID                 ├─ X-Timestamp                     │ │
│  │  ├─ In Message                ├─ X-Correlation-ID                │ │
│  │  ├─ Out Message (optional)    ├─ X-Processing-Time              │ │
│  │  ├─ Properties                ├─ Content-Type                    │ │
│  │  └─ Exceptions (if any)       └─ HTTP headers                    │ │
│  └────────────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 📊 Exchange Lifecycle Diagram

```
START
  │
  ├─► HTTP Request arrives
  │
  ├─► Servlet Container receives
  │
  ├─► Camel Servlet maps to Exchange
  │
  ├─► Exchange.In Message created
  │   ├─ Headers from HTTP
  │   └─ Body from HTTP
  │
  ├─► REST endpoint matches
  │
  ├─► Route execution starts
  │   ├─ [Processor 1: DynamicHeaderProcessor]
  │   │  └─► Headers enriched
  │   │
  │   ├─ [Logging]
  │   │  └─► Request logged
  │   │
  │   ├─ [Header manipulation]
  │   │  └─► filename set
  │   │
  │   ├─ [Direct route called]
  │   │  └─► Business logic
  │   │       ├─ File I/O
  │   │       ├─ JSON marshalling
  │   │       └─ Body transformed
  │   │
  │   └─ [Processor 2: ResponseEnrichmentProcessor]
  │      └─► Response metrics added
  │
  ├─► Exchange.Out Message prepared
  │   ├─ Headers from final In Message
  │   ├─ Body with processed data
  │   └─ Status code (200, 201, 400, etc.)
  │
  ├─► Servlet transforms to HTTP Response
  │   ├─ Status line
  │   ├─ Headers
  │   └─ Body
  │
  ├─► Network transmission
  │
  ├─► Client receives response
  │
  └─► END
```

---

## 🔁 Data Transformation Flow

```
┌─────────────────────────────────────┐
│   HTTP Request Body (Text)          │
│   GET /api/users/001                │
│   (no body for GET)                 │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   Camel Exchange In.Body            │
│   (null or raw bytes)               │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   File Component                    │
│   Reads: user-001.json              │
│   ┌─────────────────────────────┐   │
│   │ {"id":"001","name":"John",} │   │
│   └─────────────────────────────┘   │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   Exchange In.Body (JSON String)    │
│   ┌─────────────────────────────┐   │
│   │ {"id":"001","name":"John",} │   │
│   └─────────────────────────────┘   │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   Jackson Unmarshaller              │
│   JSON String → JsonNode            │
│   ┌─────────────────────────────┐   │
│   │ ObjectMapper.readValue(...)│   │
│   └─────────────────────────────┘   │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   Exchange In.Body (JsonNode)       │
│   ┌─────────────────────────────┐   │
│   │ JsonNode {                  │   │
│   │   "id": "001"               │   │
│   │   "name": "John"            │   │
│   │   "email": "john@..."       │   │
│   │   "department": "Eng"       │   │
│   │ }                           │   │
│   └─────────────────────────────┘   │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   REST DSL Response Serialization   │
│   (if needed, JsonNode → JSON String)
│   ┌─────────────────────────────┐   │
│   │ {"id":"001",...}            │   │
│   └─────────────────────────────┘   │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│   HTTP Response Body (Text)         │
│   Content-Type: application/json    │
│   ┌─────────────────────────────┐   │
│   │ {                           │   │
│   │   "id": "001",              │   │
│   │   "name": "John Doe",       │   │
│   │   "email": "john@...",      │   │
│   │   "department": "Engineering"│   │
│   │ }                           │   │
│   └─────────────────────────────┘   │
└─────────────────────────────────────┘
```

---

## 🎪 pollEnrich Pattern Visualization

```
Original Exchange
│
├─ Body: null
├─ Headers: {id: all}
└─ Target: /api/users/all

                    ▼

        pollEnrich Gateway
        │
        ├─ Source: file:data/input/all-users.json
        ├─ Timeout: 2000ms
        └─ Strategy: Join latest data
        │
        ├─ Polls file source
        │ ├─ Found: all-users.json
        │ ├─ Content: JSON array
        │ └─ Load into memory
        │
        └─ New Exchange created
            │
            ├─ Body: [{...}, {...}, {...}]
            └─ Headers: (merged)

                    ▼

        Enriched Exchange
        │
        ├─ Body: JSON array (file content)
        ├─ Headers: (original + merged)
        └─ Continue processing

                    ▼

        HTTP Response
        │
        ├─ Status: 200 OK
        ├─ Content-Type: application/json
        └─ Body: [{...}, {...}, {...}]
```

---

## 🗺️ Route Navigation Map

```
HTTP Request comes in
        │
        ├─ GET /api/users/{id}
        │  └─► RestRoute
        │      └─► DynamicHeaderProcessor ──► ResponseEnrichmentProcessor
        │          └─► direct:read-user-from-file
        │              └─► DirectRoute (read logic)
        │
        ├─ GET /api/users/all
        │  └─► RestRoute
        │      └─► DynamicHeaderProcessor ──► ResponseEnrichmentProcessor
        │          └─► pollEnrich(file source, timeout)
        │
        ├─ POST /api/users
        │  └─► RestRoute
        │      └─► DynamicHeaderProcessor ──► ResponseEnrichmentProcessor
        │          └─► direct:write-user-to-file
        │              └─► DirectRoute (write logic)
        │
        └─ PUT /api/users/{id}
           └─► RestRoute
               └─► DynamicHeaderProcessor ──► ResponseEnrichmentProcessor
                   └─► direct:update-user-file
                       └─► DirectRoute (update logic)

Error occurs at any step
        │
        └─► UtilityRoute (Error Handler)
            └─► onException()
                └─► Return error response
```

---

## ⏱️ Timing Diagram

```
TIME    COMPONENT              ACTION                    DURATION
────────────────────────────────────────────────────────────────
T+0ms   HTTP Transport         Receive request          1ms
T+1ms   REST DSL              Match endpoint            1ms
T+2ms   Exchange              Create object            <1ms
T+2ms   DynamicHeaderProc     Add headers              <1ms
T+3ms   DirectRoute           Start execution          0ms
T+3ms   FileComponent         Read file                15-50ms
T+53ms  Jackson               Unmarshal JSON           2-5ms
T+58ms  ResponseEnrichmentProc Add metrics             <1ms
T+58ms  REST DSL              Format response          1ms
T+59ms  Servlet               Send HTTP response       1ms
T+60ms  Network               Transport response       1-5ms
T+61ms  CLIENT                Receive response         0ms
────────────────────────────────────────────────────────────────
                                           TOTAL: 60-65ms
```

---

## 🔀 Conditional Logic Flow

```
DirectRoute: choice() pattern

from("direct:read-user-from-file")
    │
    ├─ .log("Starting...")
    │
    └─ .choice()
        │
        ├─ when(header("filename").isNotNull())
        │  │
        │  ├─ .log("Reading file...")
        │  ├─ .to("file:data/input...")
        │  ├─ .log("File content...")
        │  ├─ .unmarshal().json()
        │  └─ .log("Unmarshalled successfully")
        │
        └─ otherwise()
           │
           └─ .setBody(constant("{error: filename not provided}"))


Result:
┌─────────────────────────────┐
│ filename header exists?     │
├────────────┬────────────────┤
│ YES        │ NO             │
├────────────┼────────────────┤
│ Read file  │ Return error   │
│ Return     │ message        │
│ content    │                │
└────────────┴────────────────┘
```

---

**Visual Guide Complete!**

Use these diagrams to understand how requests flow through the Camel REST DSL system.
