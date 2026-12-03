# RenewWise – Smart Document Expiry & Renewal Reminder System

RenewWise is a web-based document management system developed using Java Spring Boot and MySQL. It helps users manage important documents and receive automatic email notifications before their documents expire.

## Features

- **User Authentication:** Secure user registration, login and logout.
- **Document Management:** Add, view and delete personal documents.
- **Document Upload:** Upload and store important documents.
- **Expiry Tracking:** Track document expiry dates and view their current status.
- **Automated Email Reminders:** Receive email notifications 30 days, 7 days and 1 day before expiry, as well as on the expiry date.
- **Missed Reminder Handling:** Checks for eligible missed reminders when the application starts.
- **User-Specific Data:** Each user can access and manage their own documents.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Security | Authentication and access control |
| Spring Data JPA | Database operations |
| MySQL | Database |
| HTML, CSS | Frontend |
| Maven | Dependency management |
| Gmail SMTP | Email notifications |

## Project Structure

```text
RenewWise/
├── src/
│   ├── main/
│   │   ├── java/com/renewwise/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── templates/
│   └── test/
├── .mvn/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Requirements

- Java 21 or compatible JDK
- MySQL Server 8
- Maven (or the included Maven Wrapper)
- Gmail account with an App Password for email notifications

## Setup and Installation

1. Clone the repository:

```bash
git clone https://github.com/Sneha-r-gowda29/RenewWise.git
```

2. Open the project in your IDE.

3. Create a MySQL database:

```sql
CREATE DATABASE renewwise;
```

4. Configure your database and email settings in `application.properties`.

5. Run the application:

```bash
.\mvnw.cmd spring-boot:run
```

6. Open your browser and visit:

```text
http://localhost:8080
```

## Security Note

Database credentials and Gmail App Passwords should be configured locally. Never commit passwords or sensitive configuration files to the public repository.

## Project Objective

The objective of RenewWise is to simplify document expiry management by providing a centralized platform with automated reminders, helping users avoid missing important renewal deadlines.



GitHub: [Sneha-r-gowda29](https://github.com/Sneha-r-gowda29)
