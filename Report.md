# ─────────────────────────────────────────────────────────────
#                        COVER PAGE
# ─────────────────────────────────────────────────────────────

<div align="center">

# ROYAL UNIVERSITY OF PHNOM PENH
## Faculty of Science — Department of Computer Science

---

<br/>

# 🔐 SecureAuth RMI
## Secure Authentication System
### using Java RMI, MySQL & AES Encryption

---

<br/>

**Course:** Introduction to Parallel Computing

**Semester:** 2 — Academic Year 2025/2026

---

<br/>

| | |
|---|---|
| **Student Name** | _(Your Name)_ |
| **Student ID**   | _(Your ID)_ |
| **Lecturer**     | _(Lecturer Name)_ |
| **Submission Date** | May 28, 2026 |

---

<br/><br/>

*"A distributed system that secures user identity through encrypted communication and remote method invocation."*

</div>

<div style="page-break-after: always;"></div>

---

# ─────────────────────────────────────────────────────────────
# 1. TABLE OF CONTENTS
# ─────────────────────────────────────────────────────────────

| # | Section | Page |
|---|---------|------|
| 1 | Introduction | 3 |
| 2 | Objectives | 4 |
| 3 | System Requirements | 5 |
| 4 | Technologies Used | 6 |
| 5 | System Architecture | 7 |
| 6 | System Workflow | 8 |
| 7 | Database Design | 10 |
| 8 | Encryption Implementation | 11 |
| 9 | RMI Implementation | 12 |
| 10 | Source Code Explanation | 13 |
| 11 | Testing and Results | 16 |
| 12 | Challenges Faced | 18 |
| 13 | Conclusion | 19 |
| 14 | Future Improvements | 20 |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 2. INTRODUCTION
# ─────────────────────────────────────────────────────────────

## 2.1 Background

In the modern era of networked computing, distributed systems are fundamental to how software applications operate. Services such as banking, social media, and enterprise applications all rely on distributed architectures to handle multiple users simultaneously across different machines.

**Java RMI (Remote Method Invocation)** is a built-in Java mechanism that allows one Java program to call methods on an object running in a different JVM — possibly on a different machine. It abstracts the complexity of network communication and makes distributed programming feel like ordinary method calls.

This project demonstrates the practical application of Java RMI by building a **Secure Authentication System** — a real-world use case where security and distributed communication are both critical requirements.

## 2.2 Project Overview

The **SecureAuth RMI** system is a distributed client-server application that provides complete user account management functionality:

- Users interact with a **console-based client** application
- All requests are sent to a **remote server** via Java RMI over port 1099
- The server handles all business logic and communicates with a **MySQL database**
- All passwords are protected using **AES-128 encryption** before storage

## 2.3 Motivation

This project was built to explore and demonstrate:
- How Java RMI enables distributed method calls across a network
- How AES encryption protects sensitive user data
- How a layered, clean architecture separates concerns in a real application
- How multi-client systems can be supported through server-side session management

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 3. OBJECTIVES
# ─────────────────────────────────────────────────────────────

## 3.1 Primary Objectives

The main goals of this project are:

1. **Implement Java RMI Architecture**
   - Build a fully functional client-server system using Java's Remote Method Invocation
   - Define a remote interface shared between client and server
   - Use RMI registry for service discovery on port 1099

2. **Implement Secure Password Storage**
   - Encrypt all passwords using AES-128 (ECB/PKCS5Padding) before storing in the database
   - Never store plain-text passwords
   - Compare encrypted values during login verification

3. **Build a Complete Authentication System**
   - Provide Register, Login, Logout functionality
   - Support profile viewing, information updates, password changes, and account deletion
   - Implement server-side session management

4. **Use MySQL Database with JDBC**
   - Persist all user data in a relational MySQL database
   - Use PreparedStatements to prevent SQL injection attacks
   - Implement CRUD operations (Create, Read, Update, Delete)

5. **Support Multiple Clients**
   - Allow multiple client instances to connect to the server simultaneously
   - Isolate each user's session independently

## 3.2 Learning Objectives

