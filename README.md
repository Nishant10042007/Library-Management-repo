# Library Management System — Java Console App

## Overview
This Library Management System is a comprehensive, feature-rich Java console application developed to streamline everyday library tasks. It supports complex operations such as tracking book inventory, managing library members, processing strict issue/return transaction logic (with automated fine processing), and handling role-based access control leveraging an in-memory Authentication Service.

The project relies entirely on **Core Java** principles and utilizes standard Java File I/O Serialization to preserve robust runtime data between sessions.

---

## File Structure & Responsibilities

The codebase follows a modular Object-Oriented structure. Below is an exhaustive breakdown of the purpose and behavior of every core logic class included under `src/`:

### 1. `Main.java` (Application Core)
- **Role:** Handles the interactive Command-Line Interface (CLI), presentation logic, menus, and flow control.
- **Work Flow:** Prompts the user with `Scanner`, parses numeric navigation queries, authenticates users securely, and maps menu inputs (using Java 14+ `switch` expressions) cleanly into the underlying `LibraryService.java` or `AuthService.java` handlers.

### 2. `LibraryService.java` (Business Logic)
- **Role:** Executes the actual rules of the application (adding books, issuing books, updating records).
- **Work Flow:** Contains specialized List collections (e.g. `List<Book>`, `List<Member>`, `List<Transaction>`). Ensures robust validations, such as rejecting book deletes if active issues exist or verifying library copies before authorizing a strict 14-day token dispatch.

### 3. `FileHandler.java` (Data Persistence)
- **Role:** Connects pure object-data with Java `.dat` files via Object Serialization.
- **Work Flow:** When the application stops (or upon manual instruction `12. Save Data`), it writes lists of complex arrays into `data/books.dat`, `data/members.dat`. On startup, handles the instantiation phase to reload previous data configurations silently.

### 4. `AuthService.java` (Authentication Manager)
- **Role:** Dedicated dynamic in-memory registry controlling who can use the system.
- **Work Flow:** Instantiated natively with one default Admin object. Handles runtime Student registration checks, parses login string comparisons cleanly (with collision handlers avoiding duplicate usernames).

### 5. `Role.java` (Authorization Enumerable)
- **Role:** Centralized control vocabulary using Java Enum constructs.
- **Work Flow:** Holds static values `ADMIN` and `STUDENT`. This structure governs the presentation tier logic to cleanly drop options unavailable to standard students from the `Main.java` console UI.

### 6. `User.java` (User Model)
- **Role:** Blueprint representing standard application consumers.
- **Work Flow:** Contains structural attributes for `username`, `password`, and `Role`. Required structurally as a payload by `AuthService` mappings.

### 7. `Book.java` (Book Model)
- **Role:** Entity representing available inventory tracking modules.
- **Work Flow:** Controls auto-assigned serialization IDs (like `BK0001`), the title, author references, tracked `genre`, and manages real copies versus "available/issued" counts natively.

### 8. `Member.java` (Member Ledger Model)
- **Role:** Entity encapsulating verified individuals authorized to claim resources.
- **Work Flow:** Distinct from general Application user objects! Triggers auto-ID mapping (`MB0001`), stores emails, phone numbers, and active timestamps. 

### 9. `Transaction.java` (Transaction History Model)
- **Role:** Blueprint representing a physical exchange of a book linked via IDs.
- **Work Flow:** The core of the accounting structure natively logging issue dates vs strictly enforced `plus 14 days` return timelines. Contains mathematical algorithms to automatically resolve exact `Rs. 2.00` per-day fine triggers if limits are exceeded.

---

## Technical Specifications

### Technologies Utilized
- **Platform Development Kit:** Java SE 11+
- **File Systems:** Hard disk Java Object Serialization (`.dat`) / Temporary runtime array iterations (Authentication caching)
- **Storage Strategy:** The `data/` directory auto-constructs and creates flatfiles on instantiation to guard against non-existent paths.

### Active Features Map
1. **Dynamic Administrative Logins** restricts UI features instantly.
2. **Book Inventory Handling** with creation limits, availability offsets, searches and destructive filters. 
3. **Transaction Binding** cleanly merges Book and Member abstractions while independently computing localized late-fee metrics seamlessly on `Return Book`.
4. **Data Persistency Hooks** that run reliably regardless of soft closures explicitly retaining progress thresholds organically.

---

## Example Usage Pipeline

```bash
# Example Compile (Requires Java Env):
javac -d bin src/*.java

# Example Run Execution:
java -cp bin Main
```

**Step 1:** Log in utilizing `admin` & `admin123`.
**Step 2:** Press `1` to bootstrap new Book records into DB (Requires Title/Author/Quantity).
**Step 3:** Press `6` to log new physical entity Member records (Used to issue actual books payload assignments later).
**Step 4:** Press `13` to Register a new `User` Student account allowing GUI access control functionality logic.
**Step 5:** Press `99` to `Logout` safely cleanly retaining session parameters. 
**Step 6:** Log into new designated `Student` user configuration observing tightly controlled UI constraints!
**Step 7:** Choose purely `Student` functions (Searching catalogs functionally, or resolving fines).
**Step 8:** `Option 0` physically executes hard data serialization mapping memory caches seamlessly down to physical `.dat` architectures securely, dropping console interface completely.
