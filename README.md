# Academia Connect
### Academia–Industry Collaboration Portal

Academia Connect is a web-based platform designed to connect students, educational institutions, and recruiters. It helps students discover internship opportunities and enables recruiters to manage internship postings and applications.

## Features

### Student
- Student registration and login.
- Student profile management.
- Skills management.
- Browse available internships.
- Apply for internships.
- Track internship applications.
- Resume analysis.
- Interview scheduling.
- PPO (Pre-Placement Offer) information.

### Recruiter
- Recruiter registration and login.
- Recruiter dashboard.
- Post and manage internship opportunities.
- View internship applications.
- Manage recruitment activities.

### Administrator
- Admin account setup and login.
- Admin dashboard.
- Manage users, students, and recruiters.
- Manage internships and applications.
- View analytics and reports.
- Export administrative data.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java |
| Framework | Spring Boot |
| Frontend | HTML, CSS, JavaScript, Thymeleaf |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt |
| Build Tool | Maven |
| Deployment | Railway |
| Version Control | Git and GitHub |

## Project Structure

```text
academia-industry-portal/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/portal/academia/
│       │       ├── controller/
│       │       ├── entity/
│       │       ├── repository/
│       │       └── service/
│       └── resources/
│           ├── templates/
│           ├── static/
│           └── application.properties
├── Dockerfile
├── pom.xml
└── README.md
```

## Prerequisites

Install the following before running the project:

- Java JDK 21
- MySQL 8
- Maven (or use the included Maven Wrapper)
- Git

## Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/bdharshini801/academia-industry-portal.git
```

### 2. Open the project

```bash
cd academia-industry-portal
```

### 3. Configure MySQL

Create a database:

```sql
CREATE DATABASE academia_industry_portal;
```

Configure your local database connection in `application.properties`.

Use your own local database credentials. Do not commit passwords or other secrets to GitHub.

### 4. Run the application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Open the application

```text
http://localhost:8082
```

## Deployment

The application is configured for deployment using Railway.

Deployment involves:
1. Connecting the GitHub repository to Railway.
2. Configuring the MySQL database service.
3. Setting the required Spring datasource environment variables.
4. Building and deploying the application using the Dockerfile.

## Database Configuration

The application uses MySQL for persistent storage.

Configure the following environment variables in the deployment platform:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME`
- `SPRING_JPA_HIBERNATE_DDL_AUTO`

Never publish actual database credentials.

## Project Objective

The objective of Academia Connect is to simplify collaboration between academia and industry by providing a common platform for students, recruiters, and administrators.

## Repository

GitHub: https://github.com/bdharshini801/academia-industry-portal

---

**Academia Connect — Connecting Students with Industry Opportunities.**
