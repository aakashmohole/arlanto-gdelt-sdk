# GDELT SDK: Code Knowledge Transfer (KT) Guide

Welcome to the GDELT SDK project! This document is an exhaustive, developer-facing guide designed to facilitate onboarding, clarify the codebase structure, outline the responsibilities of each component, explain the internal thread pools, and provide instructions for running our validation suite.

---

## 1. Directory Tree & Comprehensive Component Mapping

The project follows a standard Maven package architecture under the package `org.arlanto`. Below is the complete structure of our codebase, followed by a detailed review of each component.

```text
src/main/java/org/arlanto/
│
├── client/                     # Client Layer: API and Browser connectivity
│   ├── GdeltClient.java        # Client strategy interface
│   ├── GdeltHttpClient.java    # WebClient request handler with Playwright fallback
│   ├── GdeltRequestBuilder.java# Location geocoder & query compiler
│   └── PlaywrightGdeltClient.java # Chromium headless engine controller
│
├── config/                     # Configuration Layer: Bean configurations
│   ├── AppConfig.java          # Core Spring component scan entrypoint
│   ├── DatabaseConfig.java     # SQLite & PostgreSQL JPA configuration
│   ├── SdkConfiguration.java   # Poll intervals, max retries, Playwright toggles
│   └── WebClientConfig.java    # WebClient builder with optimized User-Agent headers
│
├── constants/                  # Constant Constants definitions
│   ├── GdeltApiConstants.java  # GDELT Doc 2.0 URL endpoints & request fields
│   └── SdkConstants.java       # Retry counts, default delays, backoff parameters
│
├── entity/                     # Persistence Entities
│   ├── EventEntity.java        # JPA Mapping for crawling events
│   └── JobEntity.java          # JPA Mapping for active background jobs
│
├── mapper/                     # Model-to-Entity converter
│   └── EventMapper.java        # Transforms API model objects to JPA DB entities
│
├── model/                      # SDK Domain Models
│   ├── Event.java              # Represents a GDELT parsed article
│   ├── GdeltRequest.java       # Holds raw GDELT API request keys
│   ├── GdeltResponse.java      # Holds parsed lists of articles
│   ├── JobStatus.java          # enum (RUNNING, STOPPED, FAILED)
│   ├── MonitoringJob.java      # Encapsulates a monitoring job status
│   └── MonitoringRequest.java  # External API request payload
│
├── persistence/                # Database Repositories
│   ├── EventRepository.java    # Interface for event database access
│   └── JpaEventRepository.java # JPA EntityManager repository implementation
│
├── repository/                 # In-Memory & Database state orchestrator
│   └── JobRepository.java      # Coordinates persistent states and active thread futures
│
├── retry/                      # Custom Retry Execution Engine
│   ├── BackoffStrategy.java    # Strategy interface for delay calculations
│   ├── ExponentialBackoff.java # Calculates delays with exponential scaling + jitter
│   ├── RetryExecutor.java      # Invokes tasks wrapped in retry-on-failure wrappers
│   └── RetryPolicy.java        # Immutable configurations for retries
│
├── scheduler/                  # Background Scheduling Layer
│   ├── JobManager.java         # Submits, executes, and cancels background tasks
│   ├── MonitoringTask.java     # Polling task runnable executed in background threads
│   ├── MonitoringTaskFactory.java # Instantiates MonitoringTasks programmatically
│   ├── PollingScheduler.java   # Thin wrapper around ScheduledExecutorService
│   ├── RunningJob.java         # Pairs in-memory Future references with job metadata
│   └── SchedulerFactory.java   # Configures the ScheduledThreadPoolExecutor bean
│
├── service/                    # Business Service Layer
│   ├── EventService.java       # Core interface for persisting events
│   ├── EventServiceImpl.java   # Implements check-before-insert deduplication
│   ├── GeocodingService.java   # Resolves display addresses via OpenStreetMap API
│   ├── MonitoringService.java  # External interface to start/stop crawler loops
│   └── MonitoringServiceImpl.java # Implements API mapping and starts background tasks
│
├── exception/                  # Custom SDK Exceptions
│   ├── GdeltException.java     # Base SDK check/uncheck exception
│   └── RetryException.java     # Thrown when all retries are exhausted
│
└── test/                       # Verification Suite
    ├── TestClient.java         # Verifies geocoding fallbacks and WebClient fetches
    ├── TestDatabase.java       # Verifies SQLite/PostgreSQL JPA database operations
    ├── TestGdeltSdk.java       # Main integration script for async polling & DB checks
    └── TestMonitoringTask.java # Verifies a single run of MonitoringTask
```

---

## 2. In-Depth Class Descriptions & Dependency Interlock

To understand how the beans are wired together in the Spring Context, review their individual roles and dependencies:

