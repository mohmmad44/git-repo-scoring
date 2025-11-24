# git-repo-scoring


# GitScore - GitHub Repository Popularity Analyzer

A robust, high-performance Spring Boot backend service that fetches, scores, and ranks GitHub repositories based on popularity and maintenance metrics.

---

## 🚀 Features

* **Smart Scoring Algorithm**: Uses **Logarithmic Scaling** and **Exponential Decay** to fairly rank repositories of all sizes (from 10 to 1M stars).
* **High Performance**:
    * **O(1) API Calls**: Avoids the N+1 problem by strictly using search metadata.
    * **Caching**: Implements `Caffeine` (in-memory) to handle high traffic and respect GitHub rate limits.
    * **Connection Pooling**: Uses Apache HttpClient 5 with HTTP/2 support for low-latency upstream calls.
* **Clean Architecture**: Built with Java 17 Records, OpenFeign, and Spring Boot 3.
* **Resilience**: Comprehensive Global Exception Handling for upstream failures and validation errors.
* **Documentation**: Integrated OpenAPI (Swagger UI).

---

## 🛠️ Tech Stack

* **Language**: Java 17
* **Framework**: Spring Boot 3.2.1
* **HTTP Client**: Spring Cloud OpenFeign + Apache HttpClient 5 (for Connection Pooling)
* **Caching**: Caffeine
* **Testing**: JUnit 5, Mockito, WireMock (Integration Testing)
* **Tools**: Maven, Lombok

---

## 🏃‍♂️ Getting Started

### Prerequisites
* Java 17+
* Maven 3.6+

### Installation & Run
1.  **Clone the repository** (or unzip the project):
    ```bash
    cd git-repo-scoring
    ```

2.  **Build the application**:
    ```bash
    mvn clean install
    ```

3.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```

The server will start on `http://localhost:8080`.

---

## 🔌 API Documentation

Once the application is running, access the interactive API documentation at:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### Key Endpoints

#### 1. Search (Query Parameters)
Standard RESTful filtering.
```http
GET /api/v1/repositories/popular?language=java&createdAfter=2023-01-01
