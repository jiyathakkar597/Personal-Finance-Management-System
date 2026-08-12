# Personal-Finance-Management-System

A menu-driven, multi-user Personal Finance Management System built in Java for **CSC 210: Data Structures & Algorithms** at Ahmedabad University.

## Overview

This project applies core data structures — HashMaps, custom Stacks, Trees, and Heaps — to a real-world problem: managing personal and shared group finances. Each user has a private account with their own transaction history, and the system supports Splitwise-style shared expense tracking across the group.

## Features

- **Add / View Income** — track income per user, stored in a private transaction history
- **Add Personal Expense** — categorize expenses using a hierarchical category tree (e.g. Food → Groceries)
- **View Personal Report** — full transaction history and current balance
- **Undo / Redo** — reverse or reapply the last transaction using a custom Stack (built on a linked list)
- **Top 3 Expenses** — surfaces the largest expenses per user using a Min-Heap (`PriorityQueue`)
- **Shared Expenses** — Splitwise-style group expense splitting, tracked via a `HashMap<String, Double>` ledger
- **Group Balances** — view net balances (owed / owed to) across the group
- **Add New User** — dynamically register new users into the system

## Data Structures Used

| Structure | Where it's used |
|---|---|
| HashMap | User registry (`Map<String, User>`) and group balance ledger (`Map<String, Double>`) |
| Custom Stack (linked list) | Per-user transaction history, undo/redo stacks |
| Tree | Hierarchical expense categories, navigated recursively |
| Min-Heap (`PriorityQueue`) | Top-3 largest expenses per user |

## Project Structure

\`\`\`
src/
├── Transaction.java       # Transaction node (linked list element)
├── TransactionStack.java  # Custom stack (undo/redo, top-expenses heap logic)
├── CategoryNode.java      # Expense category tree node
├── User.java              # Per-user account data
├── FinanceManager.java    # Core application logic / controller
└── FinanceSystem.java     # Main class, menu-driven CLI
\`\`\`

## Running the Project

```bash
cd src
javac *.java
java FinanceSystem
```

## Limitations

- Data is in-memory only; nothing persists after the program exits (no database or file storage)
- Console-based interface only, no GUI
- Shared expenses only support equal splitting
- Undo/redo is supported for personal transactions only, not group/shared expenses
