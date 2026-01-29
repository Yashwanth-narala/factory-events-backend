# Factory Events Backend Service

This project is a Spring Boot–based backend service for ingesting, deduplicating, and analyzing factory machine events. It is designed to be thread-safe, scalable, and suitable for high-volume event ingestion.

---

## 🏗️ Architecture Overview

The application follows a **layered architecture**:


### Key Layers

- **Controller Layer**
    - Handles HTTP requests and query parameters
    - Delegates all business logic to the service layer
    - Examples:
        - `/events/batch`
        - `/stats`
        - `/stats/top-defect-lines`

- **Service Layer**
    - Core business logic
    - Validation, deduplication, update rules
    - Aggregation logic for stats and analytics
    - Transactional to ensure thread safety

- **Repository Layer**
    - Uses Spring Data JPA
    - Encapsulates database access
    - Uses JPQL queries for filtered reads

- **Database**
    - MySQL
    - `event_id` is the **primary key**
    - Enforces uniqueness at the database level

---

## 🔄 Event Ingestion Logic (`POST /events/batch`)

### Validation Rules
- `durationMs` must be ≥ 0 and ≤ 6 hours
- `eventTime` cannot be more than 15 minutes in the future

### Deduplication & Update Rules
1. If `eventId` does not exist → **INSERT**
2. If `eventId` exists:
    - Same payload hash → **DEDUPED**
    - Different payload + newer `receivedTime` → **UPDATED**
    - Older `receivedTime` → **IGNORED**

### Payload Hash
A deterministic hash is generated from:

This allows safe and efficient deduplication.

---

## 📊 Stats Endpoint (`GET /stats`)

Returns aggregated statistics for a machine within a time window.

### Metrics
- Total event count
- Total defects (excluding `defectCount = -1`)
- Average defect rate (defects per hour)
- Health status:
    - `Healthy` if avgDefectRate < 2.0
    - `Warning` otherwise

Time window logic:
- `start` → inclusive
- `end` → exclusive

---

## 🏭 Top Defect Lines (`GET /stats/top-defect-lines`)

Returns top production lines by defect count.

### Computation
- Filter by `factoryId` and time window
- Ignore `defectCount = -1`
- Group by `lineId`
- Calculate:
    - `totalDefects`
    - `eventCount`
    - `defectsPercent = (totalDefects / eventCount) * 100`
- Sort by `totalDefects` (descending)
- Apply result limit

Note: `defectsPercent` can exceed 100 if events produce multiple defects.

---

## 🔐 Thread Safety & Concurrency

- Service methods are transactional
- Deduplication is enforced by:
    - Application-level logic
    - Database primary key constraint (`event_id`)
- Concurrent ingestion was verified using a multi-threaded Java program (see BENCHMARK.md)

---

## 🧠 Design Assumptions

- `eventId` uniquely identifies an event
- `defectCount = -1` represents unknown / invalid defect data
- Database consistency is preferred over eventual consistency
- Aggregation logic is handled in the service layer for clarity and testability

---

## 🚀 Technologies Used

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- MySQL
- Lombok
- Maven

---

## ✅ Conclusion

This service is designed to be:
- Thread-safe
- Easy to reason about
- Scalable under concurrent load
- Cleanly separated by responsibility

It fulfills all functional and non-functional requirements of the assignment.