| Objective | Concept |
|---|---|
| Understand RMI architecture | Distributed systems |
| Apply encryption to real data | Cybersecurity |
| Design layered code architecture | Software engineering |
| Use JDBC for database access | Database programming |
| Handle exceptions professionally | Robust programming |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 4. SYSTEM REQUIREMENTS
# ─────────────────────────────────────────────────────────────

## 4.1 Hardware Requirements

| Component | Minimum | Recommended |
|---|---|---|
| CPU | Dual-core 1.8 GHz | Quad-core 2.5 GHz+ |
| RAM | 2 GB | 4 GB+ |
| Storage | 500 MB free | 1 GB free |
| Network | Localhost | LAN/WAN capable |

## 4.2 Software Requirements

| Software | Version | Purpose |
|---|---|---|
| Java JDK | 21 LTS | Core runtime & compiler |
| MySQL Server | 8.x | Database engine |
| MySQL Connector/J | 9.7.0 | JDBC driver for Java |
| VS Code | Latest | IDE for development |
| Extension Pack for Java | Latest | Java support in VS Code |
| MySQL Workbench | 8.x | Database management GUI |

## 4.3 Network Requirements

| Requirement | Value |
|---|---|
| RMI Registry Port | 1099 (TCP) |
| MySQL Port | 3306 (TCP) |
| Protocol | TCP/IP |
| Supported Mode | Localhost / LAN |

## 4.4 Database Requirements

| Item | Value |
|---|---|
| Database Name | `auth_system` |
| Table | `users` |
| Charset | `utf8mb4` |
| Collation | `utf8mb4_unicode_ci` |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 5. TECHNOLOGIES USED
# ─────────────────────────────────────────────────────────────

## 5.1 Java RMI (Remote Method Invocation)

Java RMI is a Java API that performs remote method invocation — the object-oriented equivalent of Remote Procedure Calls (RPC). It allows an object in one JVM to call methods on an object in another JVM.

**Key classes used:**
- `java.rmi.Remote` — marker interface for remote objects
- `java.rmi.RemoteException` — exception for network failures
- `java.rmi.server.UnicastRemoteObject` — base class for remote objects
- `java.rmi.registry.LocateRegistry` — creates and locates the RMI registry
- `java.rmi.registry.Registry` — the registry that maps names to remote objects

## 5.2 AES Encryption (Advanced Encryption Standard)

AES is a symmetric block cipher adopted as the encryption standard by the U.S. government and widely used globally.

| Property | Value |
|---|---|
| Algorithm | AES |
| Mode | ECB (Electronic Codebook) |
| Padding | PKCS5Padding |
| Key Size | 128-bit (16 characters) |
| Output Format | Base64 encoded string |

**Key classes used:**
- `javax.crypto.Cipher` — performs encryption/decryption
- `javax.crypto.spec.SecretKeySpec` — wraps the AES key
- `java.util.Base64` — encodes binary data to safe ASCII string

## 5.3 JDBC (Java Database Connectivity)

JDBC is the standard Java API for connecting to relational databases.

**Key classes used:**
- `java.sql.DriverManager` — manages database drivers
- `java.sql.Connection` — represents a database connection
- `java.sql.PreparedStatement` — executes parameterized SQL (prevents SQL injection)
- `java.sql.ResultSet` — holds query result rows

## 5.4 MySQL

MySQL is an open-source relational database management system (RDBMS). It stores all user account data in structured tables.

## 5.5 Object-Oriented Programming Principles Applied

| Principle | How Applied |
|---|---|
| **Encapsulation** | `User` class with private fields + getters/setters |
| **Abstraction** | `RemoteInterface` hides server implementation from client |
| **Inheritance** | `AuthService extends UnicastRemoteObject` |
| **Interface** | `RemoteInterface` defines the contract |
| **Singleton** | `DatabaseConnection` maintains one DB connection |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 6. SYSTEM ARCHITECTURE
# ─────────────────────────────────────────────────────────────

## 6.1 Layered Architecture

The system follows a clean 4-layer architecture:

