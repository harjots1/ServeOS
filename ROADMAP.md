# ServeOS roadmap

**Goal:** help independent restaurant owners understand their business without accounting or technical knowledge.

**First pilot:** Akbar Restaurant.

There are no dates. Each phase ends with something that works, and the next phase starts only when the "Done when" line is true.

## Done

- [x] First running backend
- [x] Daily sales and expenses saved in PostgreSQL, each row linked to one restaurant
- [x] Profit by day, week and month, with costs such as rent split across the month
- [x] Website Home screen

## Phase 1: Finish the everyday basics

- [x] Add sales and Add expense screens
- [x] Warning before adding the same expense twice
- [ ] Move the website from JavaScript to TypeScript
- [ ] Run all tests on GitHub after every push (GitHub Actions)
- [x] See and remove sales and expenses
- [ ] Correct an entry without removing it first
- [x] Show where the money went, by category
- [x] Name what was paid inside a category, such as Electricity, or type your own
- [ ] Employees with hourly, weekly, monthly or yearly pay, counted automatically (fictional people until Phase 2 is done)
- [x] Look back at any month or year
- [ ] Profit margin
- [ ] Polished design with light and dark mode
- [ ] Architecture document

**Done when:** a day's sales can be entered in under 30 seconds, and any mistake can be fixed on the website.

## Phase 2: ServeOS Secure, part 1

- [ ] Accounts with secure password hashing (Spring Security)
- [ ] Owner, manager and staff roles
- [ ] Every request checked: who is this, and do they belong to this restaurant?
- [ ] Add and remove staff access
- [ ] Audit log of every financial change

**Done when:** tests prove that one restaurant can't see or change another's data, and staff can't open owner-only pages.

## Phase 3: Go online and pilot

- [ ] Hosting with HTTPS, and the demo data removed
- [ ] Automatic backups, plus a practice restore
- [ ] Error monitoring
- [ ] MFA for owners
- [ ] Installable on phones (progressive web app)
- [ ] Second language, chosen with the pilot restaurant

**Done when:** the pilot restaurant uses it every week for a month without reminders. **Stop here and learn before building more.**

## Phase 4: Save owners time

- [ ] Recurring expenses
- [ ] Comparisons with earlier periods, trends and charts
- [ ] CSV export, then PDF
- [ ] Receipt photos
- [ ] Break-even calculator
- [ ] Weekly email summary (ServeOS Pulse)

## Phase 5: Delivery and Guard

- [ ] DoorDash and Uber Eats CSV imports
- [ ] Commission and fee tracking, and payout checks
- [ ] Suppliers and price history
- [ ] Alerts for price increases, missing payouts and unusual changes

## Phase 6: Paid product

Start only when several restaurants want to keep using ServeOS.

- [ ] Sign-up, free trial and subscription plans
- [ ] Stripe billing, so ServeOS never stores card numbers
- [ ] Session and device management, and suspicious login detection
- [ ] Administrator security dashboard
- [ ] Multiple locations

## Phase 7: ServeOS Insights

- [ ] Plain-language questions and explained recommendations
- [ ] Receipt reading (OCR) that sorts items such as chicken or rice, puts the rest under Other groceries, and is always confirmed by a person
- [ ] Sales forecasting, once there is enough history

The backend calculates every figure. AI only explains it and never invents a number.

## Later, if restaurants ask

- **ServeOS Menu:** recipe costs, dish profitability, price suggestions
- **ServeOS Operations:** inventory, low-stock alerts, scheduling, labor costs, checklists
- **Marketing:** draft posts and offers for slow days
- Cash flow tracking, mobile notifications and official delivery integrations
- English, Punjabi, Hindi, Spanish and Urdu (Urdu reads right to left)

## Project rules

- One application, split into clear modules (a modular monolith).
- Every business record belongs to a restaurant.
- Money uses `BigDecimal` in the backend, never `double`.
- Passwords and credentials never go into Git.
- Inputs are validated, and every feature has automated tests.
- Only fictional data during development and in screenshots.
- Large, clear text and plain words, usable on a phone and with a screen reader.
