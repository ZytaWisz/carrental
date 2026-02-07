# Car Rental Application

Modular car rental system demonstrating Spring Modulith architecture with event-driven communication.

## Requirements

- Java 21
- Maven 3.x

## How to Run

```bash
mvn spring-boot:run
```

Or build and run:
```bash
mvn clean package
java -jar target/carrental-0.0.1-SNAPSHOT.jar
```

## How to Test

Run all tests:
```bash
mvn test
```

This will:
- Verify modular structure
- Check module boundaries
- Generate module documentation in `target/modulith-docs/`

## Architecture

Application is divided into 3 modules:

- **Fleet** - Manages car inventory
- **Reservation** - Handles car reservations (publishes `CarReservedEvent`)
- **Availability** - Listens to reservation events and tracks availability

Modules communicate via events, enforcing loose coupling.

## H2 Console

Access database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:car-rental-db`
- Username: `sa`
- Password: _(empty)_

## Technology Stack

- Spring Boot 4.0.2
- Spring Modulith 2.0.2
- H2 Database
- JPA/Hibernate
- Lombok
