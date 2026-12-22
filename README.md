# ATM Management System (Java Swing)

A desktop ATM simulator built in Java with a Swing interface. It handles two roles, a customer and an admin, with real account data saved to disk between runs.

This was my object-oriented programming project: I wanted to build something that behaves like a real ATM instead of a console exercise, so every operation goes through a service layer, every money movement is recorded as a transaction object, and the GUI only talks to the service.

## Features

**Customer**
- Log in with an account number and a 4-digit PIN
- Balance inquiry with a printable receipt
- Cash withdrawal, checked against the account balance, the ATM's cash on hand and the ATM withdrawal limit
- Cash deposit
- Change PIN
- View transaction history

**Admin**
- Separate admin login
- Create, update and delete customer accounts
- Reset a customer PIN and activate or deactivate an account
- Refill the ATM's cash and set the withdrawal limit
- Search accounts and review all transactions

**Throughout**
- Three failed login attempts lock the account
- Every operation returns a receipt with a transaction ID, timestamp, amount, status and remaining balance
- All accounts and transactions are persisted to local files and reloaded on start

## Built with

- Java 11
- Swing for the interface
- File-based storage, no database

## How to run

```bash
javac -d out src/*.java
java -cp out Main
```

## Project structure

| File | Role |
| --- | --- |
| `Main.java` | Entry point, wires the ATM, storage and service together |
| `ATMGuiFrame.java` | The Swing interface, customer and admin screens |
| `ATMSystemService.java` | All business rules: authentication, withdrawal, deposit, admin operations |
| `ATM.java` | The machine itself: cash on hand, withdrawal limit, accounts, transactions |
| `Account.java` | One customer account: number, holder, PIN, balance, status |
| `Transaction.java` | Abstract base for a money movement |
| `DepositTransaction.java` | A deposit |
| `WithdrawalTransaction.java` | A withdrawal |
| `BalanceInquiryTransaction.java` | A balance inquiry |
| `ReceiptService.java` | Builds the receipt text for any transaction |
| `FileStorageService.java` | Saves and loads accounts and transactions |
| `OperationResult.java` | The outcome of an operation: success, message, receipt |

## What I would improve next

- Move the storage layer to SQLite or Postgres instead of flat files
- Hash the PINs instead of storing them as they are
- Split the GUI into smaller panels, one per operation
- Add unit tests for the service layer
