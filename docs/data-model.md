# Data Model

- **Project:** Financial Assistant
- **Status:** Draft
- **Last updated:** 2026-12-06
- **Related:** [ADR-001: Server-First Architecture](adr/ADR-001-server-first-architecture.md)

## 1. Overview

The model follows one chain of ownership:

**User → Account → Transaction → Category**

- A user has many accounts.
- An account has many transactions.
- Each transaction belongs to one account and has one category.

A transaction does not point directly to a user. Ownership is always resolved through the account, which keeps the rule "each user accesses only their own data" in a single path.

## 2. Entities

### 2.1. User

| Field | Description |
|---|---|
| ID User | Identifier of the user in our system. |
| Email | Used to log in. |
| Password (hash) | Never stored in plain text; stored only as a salted hash. |
| Creation date | Date the account was created. |
| Majority confirmation | Confirms that the user is 18 or older. The date of birth is not stored. |

Data minimization (ADR-001): name, date of birth, and phone number are intentionally not stored.

### 2.2. Account

An account represents one source of statements of a user, such as a Nubank checking account or a Nubank credit card.

| Field | Description |
|---|---|
| ID Account | Identifier of the account in our system. |
| ID Bank | Identifies the bank. A user can have more than one account, in more than one bank. |
| Type | Checking account or credit card. |
| ID User | Owner of the account. |

### 2.3. Transaction

| Field | Description |
|---|---|
| ID Transaction | Our own identifier for the transaction. |
| ID Account | Account the transaction belongs to. |
| ID Bank Transaction | Identifier of the transaction inside the bank (for example, the `FITID` in OFX files). |
| ID Category | Category of the transaction. |
| Date | Date of the transaction. |
| Value | Amount of the transaction. |
| Description | Description of the transaction. For person-to-person transfers, only a reduced description is stored (see section 3). |
| Type | Type of the transaction (for example: purchase, PIX sent, PIX received, credit card bill payment). |
| Paired Transaction ID | Filled only when the transaction is part of an internal transfer pair (see section 4). |
| Transfer Status | Not a transfer, pending confirmation, or confirmed (see section 4). |
| Installment Number | Number of the installment (for example, 3 in "3 of 12"). Empty when the purchase is not installment-based. |
| Installment Total | Total number of installments (for example, 12 in "3 of 12"). Empty when the purchase is not installment-based. |

**Monetary values:** the `Value` field is stored as an exact decimal, using `BigDecimal` in Java and `NUMERIC` in PostgreSQL. Floating-point types (`float` and `double`) are not used, because they cannot represent some decimal values exactly and the errors accumulate when summing many transactions. Integer cents were considered as an alternative, but exact decimals were chosen because they fit the Java + PostgreSQL stack, keep values readable directly in the database, and make debugging easier. Division and percentage calculations must explicitly define the rounding mode.

**Installments:** each installment is stored as its own transaction, with the value charged in that statement (cash basis: spending is counted in the month it is charged, not on the date of the purchase). The installment number and total are also stored. This information is kept because it is needed to project future commitments (upcoming bills and end-of-month projections), and it cannot be recovered later, since original statement files are discarded after processing (ADR-001).

**Duplicate rule:** the combination of **ID Account + ID Bank Transaction** must be unique. Importing the same statement twice, or the same transaction in different formats (CSV and OFX), must not create duplicates.

### 2.4. Category

| Field | Description |
|---|---|
| ID Category | Identifier of the category. |
| Name | Name of the category. |
| Kind | Behavior of the category: Expense, Income, or Investment. Defines where the amounts of this category are counted. |

Decisions:

- Categories are the **same for all users**. The user chooses from the list and cannot create new ones in the MVP. If custom categories are allowed in the future, the entity will receive an owner field.
- Transactions that cannot be identified receive a neutral category ("Uncategorized"), so every transaction has a category and totals remain consistent.
- The user can correct a category manually.
- To categorize, the app uses the category provided by the bank when it exists (translated to our own list) and, when it does not, recognizes the normalized description by keywords.

 **Initial categories:**

