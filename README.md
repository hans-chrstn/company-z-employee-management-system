# Company Z — Employee Management System

[![Build and Test](https://github.com/hans-chrstn/company-z-employee-management-system/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/hans-chrstn/company-z-employee-management-system/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1)

CSc 3350 — Software Development, Fall 2026.

## Requirements

- Java 21 (JDK)
- MySQL 8.0 or 8.4
- Git

Maven handles the application dependencies.

## Run

Clone the repository, start MySQL and run from the repository root.

### Windows

```powershell
.\mvnw.cmd javafx:run
```

### Linux / macOS

```bash
./mvnw javafx:run
```

## First Launch

1. Enter your MySQL connection details.
2. Test the connection and continue.
3. Create the initial HR administrator account.
4. Sign in.

The application creates missing databases and tables and applies
supported schema migrations. Your MySQL account must have
the necessary permissions.

Optional demonstration data is available for empty databases.
Use the existing project database for the assignment data.

Connection settings are saved in `database.properties`.
Keep this file private.

HR administrators can create employee login accounts from
the Employees page.

## Tests

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux / macOS:

```bash
./mvnw clean verify
```

## Contributors

- Hans Estallo
- Kristian Napire
- Shermara McKie
- Akinjuwon Akinbami
- Salem Marye
