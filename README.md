# ServeOS

A simple way for independent restaurants to see whether they made money.

ServeOS is in early development. It saves daily sales and expenses for each restaurant and calculates profit by day, week or month. See the [roadmap](ROADMAP.md) for what comes next.

> **Not ready for real data.** There is no login yet, so run it only on your own computer with made-up numbers.

## Progress

| Date | What was added |
|---|---|
| Dec 22, 2026 | Step 1: first running backend |
| Dec 22, 2026 | Step 2: daily sales and expenses saved in PostgreSQL, with 14 automated tests |
| Dec 22, 2026 | Step 3: real profit by day, week and month, with rent spread across its month. 25 automated tests |

**Step 3: profit for one day, calculated from saved sales and expenses** (made-up numbers)

![JSON response showing sales, expenses and profit for December 22](docs/screenshots/step-3-profit.png)

**Step 2: a saved day of sales, with the total worked out by ServeOS** (made-up numbers)

![JSON response showing cash, card and delivery sales with a total of 1460.50](docs/screenshots/step-2-daily-sales.png)

## Built with

Java 21, Spring Boot, PostgreSQL, Flyway, Docker and Testcontainers. A React website is planned.

## How it works

```mermaid
flowchart LR
    Browser --> Controller --> Service --> Repository --> PostgreSQL
```

- Every sale and expense belongs to one restaurant.
- Money uses `BigDecimal`, so cents are exact.
- Rent is shared across every day of its month, so one day can be compared with another.
- A day's sales can only be entered once.
- Bad data is checked in Java and again by the database.

## Run it on Windows

You need Java 21 (Eclipse Temurin) and Docker Desktop.

1. Copy `.env.example` to `.env` and choose a password.
2. Start Docker Desktop.
3. Run `start-backend.cmd`.
4. Open <http://localhost:8080/api/restaurants/1/daily-sales>.

## API

| Method | Address | What it does |
|---|---|---|
| GET | `/api/restaurants/{id}/daily-sales` | List daily sales |
| POST | `/api/restaurants/{id}/daily-sales` | Add one day's sales |
| GET | `/api/restaurants/{id}/expenses` | List expenses |
| POST | `/api/restaurants/{id}/expenses` | Add an expense |
| DELETE | `/api/restaurants/{id}/expenses/{expenseId}` | Delete an expense |
| GET | `/api/restaurants/{id}/profit?period=MONTH&date=2026-12-22` | Profit for a `DAY`, `WEEK` or `MONTH` up to that date |

## Run the tests

With Docker running and `JAVA_HOME` set to Java 21, run this in the `backend` folder:

```powershell
.\mvnw.cmd test
```

The tests use their own temporary database.
