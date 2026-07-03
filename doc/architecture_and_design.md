# GDELT SDK: Architecture and Design Document

This document describes the architectural decisions, design patterns, configurations, and core mechanism implementations used to build the enterprise-grade GDELT SDK.

---

## 1. Modular Architecture & Software Design Patterns

The GDELT SDK is designed with a **loosely coupled, layered architecture** that separates concerns into dedicated modules. This architectural isolation is illustrated in the diagram below:

```text
=============================================================================
                               GDELT SDK LAYERS
=============================================================================
  [ CLIENT LAYER ]      ---> GdeltClient / GdeltHttpClient / PlaywrightClient
          |
          v
  [ SERVICE LAYER ]     ---> GeocodingService / EventServiceImpl
          |
          v
  [ SCHEDULER LAYER ]   ---> JobManager / MonitoringTask / SchedulerFactory
          |
          v
  [ PERSISTENCE LAYER ] ---> JpaEventRepository / JobRepository (DB Entities)
=============================================================================
```

To maintain clean code, several enterprise design patterns are used throughout the codebase:

### A. Strategy Pattern (Client Layer)
We define the core client interaction interface in `GdeltClient`. The SDK provides two different implementation strategies:
* `GdeltHttpClient` (Standard HTTP WebClient strategy)
* `PlaywrightGdeltClient` (Headless browser scraping strategy)

This allows the client to switch strategies at runtime (e.g. falling back to the browser scraper if the API returns a 429 rate limit) without modifying the classes that use it.

### B. Factory Pattern (Scheduler Layer)
Creating tasks dynamically inside multi-threaded engines can result in tight coupling if classes directly instantiate runners using `new`. 
We solve this using the **Factory Pattern** in `MonitoringTaskFactory`. The factory is registered as a Spring bean and injects dependencies like `GdeltClient` and `EventService`. It provides a clean creation method:
```java
public MonitoringTask create(GdeltRequest request);
```
This isolates the creation logic of the runnables from the scheduler engine.

### C. Repository Pattern (Persistence Layer)
Database CRUD operations are abstracted using the **Repository Pattern** through `EventRepository` and `JobRepository`. This decouples the service layer from direct SQL generation and JPA Entity Manager APIs, allowing developers to swap the persistence engine (e.g. from JPA/Hibernate to JDBC Template or NoSQL stores) without modifying service layers.

### D. Decorator / Wrapper Pattern (Service Orchestration)
The `MonitoringServiceImpl` acts as a facade and orchestrator over geocoding services, client interfaces, and background schedulers. It wraps these services into a single clean API (`startMonitoring` and `stopMonitoring`) for client applications.

---

## 2. PostgreSQL and SQLite Compatibility Design

The SDK supports both SQLite (for local development) and PostgreSQL (for production). The database schema layout, DDL configurations, and dynamic properties mapping are detailed below:

### Database Schemas

#### A. Events Table (`events`)
Used to store crawled news events. The `url` field is marked as a unique index to prevent duplicate records.

| Column Name | SQL Data Type (SQLite) | SQL Data Type (PostgreSQL) | Constraints | Description |
|---|---|---|---|---|
| **id** | INTEGER | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Auto-generated identifier |
| **url** | TEXT | VARCHAR(2048) | UNIQUE, NOT NULL | Unique URL of the article |
| **title** | TEXT | VARCHAR(1024) | | Title of the news article |
| **domain** | TEXT | VARCHAR(256) | | Domain of the news source |
| **language** | TEXT | VARCHAR(64) | | Language of the article |
| **sourceCountry** | TEXT | VARCHAR(128) | | Origin country of the news |
| **seenDate** | TEXT | VARCHAR(64) | | Date the article was indexed |
| **tone** | REAL | DOUBLE PRECISION | | Sentiment tone rating |

#### B. Jobs Table (`monitoring_jobs`)
Tracks background crawler tasks.

| Column Name | SQL Data Type (SQLite) | SQL Data Type (PostgreSQL) | Constraints | Description |
|---|---|---|---|---|
| **jobId** | TEXT | VARCHAR(256) | PRIMARY KEY | Unique UUID identifier for the job |
| **status** | TEXT | VARCHAR(64) | NOT NULL | Enum: `RUNNING`, `STOPPED`, `FAILED` |
| **createdAt** | TEXT | TIMESTAMP | NOT NULL | Timestamp when the job started |
| **region** | TEXT | VARCHAR(256) | | Target region name |
| **latitude** | REAL | DOUBLE PRECISION | | Query coordinate latitude |
| **longitude** | REAL | DOUBLE PRECISION | | Query coordinate longitude |
| **radius** | INTEGER | INT | | Query radius in kilometers |

