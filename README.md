 <div align="center">

# <span style="color:#2563EB;">SERVICEVAULT</span>

### Repair & Warranty Management System

**Simplifying Repair Management, One Service at a Time.**

A Java-based CLI application for managing customers, devices, repair requests, diagnoses, warranties and payments through a structured repair workflow.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-2563EB?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white)

</div>

---

## About the Project

**ServiceVault** is a Java-based Repair and Warranty Management System designed to streamline the process of managing customer devices, repair requests, diagnoses, repair progress, warranties and payments.

The application uses a command-line interface (CLI) and a MySQL database to manage repair operations through separate administrator, employee and customer roles.

## Key Features

### 01. Role-Based Access
- Administrator login and dashboard.
- Employee login with role-based permissions.
- Customer registration and login.
- Secure password storage using password hashing.
- Initial administrator account setup.

### 02. Customer Management
- Register new customers.
- Maintain customer information.
- View and manage customer records.

### 03. Employee Management
- Register employees.
- Assign employee roles.
- View and update employee information.
- Deactivate employee accounts.

### 04. Device Management
- Register customer devices.
- Maintain device information.
- Associate devices with their respective customers.

### 05. Repair Request Management
- Submit repair requests.
- Generate unique repair tracking codes.
- View and manage repair requests.
- Track repair progress using the generated repair code.

### 06. Diagnosis Management
- Record technical diagnoses.
- Document identified problems and recommended solutions.
- Record required parts and estimated repair costs.
- Automatically update repair status after diagnosis.

### 07. Repair Workflow and History

ServiceVault follows a structured repair lifecycle:

```text
REQUESTED
    ↓
UNDER_INSPECTION
    ↓
DIAGNOSED
    ↓
AWAITING_APPROVAL
    ↓
APPROVED
    ↓
UNDER_REPAIR
    ↓
COMPLETED
    ↓
READY_FOR_PICKUP
    ↓
CLOSED
```

The system also supports rejection and cancellation where applicable.

- Validates permitted status transitions.
- Maintains repair status history.
- Records employee-associated status updates.
- Allows customers to track repair progress.

### 08. Warranty Management
- Maintain warranty records.
- Associate warranties with customer devices.
- Manage warranty validity information.

### 09. Payment Management

Supports multiple payment methods:

- Cash
- UPI
- Card
- Bank Transfer

Maintains repair payment records.

---

## Technology Stack

<div align="center">

| Technology | Application |
|:---:|---|
| **Java** | Core application development |
| **JDBC** | Database connectivity |
| **MySQL** | Relational database |
| **Maven** | Build and dependency management |
| **Git** | Version control |
| **GitHub** | Source code hosting |
| **JUnit 5** | Testing framework |

</div>

## System Architecture

ServiceVault follows a layered architecture to separate application responsibilities.

<div align="center">

```text
       COMMAND-LINE INTERFACE
                 |
                 ▼
           CONTROLLER
                 |
                 ▼
             SERVICE
           (Business Logic)
                 |
                 ▼
               DAO
         (Database Operations)
                 |
                 ▼
          MYSQL DATABASE
```

</div>

| Layer | Responsibility |
|---|---|
| Model | Represents application entities |
| DAO | Handles database operations |
| Service | Implements business logic and validation |
| Controller | Handles application operations |
| Security | Manages password hashing and session-related functionality |
| Database | Manages database connectivity |

## Database Design

The application uses a MySQL relational database named `repair_warranty_db`.

The database contains eight primary tables:

1. `customers`
2. `employees`
3. `devices`
4. `warranties`
5. `repair_requests`
6. `diagnoses`
7. `repair_updates`
8. `payments`

Primary keys, foreign keys, constraints and relational associations are used to maintain data consistency.

---

## Project Structure

```text
ServiceVault/
│
├── database/
│   └── schema.sql
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── repairwarranty/
│   │               ├── controller/
│   │               ├── dao/
│   │               ├── database/
│   │               ├── exception/
│   │               ├── model/
│   │               ├── security/
│   │               ├── service/
│   │               └── Main.java
│   │
│   └── test/
│       └── java/
│
├── pom.xml
└── README.md
```

---

## Installation & Setup

### Prerequisites

- Java Development Kit (JDK)
- Apache Maven
- MySQL Server
- Git

### 1. Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd ServiceVault
```

### 2. Create the Database

Open MySQL Workbench or the MySQL command-line client and execute:

```text
database/schema.sql
```

This creates the database and the required tables.

### 3. Configure Database Credentials

ServiceVault uses environment variables for database credentials.

In Windows PowerShell:

```powershell
$env:DB_USER="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
```

Replace the placeholders with your own MySQL credentials.

**Never commit database passwords or sensitive credentials to GitHub.**

### 4. Build the Project

```bash
mvn clean compile
```

### 5. Run the Application

```bash
mvn exec:java "-Dexec.mainClass=com.repairwarranty.Main"
```

Follow the CLI instructions to access the application.

On the first setup, the application guides you through initial administrator account creation.

---

## Security & Data Integrity

The application incorporates:

- Password hashing using PBKDF2.
- Role-based access control.
- PreparedStatement-based database queries.
- Input validation.
- Controlled repair status transitions.
- Transaction handling for important database operations.
- Environment-based database credential configuration.

## Development Methodology

The project was developed using a modular, layered approach.

Development involved:

1. Requirement identification.
2. Database schema design.
3. Model and DAO implementation.
4. Service-layer business logic.
5. Authentication and authorization.
6. CLI integration.
7. Functional testing and debugging.

Git was used to maintain version history and track development milestones.

## Project Status

![Status](https://img.shields.io/badge/Status-Core%20Functionality%20Complete-16A34A?style=flat-square)
![Version](https://img.shields.io/badge/Version-1.0-2563EB?style=flat-square)

ServiceVault's core functionality has been implemented and manually tested.

Further quality assurance, automated testing and security review are planned as part of ongoing refinement.

## Future Enhancements

- Automated unit and integration test coverage.
- Additional reporting and analytics.
- Email or SMS notifications for repair updates.
- A graphical user interface.
- Web-based access for customers and employees.

---

<div align="center">

### SERVICEVAULT

**Simplifying Repair Management, One Service at a Time.**

Built with Java & MySQL.

<sub>Developed as a software engineering project.</sub>

</div>