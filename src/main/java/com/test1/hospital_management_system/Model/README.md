# Hospital Management System

A comprehensive Hospital Management System developed using Java and Spring Boot to manage hospital operations efficiently.

## Project Overview

This system provides a backend solution for managing different hospital departments and healthcare operations, including patients, doctors, appointments, admissions, pharmacy, laboratory services, and billing.

## Technologies Used

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Spring Security
- JWT Authentication
- Maven
- RESTful APIs
- Jakarta Validation
- Lombok

## Key Features

- Patient Management
- Doctor Management
- Department Management
- Appointment Management
- Admission and Discharge Management
- Bed Management
- Emergency Visits Management
- Medical Equipment Management
- Laboratory Requests and Tests
- Pharmacy and Medicine Management
- Prescription Management
- Inventory and Stock Management
- Invoice Management
- Insurance Claims Management
- User Authentication and Authorization
- Role-Based Access Control

## Architecture

The project follows a layered architecture:

- **Model:** Database entities and relationships.
- **DTO:** Request and response data transfer objects.
- **Repository:** Database access using Spring Data JPA.
- **Service:** Business logic and application operations.
- **Controller:** REST API endpoints.
- **Security:** Authentication and authorization using Spring Security and JWT.

## Database

MySQL is used as the relational database.

Database name: `hospital_db`

## Configuration

Configure the following environment variables before running the application:

- `DB_username`
- `DB_password`
- `JWT_SECRET`
- `JWT_EXPIRATION`

Never commit real passwords, API secrets, or sensitive configuration values.

## How to Run

1. Clone the repository:

   ```bash
   git clone https://github.com/zahranhosam749-prog/Hospital-Management-System.git
   ```

2. Open the project in IntelliJ IDEA.

3. Configure the required environment variables.

4. Make sure MySQL is running and the database is configured.

5. Run the Spring Boot application.

## Author

**Zahran Hosam**

GitHub: [zahranhosam749-prog](https://github.com/zahranhosam749-prog)
