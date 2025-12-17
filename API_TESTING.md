# API Testing Examples

This file contains real examples to test the Camel REST DSL endpoints.

## Prerequisites

- Application running on http://localhost:8080
- `curl` installed (Windows PowerShell or Git Bash)
- Sample files in `data/input/` directory

---

## Test 1: Get User by ID (Simple GET)

### Using cURL (Git Bash / Command Prompt)
```bash
curl -i http://localhost:8080/api/users/001
```

### Using PowerShell
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/001" -Method Get -Verbose
$response | ConvertTo-Json
```

### Expected Response
```
HTTP/1.1 200 OK
Content-Type: application/json
X-Correlation-ID: ID-lenovo-57E8-1702816215345
X-Processing-Time: 45ms
X-Timestamp: 1702816215345

{
  "id": "001",
  "name": "John Doe",
  "email": "john.doe@company.com",
  "department": "Engineering"
}
```

---

## Test 2: Get User 002

### Using cURL
```bash
curl -i http://localhost:8080/api/users/002
```

### Using PowerShell
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/002" -Method Get
$response
```

### Expected Response
```json
{
  "id": "002",
  "name": "Jane Smith",
  "email": "jane.smith@company.com",
  "department": "Product"
}
```

---

## Test 3: Get All Users (Using pollEnrich)

### Using cURL
```bash
curl -i http://localhost:8080/api/users/all
```

### Using PowerShell
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/all" -Method Get
$response | ConvertTo-Json
```

### Expected Response
```json
[
  {
    "id": "001",
    "name": "John Doe",
    "email": "john.doe@company.com",
    "department": "Engineering"
  },
  {
    "id": "002",
    "name": "Jane Smith",
    "email": "jane.smith@company.com",
    "department": "Product"
  },
  {
    "id": "003",
    "name": "Bob Johnson",
    "email": "bob.johnson@company.com",
    "department": "Sales"
  }
]
```

---

## Test 4: Create New User (POST)

### Using cURL (Command Prompt - Windows)
```cmd
curl -X POST http://localhost:8080/api/users ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Alice Cooper\",\"email\":\"alice.cooper@company.com\",\"department\":\"HR\"}"
```

### Using cURL (PowerShell)
```powershell
$body = @{
    name = "Alice Cooper"
    email = "alice.cooper@company.com"
    department = "HR"
} | ConvertTo-Json

curl -X POST http://localhost:8080/api/users `
  -H "Content-Type: application/json" `
  -d $body
```

### Using PowerShell (Native)
```powershell
$body = @{
    name = "Alice Cooper"
    email = "alice.cooper@company.com"
    department = "HR"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body

$response
```

### Expected Response
```json
{
  "status": "success",
  "userId": "20231217143025123"
}
```

### Verify File Created
```bash
# Check if file was created in data/output/
dir data\output\

# View the created file
type data\output\user-20231217143025123.json
```

---

## Test 5: Create Another User

### Using PowerShell
```powershell
$body = @{
    name = "Charlie Brown"
    email = "charlie.brown@company.com"
    department = "Marketing"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

---

## Test 6: Update Existing User (PUT)

### Using cURL (Command Prompt)
```cmd
curl -X PUT http://localhost:8080/api/users/001 ^
  -H "Content-Type: application/json" ^
  -d "{\"id\":\"001\",\"name\":\"John Updated\",\"email\":\"john.updated@company.com\",\"department\":\"Engineering\"}"
