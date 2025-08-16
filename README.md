# FinanceTracker (JavaFX + SQLite)

A complete JavaFX desktop app to track expenses with persistence in SQLite.

## Requirements
- JDK 17 or newer (recommended 17 or 21)
- Gradle installed **or** open in IntelliJ IDEA (which will handle Gradle automatically)

## Run
```bash
# From the project root:
gradle run
# Or in IntelliJ IDEA: Open the folder and run MainApp
```

## Features
- Add, update, delete expenses
- Fields: Date, Description, Category, Amount
- Live total of visible (filtered) expenses
- Filter by text, category, and date range
- Export current view to CSV
- SQLite persistence (database file `financetracker.db` in the project root)

## Notes
- If you previously renamed `Expense` to `hello`, a compatibility `hello` class is included.
