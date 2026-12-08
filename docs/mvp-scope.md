# MVP Scope

- **Project:** Financial Assistant
- **Status:** Approved for question 2; remaining questions pending
- **Last updated:** 2026-12-07
- **Related:** [Data Model](data-model.md), [ADR-001: Server-First Architecture](adr/ADR-001-server-first-architecture.md)

## 1. Purpose

This document defines which questions the application must answer in each stage of the project, and describes how each answer is calculated and verified. Question 2 is detailed as the reference model. The other questions will be detailed one at a time.

## 2. Classification of the Questions

| # | Question | Stage | Note |
|---|---|---|---|
| 1 | How much money do I have available now? | MVP (partial) | Balance comes from the statement. Consolidation of all accounts and wallets is a later step. |
| 2 | How much did I earn and spend this month? | MVP | Detailed in section 3. |
| 3 | Where am I spending the most? | MVP | Totals by category and by establishment. |
| 4 | How much can I spend until the end of the month without compromising my bills? | Version 1.1 | Depends on projections and on the definition of "available". |
| 5 | What are my bills for the next 30 days? | Version 1.1 | Statements show only the past, so upcoming bills are inferred from recurring transactions and installments. |
| 6 | How much am I managing to save per month? | MVP | Uses the income total, the spending total, and the investments block. |
| 7 | If I keep spending this way, how much will I have at the end of the month? | Version 1.1 | Projection based on history and on pending installments. |
| 8 | Which expenses increased compared to last month? | MVP | Comparison between two months by category. |
| 9 | How much do I need to save each month to reach a financial goal? | Simple goal (after MVP) | It is a calculation, it does not require AI. |
| 10 | How can I improve my financial situation? | App 2 | Intelligent assistant with AI. |

## 3. Question 2: How much did I earn and spend this month?

### 3.1. Data Needed

| Entity | Fields used |
|---|---|
| Transaction | Date, Value, Transfer Status, ID Category, ID Account |
| Category | Kind (Expense, Income, or Investment) |
| Account | ID User |

Path of the query: the Transaction is joined to the Account (to filter by user) and to the Category (to know the kind). The Transaction has no direct reference to the user.

### 3.2. Rules

- **Period:** calendar month, based on the date of the transaction.
- **User:** only transactions of accounts that belong to the requested user.
- **Expenses:** only transactions whose category has kind Expense. Payments to people count as expenses.
- **Income:** only transactions whose category has kind Income. "Received in general" counts as income.
- **Uncategorized:** follows the direction of the value (an outflow counts as expense, an inflow counts as income).
- **Excluded from totals:**
  - Internal transfers with confirmed status.
  - Transactions with a pending suggestion of internal transfer, until the user answers.
- **Investments:** shown in a separate block, outside the income and expense totals. The block shows the net amount of the period (applications and redemptions).
- **Installments:** counted by the value charged in the month (cash basis).
- **Result:** total income, total expenses, and the difference between them for the month.
- **Calculation:** totals are calculated on demand, they are not stored, so they cannot become outdated when a transaction is corrected.
- **Pending suggestions:** the app shows how many suggestions are still pending, so the user knows the totals do not include them yet.

### 3.3. Verifications

The two verifications check different things and must not be mixed.

**Verification 1: import check (against the statement)**

It proves that the statement was read correctly. Exclusions are not applied here.

- **Checking account:** the sum of all imported transactions of the period must equal the variation of the balance in the statement (final balance minus initial balance).
- **Credit card:** the sum of all imported lines of the bill (purchases, installments charged in the month, interest, fees, and refunds with negative sign) must equal the total of the bill.

If the values do not match, a line was misread or is missing.

**Verification 2: report check (against a hand-calculated test set)**

The report totals are never compared with the statement, because the report excludes internal transfers, investments, and pending suggestions, which the statement counts.

A small fictitious set of transactions is created, and the expected result is calculated by hand. The app must return exactly the expected values. The set must cover at least:

- A regular expense and a regular income.
- A payment to a person and a PIX received without a reason.
- A confirmed internal transfer pair (excluded).
- A pending internal transfer suggestion (excluded).
- An investment application (shown in the separate block).
- An uncategorized outflow and an uncategorized inflow.
- An installment charged in the month.
- A transaction of another user (must not appear).
- A transaction on the first and on the last day of the month (period boundaries).

## 4. Next Steps

- Create the fictitious test set and its hand-calculated result.
- Detail the other MVP questions (3, 6, and 8), one at a time.