- **Expense:** Supermarket, Restaurants, Delivery, Household bills (rent, electricity, water, and similar), Vehicle, Ride apps (Uber/99), Health, Entertainment, Subscriptions, Credit card interest, Payments to people.
- **Income:** Salary, Received in general (PIX received without an identifiable reason), Yields.
- **Investment:** Investments.
- **Neutral:** Uncategorized. Its behavior follows the direction of the value: an outflow counts as expense and an inflow counts as income.

**Totals:**

- The spending total includes only categories of kind Expense.
- The income total includes only categories of kind Income.
- Investments are shown in a separate block, outside the income and expense totals. Applications and redemptions both go to the Investments category, and the block shows the net amount for the period.
- Internal transfers are not categories: they are handled by the transfer status (section 4) and stay out of all totals.

**Assumption for the MVP:** a redemption is treated entirely as the return of the user's own money, because statements may show only the total redeemed. The "Yields" category is used only when the statement shows the yield as its own line. This must be validated with real statements that contain redemptions.

## 3. Person-to-Person Transfers and Establishments

- For transfers between people (such as PIX), only a reduced description is stored, for example "PIX sent" or "PIX received". Names, identification numbers, and bank data of the other party are not stored.
- For purchases at establishments, the establishment name is kept, because it is needed to analyze where the user's money is being spent.

See ADR-001, section 6.

## 4. Internal Transfers

An internal transfer is a movement of money between two accounts of the **same user**. It is neither income nor expense, so it must not be counted in spending or income totals. Each movement appears in two statements (one record on each side), and both records are kept, because each one belongs to its own statement and balance.

### 4.1. Conditions for a Pair

Two transactions can form an internal transfer pair when all conditions are met:

- They belong to **different accounts of the same user**.
- The values are **equal with opposite signs** (one outflow and one inflow).
- The types are **compatible**: for example, "PIX sent" with "PIX received", or "credit card bill payment" with "payment received".
- The dates are **close**, within a tolerance that depends on the type of transfer:
  - **PIX and other transfers:** up to **1 day** of difference. PIX is settled instantly, but the dates in the two statements can differ because of scheduled PIX, transactions close to midnight, or time zone conversions.
  - **Credit card bill payments:** up to **4 days** of difference. A bill paid directly from the account is settled instantly, but a bill paid by boleto can take until the next business day, which can mean up to 3 days over a weekend and up to 4 days when there is a holiday.

Example: PIX sent of R$ 50 on 03/12/2026 and PIX received of R$ 50 on 03/12/2026 can form a pair.
Example: credit card bill payment of R$ 2,000 on 04/12/2026 and payment received of R$ 2,000 on 04/12/2026 can form a pair.

### 4.2. Decision Levels

Meeting the conditions is not always enough. Two unrelated PIX transactions of the same value on the same day could be wrongly paired. Therefore:

- **Credit card bill payments** are distinctive, so the app marks the pair automatically (status: confirmed).
- **PIX and other transfers** are only **suggested** by the app. The user confirms or rejects the suggestion (status: pending confirmation, then confirmed or not a transfer).
- When there are several candidates, or no candidate with a compatible type, the app does not decide on its own: it asks the user.

### 4.3. Effect on Totals

- Confirmed pairs are **excluded** from income and expense totals.
- Transactions with a **pending** suggestion are also **excluded** from the totals until the user answers.
- Only transactions that are certain enter the totals.
- The app should show the user how many suggestions are still pending, so the user knows the totals do not yet include them.
- If the user rejects the suggestion, the transactions return to the normal flow and count as regular income or expense.

## 5. Open Points

- Mapping from each bank's categories to ours.
- Validate, with real statements, whether redemptions and yields appear as separate lines.