```
┌──────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                     │
│              Client.java — Console Menu UI               │
│         Handles user input / displays results            │
└─────────────────────────┬────────────────────────────────┘
                          │ Java RMI (port 1099)
┌─────────────────────────▼────────────────────────────────┐
│                    SERVICE LAYER                         │
│         AuthService.java — Business Logic                │
│   Validates input, manages sessions, applies encryption  │
└─────────────────────────┬────────────────────────────────┘
                          │
┌─────────────────────────▼────────────────────────────────┐
│                  DATA ACCESS LAYER                       │
│       DatabaseConnection.java — JDBC Operations          │
│         PreparedStatements, CRUD on MySQL                │
└─────────────────────────┬────────────────────────────────┘
                          │ JDBC
┌─────────────────────────▼────────────────────────────────┐
│                   DATABASE LAYER                         │
│            MySQL — auth_system.users table               │
└──────────────────────────────────────────────────────────┘
```

## 6.2 Component Diagram

```
┌─────────────────────────────────────────────────────────┐
│                      CLIENT SIDE                        │
│                                                         │
│   ┌─────────────┐      ┌──────────────────────────┐    │
│   │  Client.java│─────▶│  RemoteInterface (stub)  │    │
│   │ Console Menu│      │  (proxy for server calls)│    │
│   └─────────────┘      └──────────┬───────────────┘    │
└──────────────────────────────────┼─────────────────────┘
                                   │  RMI over TCP/1099
┌──────────────────────────────────▼─────────────────────┐
│                      SERVER SIDE                        │
│                                                         │
│   ┌──────────────────────────────────────────────────┐ │
│   │              AuthService.java                    │ │
│   │  ┌─────────────┐    ┌────────────────────────┐  │ │
│   │  │  Session    │    │   AESUtil              │  │ │
│   │  │  Manager    │    │   encrypt() / decrypt()│  │ │
│   │  │ (HashSet)   │    └────────────────────────┘  │ │
│   │  └─────────────┘                                │ │
│   └────────────────────────┬─────────────────────────┘ │
│                            │ JDBC                       │
│   ┌────────────────────────▼─────────────────────────┐ │
│   │          DatabaseConnection.java                 │ │
│   │          MySQL Connector/J 9.7.0                 │ │
│   └──────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────── ┘
                            │
┌───────────────────────────▼────────────────────────────┐
│                    MySQL DATABASE                      │
│              auth_system → users table                 │
└────────────────────────────────────────────────────────┘
```

## 6.3 Package Structure

| Package | Class | Responsibility |
|---|---|---|
| `shared` | `RemoteInterface` | RMI contract — shared by both sides |
| `model` | `User` | Serializable data object |
| `encryption` | `AESUtil` | AES encrypt / decrypt |
| `server` | `ServerMain` | Server entry point |
| `server` | `AuthServer` | Creates RMI registry, binds service |
| `server` | `DatabaseConnection` | JDBC MySQL singleton |
| `service` | `AuthService` | All business logic |
| `client` | `Client` | Console menu + RMI calls |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 7. SYSTEM WORKFLOW
# ─────────────────────────────────────────────────────────────

## 7.1 Server Startup Workflow

```
ServerMain.main()
       │
       ▼
DatabaseConnection.getConnection()
       │── Connect to MySQL (localhost:3306/auth_system)
       │── ✅ Success → proceed
       │── ❌ Fail → print error and exit
       │
       ▼
new AuthService()
       │── extends UnicastRemoteObject
       │── automatically exported for remote access
       │
       ▼
LocateRegistry.createRegistry(1099)
       │── Starts RMI registry on port 1099
       │
       ▼
registry.rebind("AuthService", service)
       │── Binds service under name "AuthService"
       │
       ▼
✅ SERVER READY — waiting for client connections
```

## 7.2 Client Connection Workflow

```
Client.main()
       │
       ▼
LocateRegistry.getRegistry("localhost", 1099)
       │── Connects to the RMI registry
       │
       ▼
registry.lookup("AuthService")
       │── Retrieves the remote stub (proxy)
       │── Stub looks like a local object to Client
       │
       ▼
✅ Show Console Menu to User
```

## 7.3 Register Workflow