```

### Using PowerShell
```powershell
$body = @{
    id = "001"
    name = "John Updated"
    email = "john.updated@company.com"
    department = "Engineering"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/001" `
  -Method Put `
  -ContentType "application/json" `
  -Body $body

$response
```

### Expected Response
```json
{
  "status": "updated",
  "userId": "001"
}
```

---

## Test 7: Check Response Headers

### Using cURL (Verbose)
```bash
curl -v http://localhost:8080/api/users/001
```

This shows all headers including custom ones:
```
< HTTP/1.1 200 OK
< X-Correlation-ID: ID-lenovo-57E8-1702816215345
< X-Processing-Time: 45ms
< X-Timestamp: 1702816215345
< Content-Type: application/json
< Content-Length: 126
```

### Using PowerShell (Get Headers)
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/001" -Method Get
$response.Headers
```

---

## Test 8: Error Testing (Non-existent User)

### Using cURL
```bash
curl -i http://localhost:8080/api/users/999
```

### Expected: File Not Found
The Camel error handler will catch this and return an error response.

---

## Test 9: Invalid JSON (POST)

### Using cURL (Command Prompt)
```cmd
curl -X POST http://localhost:8080/api/users ^
  -H "Content-Type: application/json" ^
  -d "{invalid json}"
```

### Expected: 400 Bad Request or error response

---

## Test 10: Multiple Requests with Correlation Tracking

### Request 1
```bash
curl -i -H "X-Correlation-ID: BATCH-TEST-001" http://localhost:8080/api/users/001
```

### Request 2
```bash
curl -i -H "X-Correlation-ID: BATCH-TEST-002" http://localhost:8080/api/users/002
```

### Observation
Each request maintains its correlation ID through the entire flow, visible in logs and response headers.

---

## Batch Testing Script (PowerShell)

Save as `test-api.ps1`:

```powershell
# Camel REST DSL API Test Script

$baseUrl = "http://localhost:8080/api"
$timestamp = Get-Date -Format "yyyyMMddHHmmss"

Write-Host "=== Camel REST DSL API Tests ===" -ForegroundColor Green

# Test 1: Get User 001
Write-Host "`nTest 1: Get User 001"
$response = Invoke-RestMethod -Uri "$baseUrl/users/001" -Method Get
$response | ConvertTo-Json
Write-Host "Status: Success" -ForegroundColor Green

# Test 2: Get All Users
Write-Host "`nTest 2: Get All Users"
$response = Invoke-RestMethod -Uri "$baseUrl/users/all" -Method Get
$response.Count
Write-Host "Status: Success ($($response.Count) users)" -ForegroundColor Green

# Test 3: Create User
Write-Host "`nTest 3: Create New User"
$newUser = @{
    name = "Test User $timestamp"
    email = "test$timestamp@example.com"
    department = "Testing"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "$baseUrl/users" -Method Post -ContentType "application/json" -Body $newUser
$response | ConvertTo-Json
Write-Host "Status: Success" -ForegroundColor Green

# Test 4: Update User
Write-Host "`nTest 4: Update User 001"
$updatedUser = @{
    id = "001"
    name = "John Updated $timestamp"
    email = "john.updated@example.com"
    department = "Engineering"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "$baseUrl/users/001" -Method Put -ContentType "application/json" -Body $updatedUser
$response | ConvertTo-Json
Write-Host "Status: Success" -ForegroundColor Green

Write-Host "`n=== All Tests Completed ===" -ForegroundColor Green
```

### Run the Script
```powershell
./test-api.ps1
```

---

## Monitoring Application Logs

### In Running Terminal
Watch the console for logs like:

```
2023-12-17 10:30:15 - DynamicHeaderProcessor - Dynamic headers added - Correlation ID: ID-lenovo-57E8-1702816215345
2023-12-17 10:30:15 - RestRoute - Incoming GET request for user: 001
2023-12-17 10:30:15 - DirectRoute - Starting file read operation for: user-001.json
2023-12-17 10:30:15 - ResponseEnrichmentProcessor - Response enriched - Processing Time: 45ms
```

---

## Troubleshooting API Calls

| Issue | Solution |
|-------|----------|
| "Connection refused" | Ensure app is running: `mvn spring-boot:run` |
| "404 Not Found" | Check URL path: `/api/users/...` |
| "405 Method Not Allowed" | Use correct HTTP method (GET, POST, PUT) |
| "Bad Request" | Validate JSON syntax |
| "No such file" | Ensure sample files in `data/input/` |

---

## Performance Testing

### Simple Load Test (PowerShell)
```powershell
# Make 100 requests and measure response time
$results = @()

1..100 | ForEach-Object {
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/001" -Method Get
    $sw.Stop()
    $results += $sw.ElapsedMilliseconds
}

Write-Host "Avg Response Time: $($results | Measure-Object -Average | Select -ExpandProperty Average)ms"
Write-Host "Min Response Time: $($results | Measure-Object -Minimum | Select -ExpandProperty Minimum)ms"
Write-Host "Max Response Time: $($results | Measure-Object -Maximum | Select -ExpandProperty Maximum)ms"
```

---

## Summary

The REST API supports:
- ✅ GET /api/users/{id} - Read user
- ✅ GET /api/users/all - Get all users
- ✅ POST /api/users - Create user
- ✅ PUT /api/users/{id} - Update user
- ✅ Custom headers (X-Correlation-ID, X-Timestamp, X-Processing-Time)
- ✅ JSON request/response bodies
- ✅ Error handling

Test all endpoints to understand Camel's request flow!
