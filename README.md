# ATM Management System (Java Swing)

A desktop ATM simulator written in Java for CS2312 Object-Oriented Programming at Effat University (Spring 2025, supervised by Dr. Fidaa Abed). It shows the core OOP ideas (inheritance, encapsulation and polymorphism) through a small banking app with a Swing GUI and file-based storage.

| Login | Account menu |
|---|---|
| ![Login](screenshots/login.png) | ![Account menu](screenshots/account_menu.png) |

## Features
- **Customer login** with user ID and PIN.
- **Balances** for a customer's checking and savings accounts.
- **Deposits and withdrawals**, with a check for enough funds.
- **Transaction history**, recorded with timestamps.
- **Admin panel:** admin login and creating new customers with accounts.
- **File storage:** users, accounts and transactions are saved as text files in `data/`.

## OOP design
- `Account` is an abstract base class; `CheckAccount` and `SavingsAccount` extend it.
- `User` holds a customer's accounts; `Admin` creates users and saves their data.
- `Transaction` records each deposit and withdrawal.
- `ATM` handles the logic and storage; `ATMGUI` is the Swing interface.

## How to run
Requires Java 11 or newer.
```bash
javac -d out $(find src -name "*.java")
java -cp out src.gui.ATMGUI
```
On Windows (PowerShell): `javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`, then the same `java` command.

On first run the app creates `data/` with a demo customer (user ID `1001`, PIN `1234`) and a demo admin (`admin` / `admin123`). These are sample values for testing only.

## Changes made for publishing
- **Bug fix:** `ATM.saveInitialData` saved the user ID in place of the PIN, so the demo customer couldn't log in after the app was restarted. It now saves the PIN.
- The class files were put into `src/classes` and `src/gui` to match their `package` lines.

## Known limitations
- PINs are stored as plain text in `data/user_credentials.txt`.
- After a restart, only the checking account is reloaded for the demo customer.
- The project report also describes account lockout, transfers and PIN reset. These are not in this version of the code.

## Project structure
```
src/classes/   Account, CheckAccount, SavingsAccount, User, Admin, Transaction
src/gui/       ATM (logic and file storage), ATMGUI (Swing interface, main)
screenshots/   screenshots from running the app
```

## Team
Saleh Alsayed, Omar Abdulkarim and Albaraa Mashaab.

Portfolio case study: https://baraa12345.github.io/#atm
