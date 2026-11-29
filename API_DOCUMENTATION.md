# Mail Campaign Manager (MCM) - API Documentation

## Base URL
`http://localhost:8080`

---

## Phase 1: System Status & Health Check

### 1. Get System Status
- **Method:** `GET`
- **Endpoint:** `/api/v1/status`
- **Response:** `200 OK`
```json
{
  "status": "UP",
  "applicationName": "Mail Campaign Manager (MCM)",
  "version": "1.0.0-SNAPSHOT",
  "environment": "development",
  "javaVersion": "17.0.21.1",
  "jvmVendor": "Eclipse Adoptium",
  "serverTime": "2026-11-29T13:07:29.668",
  "uptimeMillis": 10969,
  "message": "Phase 1: Java fundamentals and Maven project setup completed successfully."
}
```

---

## Phase 2: Campaign REST APIs

### 1. Create Campaign
- **Method:** `POST`
- **Endpoint:** `/api/v1/campaigns`
- **Headers:** `Content-Type: application/json`
- **Request Body:**
```json
{
  "name": "Q4 Product Launch",
  "subject": "Exclusive Discount Inside",
  "bodyHtml": "<h1>Special Offer</h1><p>Check out our new catalog.</p>",
  "batchSize": 100,
  "pauseDurationSeconds": 10,
  "scheduledAt": "2026-12-01T10:00:00"
}
```
- **Response:** `201 Created`
- **Header:** `Location: http://localhost:8080/api/v1/campaigns/1001`
```json
{
  "id": 1001,
  "name": "Q4 Product Launch",
  "subject": "Exclusive Discount Inside",
  "bodyHtml": "<h1>Special Offer</h1><p>Check out our new catalog.</p>",
  "status": "DRAFT",
  "batchSize": 100,
  "pauseDurationSeconds": 10,
  "totalRecipients": 0,
  "sentRecipients": 0,
  "failedRecipients": 0,
  "scheduledAt": "2026-12-01T10:00:00",
  "createdAt": "2026-11-29T15:34:56.170",
  "updatedAt": "2026-11-29T15:34:56.170"
}
```

---

### 2. List All Campaigns
- **Method:** `GET`
- **Endpoint:** `/api/v1/campaigns`
- **Optional Query Parameter:** `?status=DRAFT`
- **Response:** `200 OK`
```json
[
  {
    "id": 1001,
    "name": "Q4 Product Launch",
    "subject": "Exclusive Discount Inside",
    "status": "DRAFT",
    "batchSize": 100,
    "pauseDurationSeconds": 10,
    "totalRecipients": 0,
    "sentRecipients": 0,
    "failedRecipients": 0,
    "createdAt": "2026-11-29T15:34:56.170",
    "updatedAt": "2026-11-29T15:34:56.170"
  }
]
```

---

### 3. Get Campaign By ID
- **Method:** `GET`
- **Endpoint:** `/api/v1/campaigns/{id}`
- **Response:** `200 OK` (or `404 Not Found`)

---

### 4. Update Campaign
- **Method:** `PUT`
- **Endpoint:** `/api/v1/campaigns/{id}`
- **Request Body:**
```json
{
  "name": "Q4 Product Launch - Updated",
  "subject": "Updated Subject",
  "bodyHtml": "<h2>Updated content</h2>",
  "batchSize": 150,
  "pauseDurationSeconds": 15
}
```
- **Response:** `200 OK`

---

### 5. Update Campaign Status
- **Method:** `PATCH`
- **Endpoint:** `/api/v1/campaigns/{id}/status`
- **Request Body:**
```json
{
  "status": "SCHEDULED",
  "reason": "Approved by campaign team"
}
```
- **Response:** `200 OK`

---

### 6. Delete Campaign
- **Method:** `DELETE`
- **Endpoint:** `/api/v1/campaigns/{id}`
- **Response:** `204 No Content`

---

### 7. Validation Error Envelope (400 Bad Request)
When input constraints fail:
```json
{
  "statusCode": 400,
  "error": "Bad Request",
  "message": "Validation failed for input arguments",
  "path": "/api/v1/campaigns",
  "timestamp": "2026-11-29T15:34:56.170",
  "fieldErrors": {
    "name": "Campaign name is required and cannot be blank",
    "subject": "Email subject line is required",
    "batchSize": "Batch size must be at least 1 recipient per batch"
  }
}
```
