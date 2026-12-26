# ServiceVault – Repair & Warranty Management System

**ServiceVault** is a Java-based Repair and Warranty Management System designed to streamline the process of managing customer devices, repair requests, diagnoses, repair progress, warranties, and payments.

The application uses a command-line interface (CLI) and a MySQL database to manage repair operations through separate administrator, employee, and customer roles.

## Features

### 1. Role-Based Access
- Administrator login and dashboard.
- Employee login with role-based permissions.
- Customer registration and login.
- Secure password storage using password hashing.
- Initial administrator account setup.

### 2. Customer Management
- Register new customers.
- Maintain customer information.
- View and manage customer records.

### 3. Employee Management
- Register employees.
- Assign employee roles.
- View and update employee information.
- Deactivate employee accounts.

### 4. Device Management
- Register customer devices.
- Maintain device information.
- Associate devices with their respective customers.

### 5. Repair Request Management
- Submit repair requests.
- Generate unique repair tracking codes.
- View and manage repair requests.
- Track repair progress using the generated repair code.

### 6. Diagnosis Management
- Record technical diagnoses.
- Document identified problems and recommended solutions.
- Record required parts and estimated repair costs.
- Automatically update the repair status after diagnosis.

### 7. Repair Workflow and History
ServiceVault follows a structured repair lifecycle:

`REQUESTED → UNDER_INSPECTION → DIAGNOSED → AWAITING_APPROVAL → APPROVED → UNDER_REPAIR → COMPLETED → READY_FOR_PICKUP → CLOSED`

The system also supports rejection and cancellation where applicable.

- Validate permitted status transitions.
- Maintain repair status history.
- Record employee-associated status updates.
- Allow customers to track their repair progress.

### 8. Warranty Management
- Maintain warranty records.
- Associate warranties with customer devices.
- Manage warranty validity information.

### 9. Payment Management
- Maintain repair payment records.
- Support multiple payment methods:
  - Cash
  - UPI
  - Card
  - Bank Transfer

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| JDBC | Database connectivity |
| MySQL | Relational database |
| Maven | Build and dependency management |
| Git | Version control |
| GitHub | Source code hosting |
| JUnit 5 | Testing framework |

## Project Architecture

ServiceVault follows a layered architecture to separate application responsibilities.

| Layer | Responsibility |
|---|---|
| Model | Represents application entities |
| DAO | Handles database operations |
| Service | Implements business logic and validation |
| Controller | Handles application operations |
| Security | Manages password hashing and session-related functionality |
| Database | Manages database connectivity |

### Architecture Flow

`CLI → Controller → Service → DAO → MySQL Database`

This separation improves maintainability, organization, and code reusability.

## Database Design

The application uses a MySQL relational database named `repair_warranty_db`.

The database contains the following primary tables:

1. `customers`
2. `employees`
3. `devices`
4. `warranties`
5. `repair_requests`
6. `diagnoses`
7. `repair_updates`
8. `payments`

Primary keys, foreign keys, constraints, and relational associations are used to maintain data consistency.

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

## Installation and Setup

### Prerequisites

Make sure the following are installed:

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

Open MySQL Workbench or the MySQL command-line client.

Execute the SQL script:

```text
database/schema.sql
```

This creates the database and the required tables.

### 3. Configure Database Credentials

ServiceVault uses environment variables for database credentials.

In Windows PowerShell, execute:

```powershell
$env:DB_USER="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
```

Replace the placeholders with your own MySQL credentials.

Do not hardcode database passwords in the source code or commit them to GitHub.

### 4. Build the Project

From the project root directory, run:

```bash
mvn clean compile
```

### 5. Run the Application

```bash
mvn exec:java "-Dexec.mainClass=com.repairwarranty.Main"
```

Follow the CLI instructions to access the application.

If this is the first setup, the application guides you through initial administrator account creation.

## Security and Data Integrity

The application incorporates security and validation mechanisms, including:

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
- Requirement identification.
- Database schema design.
- Model and DAO implementation.
- Service-layer business logic.
- Authentication and authorization.
- CLI integration.
- Functional testing and debugging.

Git was used to maintain version history and track development milestones.

## Current Project Status

**Version:** 1.0

**Status:** Core functionality implemented and manually tested.

ServiceVault currently provides a functional CLI-based repair and warranty management workflow backed by MySQL.

Further quality assurance, automated testing, and security review are planned as part of ongoing refinement.

## Future Enhancements

Potential improvements include:

- Automated unit and integration test coverage.
- Additional reporting and analytics.
- Email or SMS notifications for repair updates.
- A graphical user interface.
- Web-based access for customers and employees.

---

**ServiceVault – Simplifying Repair Management, One Service at a Time.**