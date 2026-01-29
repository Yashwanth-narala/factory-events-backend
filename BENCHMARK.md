# BENCHMARK – Concurrency & Thread Safety Verification

## Objective
To verify that the system behaves correctly under concurrent ingestion of events with the same `eventId`.

---

## Test Setup

- Database: MySQL
- Primary Key: `event_id`
- Threads: 10
- Tooling:
    - Java `ExecutorService`
    - `CountDownLatch`

Each thread attempted to insert the **same eventId** at the same time.

---

## Test Method

A standalone Java program was executed which:
1. Spawned 10 parallel threads
2. Each thread attempted to insert the same event record
3. After completion, the database was queried for row count

---

## Execution Output

Concurrency test finished
Threads fired: 10
Rows in DB for eventId 'CONCURRENT-MANUAL-1': 1

---

## Result Interpretation

- All threads executed concurrently
- Only one row was persisted
- No duplicate records were created
- No race conditions observed

---

## Conclusion

The system is **thread-safe** under concurrent ingestion scenarios due to:
- Transactional service logic
- Deterministic deduplication
- Database-level primary key enforcement

This satisfies the concurrency requirement of the assignment.