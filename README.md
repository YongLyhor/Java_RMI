# 🔐 Secure Authentication System
### Java RMI + MySQL + AES Encryption

> A distributed authentication system built with Java RMI architecture, MySQL database, and AES-128 encryption for secure password storage.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Technologies Used](#technologies-used)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [How to Run](#how-to-run)
- [Usage Guide](#usage-guide)
- [Encryption Workflow](#encryption-workflow)
- [RMI Communication Flow](#rmi-communication-flow)
- [Database Schema](#database-schema)
- [Example Output](#example-output)
- [Troubleshooting](#troubleshooting)

---

## Overview

This project implements a **secure, distributed authentication system** using Java's Remote Method Invocation (RMI) framework. The client communicates with the server over a network as if calling local methods, while all passwords are protected using **AES-128 encryption** before being stored in a **MySQL database**.

This project was developed as part of:
> **Introduction to Parallel Computing** — Semester 2

---

## Features

| # | Feature | Description |
|---|---------|-------------|
| 1 | **Register** | Create a new account with encrypted password |
| 2 | **Login** | Authenticate and start a session |
| 3 | **Update Information** | Change email and phone number |
| 4 | **View Profile** | Display account details (password hidden) |
| 5 | **Change Password** | Verify old password and set new one |
| 6 | **Delete Account** | Permanently remove account from database |
| 7 | **Logout** | End the current session |

**Additional capabilities:**
- Multi-client support (multiple clients can connect simultaneously)
- Server-side session management
- Input validation on all operations
- AES/ECB/PKCS5Padding password encryption
- PreparedStatements to prevent SQL injection
- Clean layered architecture (MVC-like separation)

---

## System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      CLIENT SIDE                        │
│                                                         │
│   Client.java  →  RemoteInterface (stub/proxy)          │
│   Console Menu    method calls look local               │
└──────────────────────────┬──────────────────────────────┘
                           │  Java RMI (port 1099)
                           │  Network Communication
                           ▼
┌─────────────────────────────────────────────────────────┐
│                      SERVER SIDE                        │
│                                                         │
│   RMI Registry (1099)                                   │
│        └── AuthService (implements RemoteInterface)     │
│              ├── Session Management (HashSet)           │
│              ├── Input Validation                       │
│              ├── AESUtil  (encrypt / decrypt)           │
│              └── DatabaseConnection (JDBC → MySQL)      │
└─────────────────────────────────────────────────────────┘
                           │
                           │  JDBC (MySQL Connector/J)
                           ▼
┌─────────────────────────────────────────────────────────┐
│                    MySQL DATABASE                       │
│                                                         │
│   Database : auth_system                                │
│   Table    : users                                      │
│   Passwords: stored as AES-encrypted Base64 strings     │
└─────────────────────────────────────────────────────────┘
```

---

## Project Structure

```
RMI_Server/
│
├── src/
│   ├── client/
│   │   └── Client.java              ← Console menu + RMI client logic
│   │
│   ├── server/
│   │   ├── ServerMain.java          ← Entry point — run this to start server
│   │   ├── AuthServer.java          ← Creates RMI registry, binds service
│   │   └── DatabaseConnection.java  ← MySQL JDBC singleton connection
│   │
│   ├── service/
│   │   └── AuthService.java         ← All business logic (remote implementation)
│   │
│   ├── model/
│   │   └── User.java                ← Serializable user data object (DTO)
│   │
│   ├── encryption/
│   │   └── AESUtil.java             ← AES-128 encrypt / decrypt utility
│   │
│   ├── shared/
│   │   └── RemoteInterface.java     ← RMI contract (shared by client & server)
│   │
│   └── database/
│       └── schema.sql               ← MySQL table creation script
│
├── lib/
│   └── mysql-connector-j-*.jar      ← MySQL JDBC driver
│
├── bin/                             ← Compiled .class files (auto-generated)
│
└── .vscode/
    └── settings.json                ← VS Code Java project configuration
```

---

## Technologies Used

| Technology | Version | Purpose |
|---|---|---|
| Java SE | 21 LTS | Core programming language |
| Java RMI | Built-in | Client-server communication |
| MySQL | 8.x | Relational database |
| MySQL Connector/J | 9.7.0 | JDBC driver for Java-MySQL connection |
| AES Encryption | 128-bit ECB | Password security |
| JDBC | Built-in | Database query execution |

---

## Prerequisites

Before running this project, make sure you have:

- [x] **Java JDK 21** or higher — [Download](https://www.oracle.com/java/technologies/downloads/)
- [x] **MySQL Server 8.x** — [Download](https://dev.mysql.com/downloads/mysql/)
- [x] **MySQL Connector/J JAR** — placed in `/lib` folder — [Download](https://dev.mysql.com/downloads/connector/j/)
- [x] **VS Code** with **Extension Pack for Java** installed

---

## Setup & Installation

### 1. Clone / Open the Project
Open the `RMI_Server` folder in VS Code.

### 2. Set Up MySQL Database
Run the following in **MySQL Workbench** or MySQL CLI:

```sql
CREATE DATABASE IF NOT EXISTS auth_system;
USE auth_system;

CREATE TABLE users (
    id          INT           PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)   UNIQUE NOT NULL,
    password    VARCHAR(255)  NOT NULL,
    email       VARCHAR(100)  NOT NULL,
    phone       VARCHAR(20)   DEFAULT '',
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);
```

### 3. Configure Database Credentials
Open `src/server/DatabaseConnection.java` and update:

```java
private static final String URL     = "jdbc:mysql://localhost:3306/auth_system";
private static final String DB_USER = "root";
private static final String DB_PASS = "your_mysql_password";
```

### 4. Add MySQL JDBC Driver
Place `mysql-connector-j-*.jar` inside the `/lib` folder:
```
RMI_Server/
└── lib/
    └── mysql-connector-j-9.7.0.jar
```

---

## How to Run

> You need **two separate terminals** running at the same time.

### Option A — Using VS Code (Recommended)

| Step | Action |
|---|---|
| 1 | Open `src/server/ServerMain.java` → click **▷ Run Java** |
| 2 | Open `src/client/Client.java` → click **▷ Run Java** |

### Option B — Using Terminal (PowerShell)

**Terminal 1 — Compile & Start Server:**
```powershell
cd "D:\AMS_Semmester2_I4\Introduction to Parallel\RMI_Server"

# Compile all Java files
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter "*.java" src | ForEach-Object { $_.FullName })

# Run the server
java -cp "bin;lib/*" server.ServerMain
```

**Terminal 2 — Run Client:**
```powershell
cd "D:\AMS_Semmester2_I4\Introduction to Parallel\RMI_Server"
java -cp "bin;lib/*" client.Client
```

---

## Usage Guide

When the client starts, you will see this menu:

```
╔══════════════════════════════════════════╗
║     Secure Authentication System         ║
╠══════════════════════════════════════════╣
║  1. Register                             ║
║  2. Login                                ║
║  3. Update Information                   ║
║  4. View Profile                         ║
║  5. Change Password                      ║
║  6. Delete Account                       ║
║  7. Logout                               ║
║  0. Exit                                 ║
╚══════════════════════════════════════════╝
Choose option:
```

### Recommended flow for testing:
```
1 → Register a new account
2 → Login with that account
4 → View your profile
3 → Update your email/phone
5 → Change your password
7 → Logout
0 → Exit
```

---

## Encryption Workflow

```
Registration:
  User enters password "pass123"
        ↓
  AESUtil.encrypt("pass123")
        ↓
  Stored in DB: "xK9mP2qL8nR4sT6w==" (Base64-encoded AES)

Login:
  User enters password "pass123"
        ↓
  AESUtil.encrypt("pass123") → "xK9mP2qL8nR4sT6w=="
        ↓
  Compare with stored value → MATCH → Login success
```

**Algorithm details:**
- Cipher: `AES/ECB/PKCS5Padding`
- Key size: 128-bit (16 characters)
- Output format: Base64 encoded string
- Password is **never stored in plain text**

---

## RMI Communication Flow

```
Client                    RMI Registry             Server
  │                           │                      │
  │── lookup("AuthService") ──▶                      │
  │◀── returns stub ──────────│                      │
  │                           │                      │
  │── service.login(...) ─────────────────────────▶  │
  │          (travels over network via RMI)           │
  │                           │   executes logic      │
  │                           │   queries MySQL       │
  │◀── returns "SUCCESS: ..." ────────────────────── │
  │                           │                      │
```

---

## Database Schema

```sql
CREATE TABLE users (
    id          INT           PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)   UNIQUE NOT NULL,   -- login name
    password    VARCHAR(255)  NOT NULL,           -- AES encrypted
    email       VARCHAR(100)  NOT NULL,
    phone       VARCHAR(20)   DEFAULT '',
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);
```

---

## Example Output

**Server:**
```
╔══════════════════════════════════════════╗
║   Secure Authentication RMI Server       ║
╚══════════════════════════════════════════╝
[DB] Connected to MySQL database: auth_system
[Server] Server is RUNNING. Waiting for clients...
[Server] New user registered: john
[Server] User logged in: john
[Server] User logged out: john
```

**Client:**
```
─── Register New Account ───
Username   : john
Password   : pass123
Email      : john@email.com
Phone      : 0123456789

SUCCESS: Account created successfully! Welcome, john.

─── Your Profile ───────────────────────────
  ID        : 1
  Username  : john
  Email     : john@email.com
  Phone     : 0123456789
  Member Since : 2026-05-27 21:00:00
────────────────────────────────────────────
```

---

## Troubleshooting

| Error | Cause | Fix |
|---|---|---|
| `Connection refused` | Server not running | Start `ServerMain.java` first |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR missing | Add JAR to `/lib` folder |
| `Access denied for user 'root'` | Wrong DB password | Update `DatabaseConnection.java` |
| `Port 1099 already in use` | Previous server still running | Restart VS Code or kill the process |
| `Unknown database 'auth_system'` | DB not created | Run `schema.sql` in MySQL Workbench |
| `Table 'users' doesn't exist` | Table not created | Run the CREATE TABLE SQL |

---

## Author

**Course:** Introduction to Parallel Computing — Semester 2  
**Project:** Secure Authentication System using Java RMI, MySQL, and AES Encryption
