# GDELT SDK - Complete Flow Explanation

## Overview

The GDELT SDK continuously monitors events from GDELT for a given location. It runs as a background service, periodically fetches events, handles API failures using retries, optionally uses a Playwright headless browser as a fallback, removes duplicate events, and stores new events in the configured database.

---

# Complete Flow

```text
User
 │
 ▼
MonitoringService
 │
 ▼
JobManager
 │
 ▼
MonitoringTaskFactory
 │
 ▼
MonitoringTask
 │
 ▼
GdeltClient
 │
 ▼
Retry Framework
 │
 ├──────────────► WebClient
 │
 └──────────────► Playwright (Fallback)
 │
 ▼
GDELT API
 │
 ▼
Response Parser
 │
 ▼
EventService
 │
 ▼
Deduplication
 │
 ▼
Repository
 │
 ▼
SQLite / PostgreSQL
```

---

# Step 1 - User Starts Monitoring

The application starts monitoring by calling:

```java
monitoringService.startMonitoring(request);
```

The request contains:

* Region
* Latitude
* Longitude
* Radius
* Poll Interval

Example:

```
Region    : India
Latitude  : 19.0760
Longitude : 72.8777
Radius    : 50 KM
```

The `MonitoringService` acts as the public entry point of the SDK.

---

# Step 2 - JobManager

The `MonitoringService` forwards the request to the `JobManager`.

Responsibilities of `JobManager`:

* Generate a unique Job ID.
* Create a new monitoring task.
* Schedule the task.
* Track running jobs.
* Stop monitoring when requested.

Example:

```
MonitoringService

↓

JobManager

↓

Create Job

↓

Generate Job ID

↓

Schedule Task
```

---

# Step 3 - MonitoringTaskFactory

Instead of creating `MonitoringTask` directly, the `JobManager` delegates task creation to `MonitoringTaskFactory`.

Responsibilities:

* Create a new `MonitoringTask`.
* Inject required dependencies.
* Return a fully initialized task.

Benefits:

* Keeps `JobManager` simple.
* Centralizes task creation.
* Makes the SDK easier to maintain.

---

# Step 4 - PollingScheduler

The `PollingScheduler` uses Java's `ScheduledExecutorService` to execute monitoring tasks at a fixed interval.

Example:

```
Every 120 Seconds

↓

Execute MonitoringTask
```

This avoids manually managing threads with infinite loops.

---

# Step 5 - MonitoringTask

`MonitoringTask` performs one complete polling cycle.

Responsibilities:

1. Call the GDELT client.
2. Receive events.
3. Send events to `EventService`.

Flow:

```
Polling Started

↓

Call GDELT

↓

Receive Events

↓

Send Events to EventService

↓

Polling Completed
```

---

# Step 6 - GdeltClient

`GdeltClient` is responsible for communicating with the GDELT API.

Responsibilities:

* Build the request.
* Configure headers.
* Execute HTTP requests.
* Return the raw response.

It uses Spring's `WebClient` internally.

---

# Step 7 - Retry Framework

Every API request passes through the retry framework.

Flow:

```
HTTP Request

↓

Success?

↓

Yes → Return Response

↓

No

↓

Retryable Error?

↓

Yes

↓

Wait (Exponential Backoff)

↓

Retry
```

Retryable status codes:

* 429
* 500
* 502
* 503
* 504

The framework also adds random jitter to avoid retry storms.

---

# Step 8 - Playwright Fallback

If API requests continue to fail or browser-based retrieval is required, the SDK can use Playwright as a fallback.

Flow:

```
API Request

↓

Repeated Failure

↓

Launch Playwright

↓

Open Target Page

↓

Extract Data

↓

Continue Processing
```

Playwright is **not the primary mechanism**. It is only used as a fallback strategy.

---

# Step 9 - Response Parser

The GDELT API returns JSON.

Example:

```json
{
    "articles": [
        ...
    ]
}
```

The parser converts the JSON into Java objects.

Flow:

```
JSON

↓

Parser

↓

List<Event>
```

This keeps JSON handling isolated from the rest of the application.

---

# Step 10 - EventService

`EventService` contains the business logic.

Responsibilities:

* Receive parsed events.
* Convert events into database entities.
* Perform deduplication.
* Save new events.

---

# Step 11 - Deduplication

Before saving an event, the SDK checks whether it already exists.

Current strategy:

```
Event

↓

Check URL

↓

Exists?

↓

Yes → Skip

↓

No → Save
```

This prevents duplicate records from being stored during repeated polling.

---

# Step 12 - Repository

The repository handles database operations.

Responsibilities:

* Save events.
* Check for existing records.
* Hide database implementation details.

The rest of the SDK does not know whether SQLite or PostgreSQL is being used.

---

# Step 13 - Hibernate

Hibernate converts Java entities into SQL statements automatically.

Flow:

```
EventEntity

↓

Hibernate

↓

SQL

↓

Database
```

No SQL queries need to be written manually for basic persistence.

---

# Step 14 - Database

Events are stored in the configured database.

Supported databases:

* SQLite
* PostgreSQL

The SDK is designed so that switching databases requires only configuration changes.

---

# Continuous Monitoring

The monitoring process repeats automatically.

```
Fetch Events

↓

Retry if Needed

↓

Parse Response

↓

Remove Duplicates

↓

Save Events

↓

Wait

↓

Repeat
```

This loop continues until the monitoring job is stopped.

---

# Why This Design?

Each class has a single responsibility.

| Component             | Responsibility                 |
| --------------------- | ------------------------------ |
| MonitoringService     | Public SDK entry point         |
| JobManager            | Manage monitoring jobs         |
| MonitoringTaskFactory | Create monitoring tasks        |
| MonitoringTask        | Execute polling                |
| GdeltClient           | Communicate with GDELT         |
| Retry Framework       | Handle retries and backoff     |
| Playwright            | Fallback retrieval mechanism   |
| Response Parser       | Convert JSON into Java objects |
| EventService          | Business logic                 |
| Repository            | Database operations            |
| Hibernate             | ORM layer                      |

This modular architecture makes the SDK easy to maintain, test, and extend.

---

# End-to-End Workflow

```text
Application
      │
      ▼
MonitoringService
      │
      ▼
JobManager
      │
      ▼
MonitoringTaskFactory
      │
      ▼
MonitoringTask
      │
      ▼
GdeltClient
      │
      ▼
Retry Framework
      │
      ├────────────► WebClient
      │
      └────────────► Playwright (Fallback)
      │
      ▼
GDELT API
      │
      ▼
Response Parser
      │
      ▼
EventService
      │
      ▼
Deduplication
      │
      ▼
Repository
      │
      ▼
Hibernate
      │
      ▼
SQLite / PostgreSQL
```
