# User API

This is a backend REST API developed with **Java** and **Spring Boot**. It manages users, discussion topics, ideas, and a voting system. The project follows Clean Code principles, utilizes SOLID, and includes comprehensive integration testing.

## Technologies & Tools

*   **Java 21**
*   **Spring Boot 4.0.3**
*   **Spring Security** (JWT Authentication)
*   **Spring Data JPA**
*   **MySQL** (Relational Database)
*   **MongoDB Atlas** (External storage integration)
*   **JUnit 5 & AssertJ** (Testing)
*   **Gradle** (Build automation)

## Getting Started

Follow these instructions to get a copy of the project up and running on your local machine.

### Prerequisites

*   **JDK 21** or higher.
*   **MySQL Server** installed and running.
*   **Gradle** (optional, you can use the wrapper `./gradlew`).
*   An IDE (IntelliJ IDEA is recommended).

### Installation & Setup

1.  **Clone the repository:**
    ```bash
    git clone git@gitlab.com:jala-university1/cohort-5/PT.CO.CSSD-232.GA.T1.26.M2/SB/projeto-capstone-grupo_3/capstone-java-api.git

2. **Configure Environment Variables:**
   Create a .env file in the root directory (or configure your application.properties) with your local database credentials:
   ```bash
   MYSQL_URL=jdbc:mysql://localhost:3306/sd3
   MYSQL_USER=root
   MYSQL_PASSWORD=your_password
   JWT_SECRET=8f3k9sdf8s7df98s7df9s8df7s9df8s7df98sdf
   MONGODB_URI=mongodb+srv://myguelljuan_db_user:12345@cluster0.ulelf5p.mongodb.net/sd3?retryWrites=true&w=majority
3.  **Build the project:**
    ```bash
    ./gradlew clean build
    ```

4.  **Run the application:**
    ```bash
    ./gradlew bootRun

The API will be available at http://localhost:8080.

### 🗄Database Schema (Local MySQL)
To run the project locally, ensure you have a database named sd3 (or the name you chose in .env) and execute the
following SQL script to create the necessary tables:
```bash
CREATE TABLE users (
id VARCHAR(36) PRIMARY KEY,
name VARCHAR(200) NOT NULL,
login VARCHAR(40) NOT NULL UNIQUE,
password VARCHAR(100) NOT NULL,
active BOOLEAN NOT NULL,
role VARCHAR(255) NOT NULL
);

CREATE TABLE topics (
id          BIGINT PRIMARY KEY AUTO_INCREMENT,
title       VARCHAR(255) NOT NULL,
description TEXT NOT NULL,
creator     VARCHAR(100) NOT NULL,
created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (creator) REFERENCES users(login)
);

CREATE TABLE ideas (
id          BIGINT PRIMARY KEY AUTO_INCREMENT,
topic_id    BIGINT NOT NULL,
content     TEXT NOT NULL,
author      VARCHAR(100) NOT NULL,
created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (topic_id) REFERENCES topics(id),
FOREIGN KEY (author)   REFERENCES users(login)
);

CREATE TABLE votes (
id          BIGINT PRIMARY KEY AUTO_INCREMENT,
idea_id     BIGINT NOT NULL,
user_login  VARCHAR(100) NOT NULL,
created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
UNIQUE KEY unique_vote (idea_id, user_login),
FOREIGN KEY (idea_id)    REFERENCES ideas(id),
FOREIGN KEY (user_login) REFERENCES users(login)
); 
```

### Running Tests
To execute the integration and unit tests:
```bash
./gradlew test
```

### API Documentation
Once the application is running, you can access the interactive API documentation (Swagger) at:

http://localhost:8080/swagger-ui.html

###  Data Migration (MySQL to MongoDB)
This project features a built-in Migrator layer designed to transfer and synchronize data from the local MySQL database
to MongoDB Atlas, ensuring data persistence in a NoSQL environment.

To execute the migration process within the Java environment, follow these steps:

1. **Switch to the migration branch:**
   The migration logic is contained within a specific branch. Switch to it using:
```bash
git checkout migration
```
**2.Verify Environment Variables:**
Ensure your .env file or application.properties includes the required connection strings for both sources:
```bash
MYSQL_URL: Local MySQL connection string.

MONGODB_URI: MongoDB Atlas connection string
```
**3.Run the Migration:**
Since the migration is part of the application's internal layers, simply run the project using Gradle. The migration
logic will execute upon startup:
```bash
./gradlew bootRun
```



To more information acess the wiki:
https://gitlab.com/groups/jala-university1/cohort-5/PT.CO.CSSD-232.GA.T1.26.M2/SB/projeto-capstone-grupo_3/-/wikis/home