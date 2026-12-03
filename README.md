# RenewWise – Smart Document Expiry & Renewal Reminder System

**Never miss an important document renewal again!**

RenewWise is a web-based document management and expiry tracking application developed using Java, Spring Boot and MySQL. It allows users to securely manage their important documents, monitor expiry dates and receive automated email reminders before documents expire.

The system aims to simplify document management and help users avoid missing important renewal deadlines.

## Key Features

- **User Registration & Authentication:** Users can create accounts, log in and securely access their accounts.
- **Document Management:** Add, view and delete personal documents.
- **Document Upload:** Upload and store document files.
- **Expiry Date Tracking:** Monitor document expiry dates and remaining validity.
- **Document Status:** Automatically categorizes documents as Valid, Expiring Soon, Expires Today or Expired.
- **Automated Email Notifications:** Sends reminders 30 days, 7 days and 1 day before expiry, and on the expiry date.
- **Missed Reminder Handling:** Checks for eligible missed reminders when the application starts again.
- **User-Specific Document Access:** Each user can manage their own documents.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Application development |
| Spring Security | Authentication and access control |
| Spring Data JPA | Database interaction |
| MySQL | Relational database |
| HTML & CSS | User interface |
| Maven | Build and dependency management |
| Gmail SMTP | Email notifications |

## Application Architecture

RenewWise follows a layered application structure:

1. **Presentation Layer:** HTML templates provide the user interface.
2. **Controller Layer:** Handles HTTP requests, registration, login and document operations.
3. **Service Layer:** Implements application logic, including email notifications and expiry reminders.
4. **Repository Layer:** Communicates with the MySQL database using Spring Data JPA.
5. **Database Layer:** Stores user information, document details and reminder logs.

## Project Structure

```text
RenewWise/
│
├── .mvn/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   ├── java/com/renewwise/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── RenewwiseApplication.java
│   │   │
│   │   └── resources/
│   │       └── templates/
│   │           ├── index.html
│   │           ├── login.html
│   │           └── register.html
│   │
│   └── test/
│
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Getting Started

Follow these instructions to run RenewWise on your local computer.

### Prerequisites

Make sure you have installed:

- Java Development Kit (JDK 21)
- MySQL Server 8
- An IDE such as Visual Studio Code or IntelliJ IDEA
- A Gmail account with an App Password for email notifications

### 1. Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/Sneha-r-gowda29/RenewWise.git
```

Navigate to the project directory:

```bash
cd RenewWise
```

### 2. Create the Database

Open MySQL Workbench or your MySQL terminal and execute:

```sql
CREATE DATABASE renewwise;
```

### 3. Configure Application Properties

The actual `application.properties` file is intentionally excluded from this public repository to protect credentials.

Create a local `application.properties` file under:

`src/main/resources/`

Configure the following settings using your own database and email credentials:

- MySQL database URL, username and password
- Spring JPA configuration
- Gmail SMTP host and port
- Gmail account username and App Password

Never upload your actual passwords or sensitive configuration to GitHub.

### 4. Run the Application

For Windows, execute:

```bash
.\mvnw.cmd spring-boot:run
```

For Linux or macOS, execute:

```bash
./mvnw spring-boot:run
```

### 5. Access RenewWise

Once the application starts successfully, open your browser and visit:

```text
http://localhost:8080
```

Register an account and start managing your documents.



## Project Information

**Project Name:** RenewWise

**Domain:** Web Application Development

**GitHub Repository:** [RenewWise](https://github.com/Sneha-r-gowda29/RenewWise)

---

*RenewWise – Stay organized. Stay informed. Never miss a renewal.*
