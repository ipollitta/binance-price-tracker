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
- Average price calculation over a specified period.
- Paginated price history.
- Price trend analysis.
- Input validation and centralized exception handling.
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

The polling interval uses the ISO-8601 duration format. For example, `PT30S` means 30 seconds.

The `.env` file is excluded from Git. Use `.env.example` as a configuration template.

## Running the application

### 1. Configure environment variables

Create `.env` in the project root using the example above.

### 2. Start PostgreSQL

```bash
docker compose up -d
```

Check the database status:

```bash
docker compose ps
```

PostgreSQL is exposed on port `5433`.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

Liquibase automatically applies database migrations on application startup.

### 4. Stop PostgreSQL

```bash
docker compose down
```

To remove the database volume as well:

```bash
docker compose down -v
```

**Warning:** The `-v` option permanently deletes the stored PostgreSQL data.

## REST API

Base URL: `/api/v1/prices`

All timestamps must use ISO-8601 format with a timezone offset, for example:

`2026-12-30T10:00:00Z`

### Get the latest price

`GET /api/v1/prices/latest`

Returns the most recently stored price.

### Get average price

`GET /api/v1/prices/average?from={from}&to={to}`

Calculates the average price between two timestamps.

Example:

`GET /api/v1/prices/average?from=2026-12-30T10:00:00Z&to=2026-12-30T12:00:00Z`

### Get price history

`GET /api/v1/prices?from={from}&to={to}&page=0&size=10`

Returns paginated price history for the specified period, sorted by timestamp in descending order.

Parameters:
- `from` — start of the period (required).
- `to` — end of the period (required).
- `page` — page number, starting from 0 (default: 0).
- `size` — number of records per page (default: 10, maximum: 100).

### Get price trend

`GET /api/v1/prices/trend?from={from}&to={to}`

Returns the first and last prices in the period, their difference, and the trend direction (`UPWARD`, `DOWNWARD`, or `FLAT`).

### HTTP responses

- `200 OK` — request completed successfully.
- `400 Bad Request` — invalid parameters or date range.
- `404 Not Found` — no matching price records found.
- `502 Bad Gateway` — Binance API request failed.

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

`src/main/resources/db/changelog/`

## License

This project was created as a test assignment.