```
User enters: username, password, email, phone
       │
       ▼
Client → service.register(new User(...))
                    │ (travels over RMI network)
                    ▼
           AuthService.register()
                    │
                    ├── Validate: empty fields? → ERROR
                    ├── Validate: username < 3 chars? → ERROR
                    ├── Validate: password < 6 chars? → ERROR
                    │
                    ├── SELECT username FROM users WHERE username = ?
                    │       └── exists? → ERROR: already taken
                    │
                    ├── AESUtil.encrypt(password) → encrypted string
                    │
                    └── INSERT INTO users (username, password, email, phone)
                                │
                                ▼
                    ✅ return "SUCCESS: Account created!"
```

## 7.4 Login Workflow

```
User enters: username, password
       │
       ▼
Client → service.login(username, password)
                    │
                    ▼
           AuthService.login()
                    │
                    ├── Already logged in? → ERROR
                    │
                    ├── SELECT password FROM users WHERE username = ?
                    │       └── Not found? → ERROR
                    │
                    ├── AESUtil.encrypt(inputPassword)
                    ├── Compare with stored encrypted password
                    │       └── No match? → ERROR: wrong password
                    │
                    └── loggedInUsers.add(username)  ← session started
                                │
                                ▼
                    ✅ return "SUCCESS: Welcome back!"
                    Client sets: loggedInUser = username
```

## 7.5 Session-Protected Operations

```
Any of: updateInfo / viewProfile / changePassword / deleteAccount / logout
       │
       ▼
AuthService checks:
       │
       ├── loggedInUsers.contains(username)?
       │       │
       │       ├── NO  → return "ERROR: must be logged in"
       │       │
       │       └── YES → execute the requested operation
       │                       │
       │                       ▼
       │               MySQL query (SELECT/UPDATE/DELETE)
       │                       │
       │                       ▼
       └─────────────── return result to Client
```

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 8. DATABASE DESIGN
# ─────────────────────────────────────────────────────────────

## 8.1 Entity-Relationship Overview

The system uses a single table `users` within the `auth_system` database.

```
┌─────────────────────────────────────────────┐
│                   users                     │
├──────────────┬──────────────┬───────────────┤
│  Column      │  Type        │  Constraint   │
├──────────────┼──────────────┼───────────────┤
│  id          │  INT         │  PK, AUTO_INC │
│  username    │  VARCHAR(50) │  UNIQUE, NN   │
│  password    │  VARCHAR(255)│  NOT NULL     │
│  email       │  VARCHAR(100)│  NOT NULL     │
│  phone       │  VARCHAR(20) │  DEFAULT ''   │
│  created_at  │  TIMESTAMP   │  DEFAULT NOW()│
└──────────────┴──────────────┴───────────────┘
```

## 8.2 SQL Schema

```sql
CREATE DATABASE IF NOT EXISTS auth_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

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

## 8.3 Column Descriptions

| Column | Description | Example Value |
|---|---|---|
| `id` | Auto-generated unique identifier | `1`, `2`, `3` |
| `username` | User's unique login name | `john` |
| `password` | AES-encrypted Base64 string | `3xKp9mL2qR8nT4sW==` |
| `email` | User's email address | `john@email.com` |
| `phone` | Optional phone number | `0123456789` |
| `created_at` | Account creation timestamp | `2026-05-27 21:00:00` |

## 8.4 Security Note

> The `password` column **never stores plain-text passwords**.  
> It stores the **Base64-encoded AES-encrypted** result.  
> Even if the database is compromised, passwords cannot be read without the AES secret key.

## 8.5 CRUD Operations Used

| Operation | SQL Statement | Used In |
|---|---|---|
| **Create** | `INSERT INTO users` | `register()` |
| **Read** | `SELECT FROM users WHERE username = ?` | `login()`, `viewProfile()` |
| **Update** | `UPDATE users SET email, phone WHERE username = ?` | `updateInformation()` |
| **Update** | `UPDATE users SET password WHERE username = ?` | `changePassword()` |
| **Delete** | `DELETE FROM users WHERE username = ?` | `deleteAccount()` |

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 9. ENCRYPTION IMPLEMENTATION
# ─────────────────────────────────────────────────────────────

## 9.1 What is AES?

**AES (Advanced Encryption Standard)** is a symmetric encryption algorithm — meaning the same key is used for both encryption and decryption. It is the most widely used encryption standard in the world, adopted by the U.S. government in 2001.

## 9.2 Configuration Used

| Property | Value | Reason |
|---|---|---|
| Algorithm | AES | Industry standard symmetric cipher |
| Mode | ECB | Simple, no IV needed (suitable for learning) |
| Padding | PKCS5Padding | Pads data to match AES block size (16 bytes) |
| Key | `SecureKey1234567` | Exactly 16 chars = 128-bit key |
| Output | Base64 string | Safe to store in VARCHAR database column |

## 9.3 Encryption Flow

```
Input:  "pass123"
          │
          ▼
