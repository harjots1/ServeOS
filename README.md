# ServeOS

A simple way for independent restaurants to see whether they made money.

ServeOS is in early development. It saves daily sales and expenses for each restaurant and calculates profit by day, week, month or year. See the [roadmap](ROADMAP.md) for what comes next.

> **Not ready for real data.** There is no login yet, so run it only on your own computer with made-up numbers.

## Progress

| Date | What was added |
|---|---|
| Dec 22, 2026 | Step 1: first running backend |
| Dec 22, 2026 | Step 2: daily sales and expenses saved in PostgreSQL, with 14 automated tests |
| Dec 22, 2026 | Step 3: real profit by day, week and month, with rent spread across its month. 25 automated tests |
| Dec 22, 2026 | Step 4, part 1: website Home screen showing profit in plain words. 9 website tests |
| Dec 22, 2026 | Step 4, part 2: Add sales and Add expense screens, monthly splitting and a duplicate warning. 19 website tests |
| Dec 22, 2026 | Step 4, part 3: list and remove expenses, and a note when sales are missing. 27 backend and 22 website tests |
| Dec 22, 2026 | Step 4, part 4: look back at any day, week, month or year, and remove a day of sales. 31 backend and 29 website tests |
| Dec 22, 2026 | Step 4, part 5: show where the money went, and name utilities, groceries and other costs. 34 backend and 33 website tests |

**The website so far: where the money went, a month with its expenses, a full year, Add sales, and the warning before adding an expense twice** (made-up numbers)

<p>
  <img src="docs/screenshots/step-4-categories.png" alt="November 2026 with profit and a bar for each expense category: staff, groceries, rent, utilities and other" width="270">
  <img src="docs/screenshots/step-4-expense-list.png" alt="Home screen showing this month, a note that sales are missing for 20 days, and a list of expenses with Remove buttons" width="270">
  <img src="docs/screenshots/step-4-year.png" alt="Year view of 2025 with sales, expenses and profit for all 12 months" width="270">
  <img src="docs/screenshots/step-4-add-sales.png" alt="Add sales screen with cash, card and delivery amounts and their total" width="270">
  <img src="docs/screenshots/step-4-duplicate-warning.png" alt="Add expense screen asking whether to add the same 180 dollar expense again" width="270">
</p>

**Step 3: profit for one day, calculated from saved sales and expenses** (made-up numbers)

![JSON response showing sales, expenses and profit for December 22](docs/screenshots/step-3-profit.png)

**Step 2: a saved day of sales, with the total worked out by ServeOS** (made-up numbers)

![JSON response showing cash, card and delivery sales with a total of 1460.50](docs/screenshots/step-2-daily-sales.png)

## Built with

- **Website:** React and Vite, tested with Vitest
- **Backend:** Java 21 and Spring Boot, tested with JUnit and Testcontainers
- **Database:** PostgreSQL in Docker, with Flyway for table changes

## How it works

```mermaid
flowchart LR
    Website --> Controller --> Service --> Repository --> PostgreSQL
```

- Every sale and expense belongs to one restaurant.
- Money uses `BigDecimal`, so cents are exact.
- Rent is shared across every day of its month, so one day can be compared with another.
- A day's sales can only be entered once.
- Bad data is checked in Java and again by the database.

## Run it on Windows

You need Java 21 (Eclipse Temurin), Node.js and Docker Desktop.

1. Copy `.env.example` to `.env` and choose a password.
2. Start Docker Desktop.
3. Run `start-backend.cmd` and leave it open.
4. In a second window, run `start-website.cmd`.
5. Open <http://localhost:5173>.

## API

| Method | Address | What it does |
|---|---|---|
| GET | `/api/restaurants/{id}/daily-sales` | List daily sales |
| POST | `/api/restaurants/{id}/daily-sales` | Add one day's sales |
| DELETE | `/api/restaurants/{id}/daily-sales/{salesId}` | Delete one day's sales |
| GET | `/api/restaurants/{id}/expenses` | List expenses |
| POST | `/api/restaurants/{id}/expenses` | Add an expense |
| DELETE | `/api/restaurants/{id}/expenses/{expenseId}` | Delete an expense |
| GET | `/api/restaurants/{id}/profit?period=MONTH&date=2026-12-22` | Profit for a `DAY`, `WEEK`, `MONTH` or `YEAR` up to that date |
| GET | `/api/restaurants/{id}/profit/months?date=2026-12-22` | Profit for each month of that year |

## Run the tests

With Docker running and `JAVA_HOME` set to Java 21, run this in the `backend` folder:

```powershell
.\mvnw.cmd test
```

The tests use their own temporary database.

For the website, run this in the `frontend` folder:

```powershell
npm test
```
