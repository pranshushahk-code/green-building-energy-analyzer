# WattWise

Sustainable energy monitoring for buildings with Spring Boot, SQLite, and Thymeleaf.

## Overview

`WattWise` is a Java Spring Boot web application that helps users model building energy consumption, solar generation, projected utility cost, and carbon impact through a simple dashboard. It is designed as a capstone-ready portfolio project with seeded demo data, a lightweight local database, and a clean full-stack architecture.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Data JPA
- Thymeleaf
- SQLite
- Maven
- Jakarta Bean Validation

## Features

- Create, edit, and delete building energy profiles
- Track appliance-level wattage and daily usage hours
- Model solar panel generation using panel count, wattage, and sunlight hours
- Calculate daily and monthly energy consumption in kWh
- Estimate monthly electricity bills with tiered billing rules
- Compare solar production against consumption to show net energy balance
- Estimate carbon reduction from solar energy offset
- Display sustainability insights for each building profile
- Auto-seed sample buildings on first run for an instant working dashboard

## Seed Data

On the first application startup, if the SQLite database is empty, the initializer at `src/main/java/com/yourproject/energyanalyzer/config/SampleDataInitializer.java` automatically creates three sample building profiles:

- `Building A - Efficient Apartment`
- `Building B - High Consumption Household`
- `Building C - Green Showcase`

This makes the project immediately demoable after cloning the repository.

## Sustainability Logic

The application uses the standard electricity usage formula:

`kWh = (Watts x Hours) / 1000`

Each appliance contributes to daily energy demand, while solar panels contribute to daily energy production. The dashboard then uses those values to calculate:

- total daily consumption
- total daily solar generation
- net energy balance
- projected monthly energy use
- projected monthly electricity bill
- estimated monthly carbon reduction

For carbon impact, the application applies a simplified grid emissions factor of `0.82 kg CO2 per kWh` to the portion of building demand offset by solar production. This keeps the logic clear and presentation-friendly while still connecting the application to a real sustainability use case.

## Prerequisites

- Java 21 JDK installed
- `JAVA_HOME` configured for Java 21
- Maven 3.9+ installed and available on the command line
- VS Code with the Java Extension Pack recommended

## Installation And Run

### In VS Code

1. Clone the repository.
2. Open the project folder in VS Code.
3. Open the integrated terminal.
4. Build the project and run the tests:

```bash
mvn clean install
```

5. Start the Spring Boot application:

```bash
mvn spring-boot:run
```

6. Open the application in your browser:

```text
http://localhost:8080
```

On the first successful run, the app creates the local SQLite database and inserts the sample building data automatically.

## Project Structure

- `src/main/java` - Java source code
- `src/main/resources/templates` - Thymeleaf templates
- `src/main/resources/static` - CSS and JavaScript assets
- `src/main/resources/application.properties` - Spring Boot configuration
- `src/test/java` - unit and MVC tests

## Engineering Notes

The project includes several production-style practices:

- service-layer validation for building and billing input
- global exception handling for dashboard-safe error responses
- SLF4J logging for startup and CRUD workflows
- lazy-loaded entity relationships for better JPA behavior
- seeded demo data for first-run usability

## GitHub Hygiene

The repository is configured to keep generated artifacts, IDE metadata, and local database files out of version control. If you want the sample database to stay private and always be recreated from seed data, keep `energy-analyzer.db` ignored. If you want to commit a prepared demo database intentionally, remove the ignore rule before committing it.

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.