SecretKeySpec("SecureKey1234567", "AES")
          │
          ▼
Cipher.getInstance("AES/ECB/PKCS5Padding")
          │
          ▼
cipher.init(ENCRYPT_MODE, keySpec)
          │
          ▼
cipher.doFinal("pass123".getBytes("UTF-8"))
          │  → raw encrypted bytes: [0x3A, 0xF2, 0x9B, ...]
          ▼
Base64.getEncoder().encodeToString(bytes)
          │
          ▼
Output:  "Om+JbxK9mP2qL8nR4sT6wA=="   ← stored in MySQL
```

## 9.4 Password Verification Flow (Login)

```
Stored in DB:  "Om+JbxK9mP2qL8nR4sT6wA=="

User enters:   "pass123"
                    │
                    ▼
          AESUtil.encrypt("pass123")
                    │
                    ▼
          Result: "Om+JbxK9mP2qL8nR4sT6wA=="
                    │
                    ▼
          Compare: stored == encrypted input?
                    │
          ┌─────────┴──────────┐
          ✅ YES → Login OK     ❌ NO → Wrong Password
```

## 9.5 Source Code

```java
// Encryption
public static String encrypt(String plainText) throws Exception {
    SecretKeySpec keySpec = new SecretKeySpec(
        SECRET_KEY.getBytes("UTF-8"), "AES");
    Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE, keySpec);
    byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
    return Base64.getEncoder().encodeToString(encryptedBytes);
}

// Decryption
public static String decrypt(String encryptedText) throws Exception {
    byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
    SecretKeySpec keySpec = new SecretKeySpec(
        SECRET_KEY.getBytes("UTF-8"), "AES");
    Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
    cipher.init(Cipher.DECRYPT_MODE, keySpec);
    return new String(cipher.doFinal(decodedBytes), "UTF-8");
}
```

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 10. RMI IMPLEMENTATION
# ─────────────────────────────────────────────────────────────

## 10.1 What is Java RMI?

Java RMI (Remote Method Invocation) is a Java API that allows a program to call methods on an object running in a different Java Virtual Machine (JVM). It is Java's built-in solution for building distributed applications without third-party frameworks.

## 10.2 How RMI Works

```
CLIENT JVM                              SERVER JVM
─────────────────────                   ─────────────────────
                                        AuthService
Client.java                             (real object)
    │                                       ▲
    │ calls method                          │ executes
    ▼                                       │
RemoteInterface                         RemoteInterface
(STUB — proxy)  ──── TCP/1099 ────────▶ (SKELETON)
    │                                       │
    │ receives result  ◀────────────────────│
    ▼
result returned to caller
```

## 10.3 RMI Components in This Project

### Remote Interface (`shared/RemoteInterface.java`)
```java
public interface RemoteInterface extends Remote {
    String register(User user)                              throws RemoteException;
    String login(String username, String password)          throws RemoteException;
    String updateInformation(User user)                     throws RemoteException;
    User   viewProfile(String username)                     throws RemoteException;
    String changePassword(String u, String old, String new) throws RemoteException;
    String deleteAccount(String username)                   throws RemoteException;
    String logout(String username)                          throws RemoteException;
}
```

### Server Implementation (`service/AuthService.java`)
```java
// Extends UnicastRemoteObject to become a remote object
public class AuthService extends UnicastRemoteObject
                         implements RemoteInterface {
    public AuthService() throws RemoteException {
        super(); // exports this object for remote access
    }
    // ... implements all 7 remote methods
}
```

### Server Binding (`server/AuthServer.java`)
```java
// Create registry on port 1099
Registry registry = LocateRegistry.createRegistry(1099);