### A. Core Clients & Geocoding
1. **`GdeltHttpClient`** (Depends on: `WebClient`, `GdeltRequestBuilder`, `GdeltResponseParser`, `RetryExecutor`, `SdkConfiguration`, `PlaywrightGdeltClient`):
   This is the central entry point for executing GDELT requests. It first translates the coordinates and region parameters via the request builder, then builds the query parameters. It attempts to load raw JSON contents using the shared WebClient bean. If the call fails due to HTTP 429 rate limits, it applies the `RetryExecutor`. If all 5 retries fail, it falls back to the `PlaywrightGdeltClient` browser.
2. **`GdeltRequestBuilder`** (Depends on: `GeocodingService`):
   GDELT Doc 2.0 API `/api/v2/doc/doc` is text-search-based only. Attempting to pass coordinates (e.g. `near:lat,long`) returns a query syntax error. This class resolves this by validating coordinates:
   * **If `region` is provided:** It calls `GeocodingService` to resolve coordinates to a display address. It then checks if the address contains the region string (e.g. if coords are `19.0760, 72.8777` and region is `"India"`, the display address contains `"India"`, which validates the input). If they do not match, it throws a `GdeltException`.
   * **If `region` is null/empty:** It calls `GeocodingService` to reverse-geocode the coordinates to a city, state, or country name (e.g., `"Mumbai"`), and uses that string as the text query to search GDELT.
3. **`PlaywrightGdeltClient`** (No dependencies):
   When rate limits are triggered, standard HTTP headers are often blocked. This component uses Microsoft Playwright to spin up a headless Chromium browser instance. It navigates to the GDELT URL, waits for the DOM load event, and scrapes the inner text of the `body` tag, bypassing bare HTTP client filters.
4. **`GeocodingService`** (Depends on: `WebClient`, `ObjectMapper`):
   Performs HTTP requests to the OpenStreetMap Nominatim reverse-geocoding API (`https://nominatim.openstreetmap.org/reverse`). It extracts address elements (`city`, `state`, `country`, and `display_name`) from the resolved location.

### B. Scheduler & Thread Management
1. **`JobManager`** (Depends on: `SchedulerFactory`, `MonitoringTaskFactory`, `JobRepository`):
   Responsible for the scheduling lifecycle. When a request to start monitoring is received, it registers a job, compiles it into a `MonitoringTask` via the factory, and schedules it to run at a fixed rate:
   ```java
   ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(task, 0, pollInterval, TimeUnit.SECONDS);
   ```
   It packages this future inside a `RunningJob` container and saves it to the `JobRepository`.
2. **`SchedulerFactory`** (No dependencies):
   Configures the core backing thread pool `ScheduledThreadPoolExecutor` with a pool size of 5. It implements:
   ```java
   @PreDestroy
   public void cleanUp() { scheduler.shutdown(); }
   ```
   This ensures that when the Spring application context closes (like when `context.close()` is called at the end of tests), all worker threads terminate cleanly, preventing the JVM from hanging.
3. **`JobRepository`** (Depends on: `EntityManager`):
   Combines in-memory active thread handles and persistent database records. It stores active `ScheduledFuture` reference handles in a `ConcurrentHashMap` in memory (since thread futures cannot be persisted in a database), but serializes and saves the job status, parameters, and timestamps to the database using `JobEntity`.

### C. Services & Persistence
1. **`EventServiceImpl`** (Depends on: `EventRepository`, `EventMapper`):
   Handles event business logic. Before persisting events to the database, it performs deduplication:
   ```java
   if (event.getUrl() != null && repository.findByUrl(event.getUrl()).isPresent()) {
       logger.info("Duplicate article skipped : {}", event.getUrl());
       return;
   }
   ```
   If it is a new article, it delegates to `EventMapper` and saves it. The class is annotated with `@Transactional` to ensure check-and-save operations run in an atomic database transaction.
2. **`JpaEventRepository`** (Depends on: `EntityManager`):
   Implements database writes and read checks. In the `save()` method, it checks if the entity has an ID:
   ```java
   if (event.getId() == null) {
       entityManager.persist(event);
   } else {
       entityManager.merge(event);
   }
   ```
   This ensures new events are inserted, while existing ones are updated without throwing database conflicts.

---

## 3. Core Workflows (Visual Flowcharts)

Below are the flow diagrams mapping out the main features of the GDELT SDK.

### A. Location-Based Query & Validation Flow
This flowchart maps the geocoding service validation logic. If `region` is null, it resolves coordinates to city/country fallback; if `region` is provided, it validates it against coordinate lookup to prevent GDELT API errors.

