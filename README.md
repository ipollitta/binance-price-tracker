# Binance Price Tracker

A Spring Boot application that periodically retrieves the average trading price of a cryptocurrency pair from the Binance API, stores price records in PostgreSQL, and provides REST endpoints for price analysis.

## Technologies

- Java 25
- Spring Boot 3.5.16
- Spring Data JPA
- PostgreSQL 17
- Liquibase
- Maven
- Docker Compose
- JUnit 5 and Mockito

## Features

- Periodic price retrieval from Binance API.
- Configurable polling interval.
- Persistent price storage in PostgreSQL.
- REST API for retrieving the latest price.
- Average price calculation over a specified period.
- Paginated price history.
- Price trend analysis.
- Error handling and application logging.

## Requirements

- Java 17 or higher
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

The polling interval uses ISO-8601 duration format. For example, `PT30S` means 30 seconds.

## Running the application

### 1. Start PostgreSQL

```bash
docker compose up -d
```

Check the database status:

```bash
docker compose ps
```

### 2. Run the application

```bash
./mvnw spring-boot:run
```

The application starts on:

`http://localhost:8080`

### 3. Stop PostgreSQL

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

### Get the latest price

`GET /api/v1/prices/latest`

Returns the most recently stored price.

### Get average price

`GET /api/v1/prices/average?from={from}&to={to}`

Calculates the average price between two timestamps.

### Get price history

`GET /api/v1/prices?from={from}&to={to}&page=0&size=10`

Returns paginated price history for the specified period.

### Get price trend

`GET /api/v1/prices/trend?from={from}&to={to}`

Returns the first and last prices in the period, their difference, and the trend direction.

## Testing

Run all tests:

```bash
./mvnw test
```

The project includes unit tests for service logic and an integration test for PostgreSQL repository operations.

## Database migrations

Liquibase is used to manage database schema changes.

## License

This project was created as a test assignment.