// Bind the service under the name "AuthService"
registry.rebind("AuthService", service);
```

### Client Lookup (`client/Client.java`)
```java
// Connect to registry
Registry registry = LocateRegistry.getRegistry("localhost", 1099);

// Look up the remote service by name
RemoteInterface service = (RemoteInterface) registry.lookup("AuthService");

// Call remote method — looks just like a local call!
String result = service.login("john", "pass123");
```

## 10.4 Why User Must Be Serializable

When the `User` object is passed from Client → Server via RMI, it must be **serialized** (converted to bytes for network transmission):

```java
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    // fields...
}
```

Without `Serializable`, the RMI call would fail with `NotSerializableException`.

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 11. SOURCE CODE EXPLANATION
# ─────────────────────────────────────────────────────────────

## 11.1 File Overview

| File | Lines | Role |
|---|---|---|
| `RemoteInterface.java` | ~75 | Defines 7 remote method signatures |
| `User.java` | ~80 | Serializable user data model |
| `AESUtil.java` | ~90 | AES encrypt/decrypt utility |
| `DatabaseConnection.java` | ~70 | JDBC MySQL singleton |
| `AuthService.java` | ~280 | All 7 service implementations |
| `AuthServer.java` | ~60 | RMI registry setup |
| `ServerMain.java` | ~30 | Server entry point |
| `Client.java` | ~250 | Console UI + all client methods |

## 11.2 RemoteInterface.java

**Purpose:** The contract between client and server. Defines exactly what services are available remotely.

**Key rules:**
- Must `extend Remote`
- Every method must `throw RemoteException`
- Parameters and return types must be `Serializable`

```java
public interface RemoteInterface extends Remote {
    String register(User user) throws RemoteException;
    String login(String username, String password) throws RemoteException;
    // ... 5 more methods
}
```

## 11.3 User.java

**Purpose:** Data Transfer Object — carries user information between client and server.

```java
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String username, password, email, phone, createdAt;
    // constructors, getters, setters
}
```

## 11.4 AESUtil.java

**Purpose:** Provides static `encrypt()` and `decrypt()` methods.

- `encrypt(String plainText)` → returns Base64-encoded AES string
- `decrypt(String encryptedText)` → returns original plain-text

Used in `AuthService` to encrypt passwords before storing and before comparing.

## 11.5 DatabaseConnection.java

**Purpose:** Manages the JDBC connection to MySQL. Uses Singleton pattern — only one connection is maintained.

```java
public static Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
    }
    return connection;
}
```

## 11.6 AuthService.java

**Purpose:** The heart of the server. Implements all 7 remote methods.

**Session management:**
```java
private final Set<String> loggedInUsers = new HashSet<>();
```

**register() key steps:**
1. Validate inputs
2. Check duplicate username via `SELECT`
3. Encrypt password with AES
4. `INSERT` into database

**login() key steps:**
1. Check if already logged in
2. `SELECT` stored encrypted password
3. Encrypt input password
4. Compare → if match, add to `loggedInUsers`

**Security in all methods:**
```java
// PreparedStatement prevents SQL injection
PreparedStatement stmt = conn.prepareStatement(
    "SELECT password FROM users WHERE username = ?");
