# 🛡️ Safe URL Scanner

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/SpringBoot-WebFlux-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9.5-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/Messaging-RabbitMQ-FF6600?logo=rabbitmq&logoColor=white)
![Docker](https://img.shields.io/badge/Container-Docker-2496ED?logo=docker&logoColor=white)
![OpenAPI](https://img.shields.io/badge/API-OpenAPI%2FSwagger-85EA2D?logo=swagger&logoColor=white)
![Prometheus](https://img.shields.io/badge/Monitoring-Prometheus-E6522C?logo=prometheus&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

A **stateless**, **high-performance**, and extensible **reactive microservice** for URL safety scoring, designed with clean architecture, multi-protocol input support (**HTTP + RabbitMQ**), and advanced **observability**.

This service currently operates as an independent microservice but is architected as a worker component for future **Job Orchestrator** systems.

---

## 📌 Overview
Safe URL Scanner is designed as:
- A **Worker microservice** for job orchestration systems, enabling automated URL safety checks in distributed workflows.
- A **Standalone application** for validating URLs against phishing indicators and security risks.

### ✅ Real-world Use Cases
Where Safe URL Scanner can be applied:

- **Financial platforms**: Validate URLs in payment workflows to prevent phishing.
- **Recruitment systems**: Scan job-related links for malicious redirects.
- **Email gateways**: Detect suspicious URLs in incoming messages.
- **Content moderation tools**: Ensure embedded links are safe before publishing.
- **Enterprise security dashboards**: Provide real-time URL safety scoring for IT teams.
- **Automation platforms**: Integrate URL safety checks into job orchestration workflows.

---

## ✨ Features

### ✅ 1. Reactive Pipeline
- Built using **Spring WebFlux** for non-blocking, high-performance processing.
- Handles concurrent URL scans efficiently with backpressure support.

---

### ✅ 2. Dual Entry Points
Supports two input modes:

| Input Type            | Description                                                                 |
|-----------------------|-----------------------------------------------------------------------------|
| **HTTP REST API**     | Simple for clients, includes Swagger/OpenAPI documentation.               |
| **RabbitMQ Worker Mode** | Fire-and-forget worker consuming scan requests and publishing results. |

---

### ✅ 3. Intelligent Scoring System
- Assigns a **phishing score (0–100)** based on multiple factors:
  - **SAFE**: 0–40
  - **SUSPICIOUS**: 40–70
  - **DANGEROUS**: 70–100
- Provides a clear **verdict** for each URL scan.

---

### ✅ 4. Comprehensive Data Extraction
- **HTML Metadata**: Title and description using Jsoup.
- **SSL Details**: Validity, expiry, cipher suite, issuer, protocol, and SSL errors.
- **Redirect Analysis**: Final URL and redirect count.
- **Content Type**: Detects MIME type and encoding.

---

### ✅ 5. Advanced Logging & Tracing
- **Structured JSON logging** with Logback.
- **Micrometer OTEL tracing** for distributed observability.
- **MDC propagation** for reactive context, ensuring trace IDs and span IDs flow through the pipeline.

---

### ✅ 6. Observability & Metrics
- **Prometheus integration** via `/actuator/prometheus`.
- **Spring Boot Actuator endpoints** for health checks and system metrics.
- Custom metrics for scan count, duration, and results.

---

### ✅ 7. Containerized Deployment
- **Dockerized** using a multi-stage build for lightweight, secure images.
- Ready for **cloud deployment** (AWS ECS/Fargate, Kubernetes).

---

## 🛠 Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot (WebFlux)
- **Messaging:** RabbitMQ
- **Monitoring:** Micrometer + Prometheus
- **Docs:** OpenAPI + Swagger
- **HTML Parsing:** Jsoup
- **Containerization:** Docker

---


## 📂 Project Structure

```bash
safe-url-scanner/
├── Dockerfile                # Multi-stage Docker build for containerization
├── HELP.md                   # Spring Boot help file
├── README.md                 # Project documentation
├── mvnw                      # Maven wrapper script (Linux/Mac)
├── mvnw.cmd                  # Maven wrapper script (Windows)
├── pom.xml                   # Maven project descriptor
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com/syedhisham41/safe_url_scanner
│   │   │       ├── Config                          # Configuration classes (RabbitMQ, WebClient, Logging, Metrics)
│   │   │       ├── Constants                       # Enum and constant definitions
│   │   │       ├── Controller                      # REST controllers (ScanController)
│   │   │       ├── DTO                             # Data Transfer Objects for API and internal models
│   │   │       ├── Events                          # RabbitMQ event consumers and publishers
│   │   │       ├── Exceptions                      # Global exception handling
│   │   │       ├── Service                         # Core business logic (HTTP fetch, scoring, scanning)
│   │   │       └── SafeUrlScannerApplication.java  # Main application entry point
│   │   └── resources
│   │       ├── application.properties              # Application configuration
│   │       ├── logback-spring.xml                  # Logging configuration
│   │       ├── static                              # Static resources (if any)
│   │       └── templates                           # Template files (if any)
│   └── test
│       └── java
│           └── com/syedhisham41/safe_url_scanner
│               ├── Controller                           # Controller tests
│               ├── Service                              # Service layer tests
│               │   └── Http                             # HTTP fetch service tests
│               └── SafeUrlScannerApplicationTests.java  # Application context tests
.
```

---

## 🏗 Architecture Diagram

```mermaid
flowchart TD
    %% Styles
    classDef service fill:#2b7ce9,stroke:#1b4c99,stroke-width:1,color:#fff;
    classDef queue fill:#f29f05,stroke:#b36b00,stroke-width:1,color:#fff;
    classDef external fill:#555,stroke:#333,color:#fff;

    %% Nodes
    Client[Client / API Caller]:::external
    API[HTTP API Endpoint: /api/scan]:::service
    MQ[RabbitMQ Topic Exchange: worker.url.scanner.exchange]:::queue
    ReqQ[Requests Queue]:::queue
    StatusQ[Status Queue]:::queue
    ResultQ[Results Queue]:::queue

    %% Subgraph for Pipeline
    subgraph pipeline [Reactive Pipeline - Spring WebFlux]
        Redirects[Redirect Analysis]:::service
        SSL[SSL Validation & Certificate Checks]:::service
        Metadata[HTML Metadata Parsing - Jsoup]:::service
        Scoring[Score Generator Service]:::service
    end

    Response[Generate ScanResponse DTO]:::service
    Metrics[Prometheus Metrics + Actuator]:::service
    Logging[Micrometer OTEL + MDC Logging]:::service

    %% HTTP Flow
    Client -->|POST Request| API
    API --> pipeline
    pipeline --> Response
    Response -->|Return JSON| Client

    %% Inside Pipeline Steps
    Redirects --> SSL --> Metadata --> Scoring

    %% RabbitMQ Flow
    MQ --> ReqQ
    ReqQ --> pipeline
    pipeline --> StatusQ
    pipeline --> ResultQ

    %% Observability
    pipeline --> Metrics
    pipeline --> Logging
```

---

## ▶ Running the project

### 🐳 Docker Support
This project includes a multi-stage Dockerfile for lightweight deployment.

**Build image**
```bash
docker build -t safe-url-scanner .
```

**Run container**
```bash
docker run -p 8080:8080 safe-url-scanner
```

*(Note: Current Dockerfile does not bundle RabbitMQ. RMQ is expected to run externally — e.g., by Job Orchestrator or docker-compose.)*

### ▶ Run Locally

#### 1️⃣ Clone the repository
```bash
git clone https://github.com/syedhisham41/safe-url-scanner.git
cd safe-url-scanner
```

#### 2️⃣ Run with Maven
```bash
mvn clean install
mvn spring-boot:run
```

The service will start on:
```bash
http://localhost:8080/
```

#### 3️⃣ Run Tests
```bash
mvn test
```

#### 4️⃣ Build JAR
```bash
mvn clean package
java -jar target/safe-url-scanner.jar
```

---

## 📬 RabbitMQ Integration

Uses **3 queues** mapped via routing keys:
```bash
worker.url.scanner.requests.queue
worker.url.scanner.results.queue
worker.url.scanner.status.queue
```

**Queue Responsibilities**:
- **Requests Queue** → Receives url scan requests  
- **Results Queue** → Publishes final url scan results  
- **Status Queue** → Publishes intermediate processing states (dashboards, orchestrators) 


**Exchanges & Routing Keys**:
- Topic exchange
- Routing keys mapped per queue

**Message Flow**:

- Client (Job Orchestrator or any client) → requests.queue
- Worker picks the request
- Worker pushes status to status.queue
- Worker pushes final results to results.queue

---
---

## 🌐 API Endpoint
**POST** `http://localhost:8080/api/scan`

### Sample Request
```json
{
  "url": "https://google.com"
}
```

### Sample Response
```json
{
  "url": "https://google.com",
  "finalUrl": "https://www.google.com/",
  "status": 200,
  "redirects": 1,
  "sslData": {
    "valid": true,
    "expiresInDays": 44,
    "protocol": "TLSv1.3",
    "cipherSuite": "TLS_AES_256_GCM_SHA384",
    "certIssuer": "CN=WR2, O=Google Trust Services, C=US",
    "sslError": ""
  },
  "metaData": {
    "title": "Google",
    "description": null
  },
  "phishingScore": 15,
  "verdict": "SAFE",
  "contentType": "text/html;charset=ISO-8859-1",
  "responseTimeMs": 5320,
  "errorMessage": ""
}
```

---

## 🧩 Design & Extensibility

- **Reactive Microservice Architecture**:
  - Built on Spring WebFlux for non-blocking I/O and backpressure handling.
  - Ideal for high-concurrency environments and scalable workloads.

- **Pluggable scoring engine**:
  - Current implementation uses heuristic-based scoring.
  - Future implementations (ML models) can be added without breaking existing flow.

- **Dual protocol support**:
  - HTTP REST API for synchronous requests.
  - RabbitMQ for asynchronous, fire-and-forget processing.

- **Observability-first approach**:
  - Integrated Micrometer metrics and OTEL tracing.
  - Easily extendable for distributed tracing and advanced monitoring.

- **Cloud-ready deployment**:
  - Dockerized with multi-stage build.
  - Compatible with AWS ECS/Fargate, Kubernetes, or any container orchestration platform.


---


## 📊 Metrics & Observability

Safe URL Scanner exposes detailed metrics via **Prometheus** at `/actuator/prometheus`. These metrics help monitor performance, reliability, and scanning behavior.

### ✅ Key Metrics
- **scan_count_total**  
  - Type: Counter  
  - Description: Total number of scans processed.  
  - Tags:  
    - `request_source`: Indicates the source of the request (`http`, `mq`, `all`).  
    - Example:  
      ```
      scan_count_total{request_source="http"} 42
      scan_count_total{request_source="mq"} 58
      ```

- **scan_result_total**  
  - Type: Counter  
  - Description: Count of scan results by verdict.  
  - Tags:  
    - `result`: Indicates the verdict (`safe`, `suspicious`, `dangerous`, `error`).  
    - Example:  
      ```
      scan_result_total{result="safe"} 30
      scan_result_total{result="dangerous"} 5
      ```

- **scan_duration_seconds**  
  - Type: Histogram  
  - Description: Time taken to scan a URL.  
  - Tags:  
    - `le`: Bucket upper bound for latency in seconds.  
    - Example:  
      ```
      scan_duration_seconds_bucket{le="7.158278826"} 0
      scan_duration_seconds_bucket{le="30.0"} 0
      scan_duration_seconds_bucket{le="+Inf"} 0
      scan_duration_seconds_count 0
      scan_duration_seconds_sum 0.0
      ```

- **scan_duration_seconds_max**  
  - Type: Gauge  
  - Description: Maximum observed scan duration.  
    ```
    scan_duration_seconds_max 12.34
    ```

- **RabbitMQ Metrics**  
  - Examples:  
    - `rabbitmq_requeued_total{name="rabbit"}`
    - `rabbitmq_unrouted_published_total{name="rabbit"}`

---

### ✅ Why These Metrics Matter
- **Performance Monitoring**: Track latency and throughput for URL scans.
- **Reliability**: Detect anomalies in scan results distribution.
- **Source Analysis**: Understand traffic split between HTTP and MQ.
- **Alerting**: Configure alerts for high latency or dangerous verdict spikes.

---

## 🧪 Testing

- **Unit Tests**:
  - Core reactive pipeline tested using **JUnit 5** and **StepVerifier**.
  - Ensures non-blocking behavior and correct backpressure handling.

- **Mocking & Isolation**:
  - **Mockito** used for mocking service dependencies.
  - **MockWebServer** simulates external HTTP calls for SSL and metadata checks.

- **Reactive Context Validation**:
  - Tests verify MDC propagation for trace IDs and span IDs in reactive flows.

- **Coverage Goals**:
  - Current coverage focuses on `HttpFetchService` and scoring logic.
  - Future goal: >80% coverage including RabbitMQ consumers and error handling.


---

## 🔮 Future Enhancements
- Dashboard UI for visualization.
- ML-based phishing detection.

---

## 🔗 Links
[GitHub Repository](https://github.com/syedhisham41/safe-url-scanner)