```text
               +----------------------------------------+
               |  Client Request: lat, lon, opt region  |
               +----------------------------------------+
                                    |
                                    v
                          /------------------\
                         /  Is region null?   \
                         \                    /
                          \------------------/
                             /            \
                      YES   /              \  NO
                           /                \
                          v                  v
       +-----------------------+   +-----------------------+
       |   Reverse Geocode     |   |   Reverse Geocode     |
       |  coords to fallback   |   |  coords to compare    |
       |  (e.g. City/Country)  |   |  against input region |
       +-----------------------+   +-----------------------+
                   |                           |
                   v                           v
       +-----------------------+      /-----------------\
       |   Build GDELT Query   |     /   Does address    \
       |  using city/country   |    <   contain region?   >
       +-----------------------+     \                   /
                   |                  \-----------------/
                   |                       /          \
                   |                YES   /            \  NO
                   |                     /              \
                   |                    v                v
                   |         +-------------------+  +-------------------+
                   |         | Confirm & Build   |  | Throw Exception:  |
                   |         | GDELT Text Query  |  | Validation Failed |
                   |         +-------------------+  +-------------------+
                   |                   |                      |
                   v                   v                      v
       +----------------------------------------------------------------+
       |                   Query GDELT Doc 2.0 API                      |
       +----------------------------------------------------------------+
```

---

### B. Rate-Limiting Bypass & Headless Browser Fallback Flow
This diagram details how the client handles HTTP 429 errors. It starts with WebClient, applies backoff retries with random jitter, and dynamically switches to Playwright headless browser crawling if standard calls fail.

```text
                       +-----------------------+
                       |    Call GDELT API     |
                       +-----------------------+
                                   |
                                   v
                         /-------------------\
                        /  Returns HTTP 429   \
                       <      or fails?       >
                        \                     /
                         \-------------------/
                            /             \
                     YES   /               \  NO
                          /                 \
                         v                   v
            +---------------------+   +-------------------------+
            |  Retry Exponential  |   | Parse GDELT JSON events |
            |  Backoff + Jitter   |   +-------------------------+
            +---------------------+                |
                       |                           v
                       v                       +-------+
             /-------------------\             |  END  |
            / Do all retries fail \            +-------+
           <       in the pool?    >
            \                     /
             \-------------------/
                /             \
         YES   /               \  NO
              /                 \
             v                   v
  +---------------------+   +-------------------------+
  |  Launch Headless    |   | Parse GDELT JSON events |
  |  Playwright Browser |   +-------------------------+
  +---------------------+                |
             |                           v
             v                       +-------+
  +---------------------+             |  END  |
  | Navigate to URL and |             +-------+
  | extract body text   |
  +---------------------+
             |
             v
  +-------------------------+
  | Parse raw JSON response |
  +-------------------------+
             |
             v
         +-------+
         |  END  |
         +-------+
```

---

### C. System Architecture Layer Diagram
The block diagram below highlights the layered design of the SDK. Component communications are decoupled into distinct layers, allowing other parts of the application to run independently.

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

---

## 4. Running the Verification Suite

All test classes are stored under the consolidated [org.arlanto.test](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/test/) package.

### A. Full Integration Flow Validation
Runs [TestGdeltSdk.java](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/test/TestGdeltSdk.java). It starts an asynchronous background monitor job, runs geocoding validation, pulls 50 articles, stores them in SQLite database, skips duplicates, and shuts down the thread pool:
```bash
mvn compile exec:java -Dexec.mainClass="org.arlanto.test.TestGdeltSdk"
```

### B. Geocoding Validation Fallback Test
Runs [TestClient.java](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/test/TestClient.java) to test standard WebClient calls and check if coordinates `19.0760, 72.8777` properly fall back to query `"Mumbai"`:
```bash
mvn compile exec:java -Dexec.mainClass="org.arlanto.test.TestClient"
```

### C. Database Connection & Transaction Test
Runs [TestDatabase.java](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/test/TestDatabase.java) to test Hibernate JPA connectivity, auto-DDL schema building, and saving events:
```bash
mvn compile exec:java -Dexec.mainClass="org.arlanto.test.TestDatabase"
```

### D. Coordinate Examples to Plug in and Test
Open [TestGdeltSdk.java](file:///Users/apple/Aakash/Spring/gdelt-sdk/src/main/java/org/arlanto/test/TestGdeltSdk.java) and change coordinates inside the configuration section to check other regions:

* **India (Mumbai):**
  ```java
  double latitude = 19.0760;
  double longitude = 72.8777;
  String region = "India";
  ```
* **United Kingdom (London):**
  ```java
  double latitude = 51.5074;
  double longitude = -0.1278;
  String region = null; // Auto-resolves city "London"
  ```
* **France (Paris):**
  ```java
  double latitude = 48.8566;
  double longitude = 2.3522;
  String region = "Paris"; // Validates that coordinates match Paris
  ```
* **USA (New York):**
  ```java
  double latitude = 40.7128;
  double longitude = -74.0060;
  String region = null; // Auto-resolves city "New York"
  ```