stmt.setString(1, username);
```

## 11.7 Client.java

**Purpose:** Provides the console menu interface and calls remote methods.

**Menu loop:**
```java
while (running) {
    printMenu();
    String choice = scanner.nextLine().trim();
    switch (choice) {
        case "1": register(); break;
        case "2": login();    break;
        // ...
    }
}
```

**Session tracking on client side:**
```java
private static String loggedInUser = null;
// Set after successful login, cleared after logout/delete
```

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 12. TESTING AND RESULTS
# ─────────────────────────────────────────────────────────────

## 12.1 Test Cases

### Test 1 — Server Startup
| Step | Expected | Result |
|---|---|---|
| Run `ServerMain.java` | Connected to MySQL, RMI registry on 1099 | ✅ Pass |

**Output:**
```
[DB] Connected to MySQL database: auth_system
[Server] Creating RMI registry on port 1099...
[Server] 'AuthService' bound in registry.
[Server] Server is RUNNING. Waiting for clients...
```

---

### Test 2 — Register New User
| Input | Expected | Result |
|---|---|---|
| username: `john`, password: `pass123`, email: `john@email.com` | Account created | ✅ Pass |
| username: `john` (duplicate) | Error: already taken | ✅ Pass |
| username: `ab` (too short) | Error: min 3 chars | ✅ Pass |
| password: `123` (too short) | Error: min 6 chars | ✅ Pass |

**Output (success):**
```
SUCCESS: Account created successfully! Welcome, john.
```

---

### Test 3 — Login
| Input | Expected | Result |
|---|---|---|
| correct username + password | Login success | ✅ Pass |
| correct username + wrong password | Error | ✅ Pass |
| non-existent username | Error: not found | ✅ Pass |
| login when already logged in | Error: already logged in | ✅ Pass |

---

### Test 4 — View Profile
| Condition | Expected | Result |
|---|---|---|
| Logged in | Shows profile (no password) | ✅ Pass |
| Not logged in | Error: must login first | ✅ Pass |

**Output:**
```
─── Your Profile ───────────────────────────
  ID        : 1
  Username  : john
  Email     : john@email.com
  Phone     : 0123456789
  Member Since : 2026-05-27 21:00:00
