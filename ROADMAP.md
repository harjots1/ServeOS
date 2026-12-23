# ServeOS roadmap

Goal: show an independent restaurant owner whether they made money, with as little effort as possible.
First pilot: Akbar Restaurant.

## Core build

- [x] Step 1: First running backend (sample profit at `/api/profit`)
- [x] Step 2: Save daily sales and expenses in PostgreSQL, running in Docker
  - [x] Database tables, each row linked to one restaurant
  - [x] Add and list expenses
  - [x] Add and list daily sales
- [x] Step 3: Calculate daily, weekly and monthly profit, and delete mistaken expenses
- [ ] Step 4: Three simple screens in React
  - [x] Home
  - [ ] Add sales
  - [ ] Add expense, with a warning before adding the same one twice
- [ ] Step 5: Login, with owner and staff roles
- [ ] Step 6: Put it online and pilot it at Akbar

## Business Management (after the pilot, ordered by what Akbar asks for)

- [ ] Receipt uploads
- [ ] DoorDash and Uber Eats commission tracking
- [ ] Labor and food cost percentages
- [ ] Financial report exports
- [ ] Inventory management
- [ ] Employee scheduling

## ServeOS Secure

Needed before real restaurant data goes online (Steps 5 and 6):

- [ ] Secure password hashing
- [ ] Role-based access control
- [ ] Financial activity audit logs

Afterwards:

- [ ] Employee account provisioning and deprovisioning
- [ ] Multi-factor authentication
- [ ] Suspicious login detection
- [ ] Administrator security dashboard

## Project rules

- Money uses `BigDecimal`, never `double`.
- Passwords and database credentials never go into Git.
- Every feature has automated tests.
- Only made-up data until login works.

## Startup vision

ServeOS tells an owner what changed and what to do about it, in plain words. In order:

1. **Profit:** sales, expenses and clear profit. Free pilot at Akbar.
2. **AI insights:** explain changes, read receipts, flag unusual costs. Monthly subscription.
3. **AI marketing:** draft posts and offers for slow days. Higher-priced plan.
4. **ServeOS Secure:** MFA for everyone; advanced controls for multi-location restaurants.

Many restaurants share one ServeOS, but none may see another's data (multi-tenancy).
A payment company handles subscription cards, so ServeOS never stores them.
