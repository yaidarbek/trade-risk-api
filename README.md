# Trade Risk API

A Spring Boot REST API for equity derivatives position management, PnL tracking, and risk exposure reporting. Designed to simulate a simplified version of a trading risk platform used in front office and risk management.

## Features

- **Position Management**: CRUD operations for equity derivative positions (stocks, options, futures)
- **Real-time PnL**: Mark-to-market P&L calculation with Greek sensitivities (Delta, Gamma, Vega, Theta)
- **Risk Exposure**: Portfolio-level risk aggregation with VaR (Value at Risk) estimation
- **Trade Lifecycle**: Book trades, validate limits, track settlement status
- **Margin Reporting**: Initial margin and maintenance margin calculations
- **Audit Trail**: Full trade history with timestamps and state transitions

## Architecture

```
┌──────────────────────────────────────────────┐
│              REST API Layer                    │
│  (Controllers + DTOs + Validation)            │
├──────────────────────────────────────────────┤
│              Service Layer                     │
│  (Business Logic + Risk Calculations)         │
├──────────────────────────────────────────────┤
│              Repository Layer                  │
│  (Spring Data JPA + PostgreSQL)               │
├──────────────────────────────────────────────┤
│              Database                          │
│  (PostgreSQL - positions, trades, risk)       │
└──────────────────────────────────────────────┘
```

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Testing | JUnit 5, Mockito |
| Build | Maven |
| Containerization | Docker + Docker Compose |

## API Endpoints

### Positions
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/positions` | List all positions (with filters) |
| GET | `/api/positions/{id}` | Get position details |
| POST | `/api/positions` | Open new position |
| PUT | `/api/positions/{id}` | Update position |
| DELETE | `/api/positions/{id}` | Close position |

### Trades
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/trades` | List trades (with date/symbol filters) |
| POST | `/api/trades` | Book a new trade |
| GET | `/api/trades/{id}/status` | Trade lifecycle status |

### Risk & PnL
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/risk/pnl` | Portfolio P&L (realized + unrealized) |
| GET | `/api/risk/exposure` | Net exposure by asset class |
| GET | `/api/risk/var` | Value at Risk (parametric) |
| GET | `/api/risk/greeks` | Portfolio Greeks aggregation |
| GET | `/api/risk/margin` | Margin requirements |

## Running

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 14+ (or use Docker Compose)

### Quick Start

```bash
# Start PostgreSQL
docker-compose up -d db

# Run the application
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/trade-risk-api-1.0.0.jar
```

### Docker Compose (full stack)

```bash
docker-compose up
```

API available at: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html

## Configuration

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/traderisk
    username: trader
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

app:
  risk:
    var-confidence: 0.95
    var-horizon-days: 10
    margin-initial-pct: 0.15
    margin-maintenance-pct: 0.10
```

## Project Structure

```
src/main/java/com/trading/riskapi/
├── TradeRiskApiApplication.java
├── controller/
│   ├── PositionController.java
│   ├── TradeController.java
│   └── RiskController.java
├── service/
│   ├── PositionService.java
│   ├── TradeService.java
│   ├── RiskService.java
│   └── PricingService.java
├── model/
│   ├── Position.java
│   ├── Trade.java
│   └── enums/
├── repository/
│   ├── PositionRepository.java
│   └── TradeRepository.java
├── dto/
│   ├── PositionDTO.java
│   ├── TradeRequest.java
│   └── RiskReport.java
└── config/
    └── AppConfig.java
```
