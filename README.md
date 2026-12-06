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
- Internet connection for the first build

Maven, JavaFX and JDBC dependencies are handled automatically.

## Setup

1. Clone the repository.
2. Ensure MySQL is running.
3. Copy `database.properties.example` to `database.properties`.
4. Enter your MySQL credentials:

```properties
db.user=your_username
db.password=your_password
```

Your MySQL user must have permission to create and modify the application database.

The application automatically creates missing tables and databases
and applies supported schema migrations.

Default database: `employeeData_dev` on `localhost:3306`.

## Run

### Windows

```powershell
.\mvnw.cmd javafx:run
```

### Linux / macOS

```bash
./mvnw javafx:run
```

## Build and Test

### Windows

```powershell
.\mvnw.cmd clean verify
```

### Linux / macOS

```bash
./mvnw clean verify
```

## Contributors

- Hans Estallo
- Kristian Napire
- Shermara McKie
- Akinjuwon Akinbami
- Salem Marye