---

### Switch to PostgreSQL Configuration
To point the SDK to a PostgreSQL instance instead of the default SQLite database, configure your `src/main/resources/application.properties` (or inject properties as JVM system parameters at startup):

```properties
# PostgreSQL Database Connection Configuration
database.driver=org.postgresql.Driver
database.url=jdbc:postgresql://your-postgres-host:5432/gdelt_db
database.username=postgres_user
database.password=postgres_secure_pass
database.dialect=org.hibernate.dialect.PostgreSQLDialect
```

You can also pass these configurations dynamically at runtime:
```bash
java -Ddatabase.url=jdbc:postgresql://localhost:5432/my_db -Ddatabase.username=myuser -Ddatabase.password=mypass -jar my-app.jar
```

---

## 3. Resilience Engineering: Exponential Backoff & Jitter

The SDK uses exponential backoff with random jitter to handle HTTP 429 rate limits.

### Delays and Jitter Math

$$Delay = \min\left(InitialDelay \times 2^{attempt - 1},\ MaxDelay\right) + Jitter$$

Where:
* **$InitialDelay = 1,000\text{ ms}$**
* **$MaxDelay = 30,000\text{ ms}$**
* **$Jitter = \text{random integer between } 0 \text{ and } 1,000\text{ ms}$**

#### Backoff Interval Table

The table below illustrates the delay ranges for each retry attempt:

| Attempt Number | Base Delay Formula | Base Delay (ms) | Jitter Range (ms) | Total Delay Range (ms) |
|:---:|---|:---:|:---:|:---:|
| **1** | $1000 \times 2^0$ | 1,000 | 0 – 1,000 | **1,000 – 2,000** |
| **2** | $1000 \times 2^1$ | 2,000 | 0 – 1,000 | **2,000 – 3,000** |
| **3** | $1000 \times 2^2$ | 4,000 | 0 – 1,000 | **4,000 – 5,000** |
| **4** | $1000 \times 2^3$ | 8,000 | 0 – 1,000 | **8,000 – 9,000** |
| **5** | $1000 \times 2^4$ | 16,000 | 0 – 1,000 | **16,000 – 17,000** |
| **Exhausted** | Throws `RetryException` and triggers Playwright browser fallback |

---

## 4. Headless Browser (Playwright) Fallback Architecture

If standard HTTP WebClient requests fail after all retries, the system falls back to `PlaywrightGdeltClient`.

### Playwright Lifecycle & Process Safety
Headless browser processes run as native OS sub-processes (e.g. Node driver wrapper spawning a Chromium thread). If they are not closed correctly, they can cause memory leaks and zombie processes. 

To ensure process safety, the SDK wraps Playwright objects in Java's try-with-resources blocks. This guarantees that the native Chromium process terminates even if exceptions occur:

```java
public String fetchWithBrowser(String url) {
    try (Playwright playwright = Playwright.create()) {
        try (Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true))) {
            try (Page page = browser.newPage()) {
                page.navigate(url);
                return page.locator("body").innerText();
            }
        }
    } catch (Exception e) {
        logger.error("Failed to fetch with browser", e);
        throw new GdeltException("Browser fetch failed", e);
    }
}
```

---

## 5. Event Deduplication Design

To prevent duplicate crawled events from being written to the database, the SDK implements check-before-insert logic:

* **Key Unique Constraint:** In the `events` table, the `url` column is marked as unique.
* **Transactional Check-and-Insert:** Inside [EventServiceImpl.java](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/service/EventServiceImpl.java), before mapping and saving an event, the code runs a lookup:
  ```java
  if (event.getUrl() != null && repository.findByUrl(event.getUrl()).isPresent()) {
      logger.info("Duplicate article skipped : {}", event.getUrl());
      return;
  }
  ```
* **Atomicity:** Annotating `EventServiceImpl` with `@Transactional` ensures that lookup and save operations execute in a single database transaction, ensuring data integrity.
