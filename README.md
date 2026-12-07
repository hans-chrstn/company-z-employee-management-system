# Company Z — Employee Management System

[![Build and Test](https://github.com/hans-chrstn/company-z-employee-management-system/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/hans-chrstn/company-z-employee-management-system/actions/workflows/build.yml)

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1)

CSc 3350 — Software Development, Fall 2026.

## Download

Download the appropriate application archive from GitHub Releases.

- Windows x64
- Linux x64
- macOS Apple Silicon
- macOS Intel

## Production

Requires a running MySQL 8.0 or 8.4 server.

1. Enter your MySQL connection details.
2. Test the database connection.
3. Continue to administrator registration if required.
4. Sign in.

The database account must have sufficient permissions for the selected setup operations.

Configuration is stored in the user's home directory under `.companyz/database.properties`.

## Offline Demo

### Demo Credentials

HR Administrator:

- Username: demo-hr
- Password: demo

General Employee:

- Username: demo-employee
- Password: demo

These accounts are for demo mode.

## Launch Locations

Windows:

- CompanyZ/CompanyZ.exe
- CompanyZ-Demo/CompanyZ-Demo.exe

Linux:

- CompanyZ/bin/CompanyZ
- CompanyZ-Demo/bin/CompanyZ-Demo

macOS:

- CompanyZ.app
- CompanyZ-Demo.app

## Development

Requirements:

- Java 21
- MySQL 8.0 or 8.4
- Git

### Windows

```powershell
.\mvnw.cmd javafx:run
```

### Linux and macOS

```bash
./mvnw javafx:run
```

### Development Demo Mode

Linux and macOS:

```bash
env JAVA_TOOL_OPTIONS="-Dcompanyz.demo=true" ./mvnw javafx:run
```

## Testing

Run unit tests:

```bash
./mvnw clean verify
```

Run unit and MySQL integration tests:

```bash
./mvnw clean verify -Pintegration
```

## Contributors

- Hans Estallo
- Kristian Napire
- Shermara McKie
- Akinjuwon Akinbami
- Salem Marye
