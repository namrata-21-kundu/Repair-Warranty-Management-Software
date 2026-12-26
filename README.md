# ServiceVault – Repair & Warranty Management System

**ServiceVault** is a Java-based repair and warranty management system designed to streamline the process of registering customers and devices, managing repair requests, tracking repair progress, handling warranties and recording payments.

The system follows a layered architecture and uses MySQL for persistent data storage. It is being developed with a focus on modularity, maintainability, data consistency and secure access control.

## Objectives

- Simplify repair request and warranty management.
- Maintain centralized customer, employee and device records.
- Provide transparent repair status tracking.
- Maintain a structured history of repair activities.
- Support role-based access for administrators, employees and customers.
- Maintain payment and diagnosis records.

## Key Features

### Customer Management
- Register and maintain customer information.
- Retrieve, update and manage customer records.
- Track repair requests using unique repair codes.
- Access repair progress and status history.

### Employee Management
- Register employees with assigned roles.
- View and update employee information.
- Deactivate employee accounts while preserving historical records.
- Support role-based authorization.

### Repair Management
- Register repair requests for customer devices.
- Generate unique repair tracking codes.
- Record diagnoses and recommended solutions.
- Update repair status through predefined workflow transitions.
- Maintain repair progress history.

### Warranty Management
- Register warranties for devices.
- Track warranty validity.
- Check active and expired warranties.

### Payment Management
- Record repair payments.
- Support multiple payment methods:
  - Cash
  - UPI
  - Card
  - Bank Transfer
- Support partial payments and payment validation.

### Security
- Password hashing using PBKDF2 with HMAC-SHA256.
- Authentication and role-based authorization.
- Separate access responsibilities for administrators, employees and customers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Core application development |
| MySQL | Relational database |
| JDBC | Database connectivity |
| Maven | Build and dependency management |
| Git & GitHub | Version control |
| JUnit 5 | Testing framework |

## System Architecture

ServiceVault follows a layered architecture to separate responsibilities and improve maintainability.

```text
                 Application Layer
                        |
                 Controllers
                        |
                  Service Layer
                        |
                    DAO Layer
                        |
                  JDBC Connection
                        |
                  MySQL Database
```

**Layer Responsibilities**

- **Model Layer:** Represents application entities such as customers, employees, devices, warranties, repair requests, diagnoses and payments.
- **DAO Layer:** Handles database operations using JDBC and prepared statements.
- **Service Layer:** Contains business rules, validations, authentication and workflow logic.
- **Controller Layer:** Coordinates application operations and handles interactions between the user interface and services.
- **Database Layer:** Manages the connection between Java and MySQL.

## Database Design

The system uses a MySQL database named `repair_warranty_db`.

It contains eight main tables:

1. `customers`
2. `employees`
3. `devices`
4. `warranties`
5. `repair_requests`
6. `diagnoses`
7. `repair_updates`
8. `payments`

The database uses primary keys, foreign keys, unique constraints and appropriate data types to maintain relational integrity.

## Repair Workflow

Repair requests follow a predefined status-based workflow:

```text
REQUESTED
    |
UNDER_INSPECTION
    |
DIAGNOSED
    |
AWAITING_APPROVAL
    |
APPROVED / REJECTED
    |
UNDER_REPAIR
    |
COMPLETED
    |
READY_FOR_PICKUP
    |
CLOSED
```

Cancellation is also supported at permitted stages.

Each status update is recorded in the repair history to maintain traceability. Status changes and their corresponding history entries are handled transactionally.

## Setup and Installation

### Prerequisites

- Java JDK 25 or later
- MySQL Server
- MySQL Workbench (recommended)
- Apache Maven
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/namrata-21-kundu/ServiceVault.git
```

```bash
cd ServiceVault
```

### 2. Create the Database

Open MySQL Workbench and execute the SQL script:

```text
database/schema.sql
```

This creates the database and its required tables.

### 3. Configure Database Credentials

Set the following environment variables:

**Windows PowerShell:**

```powershell
$env:DB_USER="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
```

The application uses these variables for database connectivity.

### 4. Build the Project

```bash
mvn clean compile
```

### 5. Run the Application

Run the command-line application:

```bash
mvn exec:java -Dexec.mainClass=com.repairwarranty.Main
```

The application requires `DB_USER` and `DB_PASSWORD` to be set before it starts.