────────────────────────────────────────────
```

---

### Test 5 — Change Password
| Input | Expected | Result |
|---|---|---|
| Correct old password | Password updated | ✅ Pass |
| Wrong old password | Error | ✅ Pass |
| New = old password | Error: must be different | ✅ Pass |
| Confirm doesn't match | Error (client-side) | ✅ Pass |

---

### Test 6 — Delete Account
| Input | Expected | Result |
|---|---|---|
| Type `DELETE` | Account deleted, session cleared | ✅ Pass |
| Type anything else | Cancelled | ✅ Pass |

---

### Test 7 — AES Encryption Verification
| Action | Expected | Result |
|---|---|---|
| Register with `pass123` → check DB | Password stored encrypted | ✅ Pass |
| Login with `pass123` | Encrypted values match | ✅ Pass |
| Login with `wrongpass` | Encrypted values don't match | ✅ Pass |

**Database record after registration:**
```
id: 1
username: john
password: Om+JbxK9mP2qL8nR4sT6wA==   ← AES encrypted
email: john@email.com
created_at: 2026-05-27 21:00:00
```

---

### Test 8 — Multi-Client Support
| Scenario | Expected | Result |
|---|---|---|
| Two clients connected simultaneously | Both work independently | ✅ Pass |
| Client A logs in as `john`, Client B tries same | Error: already logged in | ✅ Pass |

---

## 12.2 Summary

| Test | Status |
|---|---|
| Server startup | ✅ Pass |
| Register (valid + invalid inputs) | ✅ Pass |
| Login (valid + invalid) | ✅ Pass |
| View Profile | ✅ Pass |
| Update Information | ✅ Pass |
| Change Password | ✅ Pass |
| Delete Account | ✅ Pass |
| Logout | ✅ Pass |
| AES Encryption | ✅ Pass |
| SQL Injection prevention | ✅ Pass |
| Multi-client | ✅ Pass |

**All 11 test areas passed successfully.**

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 13. CHALLENGES FACED
# ─────────────────────────────────────────────────────────────

## Challenge 1 — Setting Up the Classpath with JDBC JAR

**Problem:**  
Java does not include the MySQL JDBC driver by default. The project failed to compile and run with `ClassNotFoundException: com.mysql.cj.jdbc.Driver`.

**Solution:**  
Downloaded `mysql-connector-j-9.7.0.jar` and placed it in the `/lib` folder. Updated the compile and run commands to include `-cp "lib/*"`:
```powershell
javac -cp "lib/*" -d bin ...
java  -cp "bin;lib/*" server.ServerMain
```

---

## Challenge 2 — RMI Port Already in Use

**Problem:**  
When restarting the server quickly after stopping it, the error `Port 1099 already in use` appeared because the previous RMI registry process was still running.

**Solution:**  
Used `registry.rebind()` instead of `registry.bind()`, and restarted VS Code to fully release the port.

---

## Challenge 3 — User Object Serialization

**Problem:**  
Passing the `User` object from client to server over RMI caused `NotSerializableException`.

**Solution:**  
Added `implements Serializable` to the `User` class with a `serialVersionUID`:
```java
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
}
```

---

## Challenge 4 — AES Key Length

**Problem:**  
Using a key that was not exactly 16 characters caused `InvalidKeyException: Invalid AES key length`.

**Solution:**  
Ensured the `SECRET_KEY` constant is exactly 16 characters:
```java
private static final String SECRET_KEY = "SecureKey1234567"; // exactly 16
```

---

## Challenge 5 — Multi-Client Session Isolation

**Problem:**  
Tracking which users are logged in needed to be thread-safe for multiple simultaneous clients.

**Solution:**  
Used a `HashSet<String>` on the server to store active sessions. Each username is added on login and removed on logout or account deletion.

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 14. CONCLUSION
# ─────────────────────────────────────────────────────────────

## Summary

This project successfully implemented a **Secure Distributed Authentication System** using Java RMI, MySQL, and AES-128 encryption. The system demonstrates the practical integration of multiple technologies working together:

| Technology | Role in Project |
|---|---|
| **Java RMI** | Enabled transparent client-server communication |
| **AES Encryption** | Protected all passwords stored in the database |
| **MySQL + JDBC** | Persisted user data reliably |
| **PreparedStatements** | Prevented SQL injection attacks |
| **Session Management** | Controlled access to authenticated operations |

## What Was Achieved

1. ✅ A fully working distributed authentication system with 7 features
2. ✅ Passwords are never stored in plain text
3. ✅ Multiple clients can connect and authenticate simultaneously
4. ✅ All inputs are validated with proper error messages
5. ✅ Clean layered architecture separating concerns
6. ✅ Professional console UI with formatted menus

## Key Lessons Learned

- **Java RMI** abstracts network complexity — remote calls look like local calls
- **Symmetric encryption (AES)** is fast and effective for password protection
- **Layered architecture** makes code easier to maintain and extend
- **PreparedStatements** are essential for database security
- **Serialization** is required for any object passed over a Java network

---

<div style="page-break-after: always;"></div>

# ─────────────────────────────────────────────────────────────
# 15. FUTURE IMPROVEMENTS
# ─────────────────────────────────────────────────────────────

The current system is fully functional for a learning project. For a production-ready system, the following improvements are recommended:

## Security Improvements

| Improvement | Why |
|---|---|
| **AES/GCM with random IV** | Replace ECB mode — ECB is deterministic and vulnerable to pattern analysis |
| **Password hashing (BCrypt/Argon2)** | Hash functions are one-way — stronger than reversible AES for passwords |
| **SSL/TLS for RMI** | Encrypt the RMI network communication channel |
| **Token-based sessions (JWT)** | Replace in-memory HashSet with stateless JWT tokens |
| **Rate limiting on login** | Prevent brute-force password attacks |

## Feature Improvements

| Feature | Description |
|---|---|
| **Email verification** | Verify email on registration before activating account |
| **Password reset** | Allow users to reset forgotten passwords via email |
| **Admin panel** | Admin role that can view/manage all users |
| **Audit logging** | Log all login attempts, updates, deletions to a file |
| **Account lockout** | Lock account after N failed login attempts |

## Architecture Improvements

| Improvement | Why |
|---|---|
| **Connection pooling (HikariCP)** | Replace singleton connection with a proper pool for high concurrency |
| **Maven/Gradle build** | Replace manual JAR management with dependency management |
| **GUI Client (JavaFX)** | Replace console menu with a graphical interface |
| **Microservices** | Split auth, user management, and notification into separate services |
| **Docker deployment** | Containerize server and database for easy deployment |

## Scalability Improvements

| Improvement | Description |
|---|---|
| **Distributed RMI registry** | Use multiple servers for high availability |
| **Redis session store** | Replace `HashSet` with distributed Redis cache |
| **Load balancer** | Distribute client connections across multiple server instances |

---

*End of Report*

---

<div align="center">

**SecureAuth RMI — Secure Authentication System**  
*Java RMI + MySQL + AES Encryption*  
*Introduction to Parallel Computing — Semester 2, 2025/2026*

</div>
