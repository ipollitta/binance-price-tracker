# Binance Price Tracker

A Spring Boot application that periodically retrieves the average trading price of the BNB/USDT cryptocurrency pair from the Binance API, stores price records in PostgreSQL, and provides REST endpoints for price analysis.

## Technologies

- Java 25
- Spring Boot 3.5.16
- Spring Web
- Spring Data JPA
- Spring Boot Validation
- PostgreSQL 17
- Liquibase
- Maven
- Docker Compose
- JUnit 5 and Mockito

## Features

- Periodic price retrieval from the Binance API.
- Configurable polling interval.
- Persistent price storage in PostgreSQL.
- REST API for retrieving the latest price.
- Average price calculation using `BigDecimal`.
- Paginated price history.
- Price trend analysis (`UPWARD`, `DOWNWARD`, `FLAT`).
- Input validation and centralized exception handling.
- Configurable connection and read timeouts.
- Application logging.

## Requirements

- Java 25
- Docker and Docker Compose
- Git

## Configuration

Create a `.env` file in the project root:

```env
POSTGRES_DB=binance_prices
POSTGRES_USER=binance_user
POSTGRES_PASSWORD=your_password
BINANCE_POLL_INTERVAL=PT30S
```

The polling interval uses the ISO-8601 duration format:

- `PT30S` — 30 seconds.
- `PT1M` — 1 minute.
- `PT5M` — 5 minutes.

The `.env` file is excluded from Git.

## Running the application

### 1. Configure environment variables

Create the `.env` file in the project root using the example above.

### 2. Start PostgreSQL

```bash
docker compose up -d
```

Check the database status:

```bash
docker compose ps
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

Liquibase automatically applies database migrations on application startup.

## REST API

Base URL:

`http://localhost:8080/api/v1/prices`

All timestamps must use ISO-8601 format with a timezone, for example:

`2026-12-30T10:00:00Z`

All endpoints use the HTTP `GET` method.

### 1. Get the latest price

**Endpoint:**

```http
GET /api/v1/prices/latest
```

Returns the most recently stored price.

**Example request:**

```bash
curl -i "http://localhost:8080/api/v1/prices/latest"
```

**Example response:**

```json
{
  "symbol": "BNBUSDT",
  "price": 850.25,
  "fetchedAt": "2026-12-30T10:00:00Z"
}
```

### 2. Get average price

**Endpoint:**

```http
GET /api/v1/prices/average
```

Calculates the average price between two timestamps.

**Parameters:**

- `from` — start of the period (required).
- `to` — end of the period (required).

**Example request:**

```bash
curl -i "http://localhost:8080/api/v1/prices/average?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z"
```

**Example response:**

```json
{
  "averagePrice": 850.25
}
```

### 3. Get price history

**Endpoint:**

```http
GET /api/v1/prices
```

Returns paginated price history for the specified period, sorted by timestamp in descending order.

**Parameters:**

- `from` — start of the period (required).
- `to` — end of the period (required).
- `page` — page number, starting from 0 (default: 0).
- `size` — number of records per page (default: 10, maximum: 100).

**Example request — first page:**

```bash
curl -i "http://localhost:8080/api/v1/prices?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z&page=0&size=10"
```

**Example request — second page:**

```bash
curl -i "http://localhost:8080/api/v1/prices?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z&page=1&size=10"
```

**Example request — 20 records per page:**

```bash
curl -i "http://localhost:8080/api/v1/prices?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z&page=0&size=20"
```

**Example response:**

```json
{
  "items": [
    {
      "symbol": "BNBUSDT",
      "price": 850.25,
      "fetchedAt": "2026-12-30T12:00:00Z"
    },
    {
      "symbol": "BNBUSDT",
      "price": 849.90,
      "fetchedAt": "2026-12-30T11:59:30Z"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 2,
  "hasNext": false
}
```

### 4. Get price trend

**Endpoint:**

```http
GET /api/v1/prices/trend
```

Analyzes the first and last recorded prices in the specified period and determines the overall trend.

**Parameters:**

- `from` — start of the period (required).
- `to` — end of the period (required).

**Example request:**

```bash
curl -i "http://localhost:8080/api/v1/prices/trend?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z"
```

**Possible trend values:**

- `UPWARD` — the price increased.
- `DOWNWARD` — the price decreased.
- `FLAT` — the price remained unchanged.

**Example response:**

```json
{
  "symbol": "BNBUSDT",
  "start_date": "2026-12-30",
  "end_date": "2026-12-30",
  "trend": "UPWARD"
}
```

### HTTP responses

- `200 OK` — request completed successfully.
- `400 Bad Request` — invalid parameters or date range.
- `404 Not Found` — no matching price records found.
- `502 Bad Gateway` — external Binance API request failed.

## Testing

Run all tests:

```bash
./mvnw clean test
```

The project includes:

- Unit tests for service logic using JUnit 5 and Mockito.
- Integration tests for repository operations using PostgreSQL.

## Database migrations

Liquibase manages database schema changes.

Migration files are located in:

```text
src/main/resources/db/changelog/
```

## License

This project was created as a test assignment.