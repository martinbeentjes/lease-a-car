# Lease a Car API - Assginment

A RESTful API for managing car leasing operations, built with Spring Boot and following hexagonal architecture principles.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [Authentication](#authentication)
- [API Endpoints](#api-endpoints)
- [Usage Examples](#usage-examples)
- [Development](#development)

## Overview

The Lease a Car API provides comprehensive functionality for managing cars, customers, and lease rate calculations. It's designed for brokers who need to calculate lease rates for customers and leasing companies that maintain car data.

### Key Features

- **Car Management**: Full CRUD operations for car data
- **Customer Management**: Complete customer lifecycle management
- **Lease Rate Calculation**: Automated calculation based on mileage, duration, and interest rates
- **Lease Contract Management**: Complete lease contract lifecycle from creation to completion
- **Interest Rate Management**: CRUD acctions on the interest rate based on supplied testdata
- **Role-based Security**: Different access levels for brokers and lease agents
- **Persistent Storage**: PostgreSQL database with Liquibase migrations

## Technology Stack

- **Backend**: Spring Boot 3.5.4, Java 24
- **Database**: PostgreSQL 17
- **Security**: JWT with RSA key pairs (with for the sake of testing, the private key is added to the repository.)
- **Architecture**: Hexagonal Architecture (Ports & Adapters)
- **Testing**: JUnit 5, Testcontainers
- **Documentation**: Javadoc
- **Build Tool**: Maven

## Getting Started

### Prerequisites

- Java 24 or higher
- Maven 3.6+
- Docker and Docker Compose
- Git

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd lease-a-car
   ```

2. **Start the database**
   ```bash
   docker-compose up -d postgres
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run -pl infra
   ```

4. **Verify the application is running**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

The application will be available at `http://localhost:8080`

### Database Setup

The application uses PostgreSQL with automatic schema migration via Liquibase. The database will be automatically created and populated with test data on first run.

## Authentication

The API uses JWT (JSON Web Tokens) for authentication. Two roles are supported:

- **BROKER**: Can manage customers and calculate lease rates
- **LEASE_AGENT**: Can manage car data

### Generating JWT Tokens

Use the provided `JwtCreator` utility to generate tokens:

```bash
# Generate broker token
cd infra
java -cp target/classes nl.martinbeentjes.leaseacar.infra.JwtCreator b

# Generate lease agent token  
java -cp target/classes nl.martinbeentjes.leaseacar.infra.JwtCreator la
```

**N.B.**: For the sake of this test I have included the private key in the repository. So this is now a possible compromised key. So in production that should be stored in a secure way (1Password, or some secret storage).

### Using Authentication

Include the JWT in the Authorization header:

```bash
curl -H "Authorization: Bearer <your-jwt>" \
     http://localhost:8080/v1/cars
```

## API Endpoints

### Car Management (`/v1/cars`)

| Method | Endpoint        | Description              | Role Required |
|--------|-----------------|--------------------------|---------------|
| GET    | `/v1/cars`      | Get all cars (paginated) | LEASE_AGENT   |
| GET    | `/v1/cars/{id}` | Get car by ID            | LEASE_AGENT   |
| POST   | `/v1/cars`      | Create new car           | LEASE_AGENT   |
| PUT    | `/v1/cars/{id}` | Update car               | LEASE_AGENT   |
| DELETE | `/v1/cars/{id}` | Delete car               | LEASE_AGENT   |

### Customer Management (`/v1/customers`)

| Method | Endpoint             | Description                   | Role Required |
|--------|----------------------|-------------------------------|---------------|
| GET    | `/v1/customers`      | Get all customers (paginated) | BROKER        |
| GET    | `/v1/customers/{id}` | Get customer by ID            | BROKER        |
| POST   | `/v1/customers`      | Create new customer           | BROKER        |
| PUT    | `/v1/customers/{id}` | Update customer               | BROKER        |
| DELETE | `/v1/customers/{id}` | Delete customer               | BROKER        |

### Lease Rate Calculation (`/v1/lease-rates`)

| Method | Endpoint                    | Description          | Role Required |
|--------|-----------------------------|----------------------|---------------|
| POST   | `/v1/lease-rates/calculate` | Calculate lease rate | BROKER        |

### Lease Contract Management (`/v1/lease-contracts`)

| Method | Endpoint                                    | Description                         | Role Required |
|--------|---------------------------------------------|-------------------------------------|---------------|
| POST   | `/v1/lease-contracts`                       | Create new lease contract           | BROKER        |
| GET    | `/v1/lease-contracts`                       | Get all lease contracts (paginated) | BROKER        |
| GET    | `/v1/lease-contracts/{id}`                  | Get lease contract by ID            | BROKER        |
| GET    | `/v1/lease-contracts/customer/{customerId}` | Get lease contracts by customer     | BROKER        |
| GET    | `/v1/lease-contracts/car/{carId}`           | Get lease contracts by car          | BROKER        |
| PATCH  | `/v1/lease-contracts/{id}/status`           | Update lease contract status        | BROKER        |
| DELETE | `/v1/lease-contracts/{id}`                  | Delete lease contract               | BROKER        |

## Development

### Project Structure

```
lease-a-car/
├── domain/                 # Domain layer (core business logic)
│   ├── api/               # Use case interfaces
│   ├── model/             # Domain models
│   ├── service/           # Domain services
│   └── spi/               # Repository interfaces
├── infra/                 # Infrastructure layer
│   ├── persistance/       # Database adapters
│   ├── rest/              # REST controllers
│   └── security/          # Security configuration
└── compose.yaml           # Docker services
```

### Running Tests

```bash
# Run all tests
mvn test

# Run domain tests only
mvn test -pl domain

# Run integration tests
mvn test -pl infra
```

### Building the Application

```bash
# Build all modules
mvn clean install

# Build specific module
mvn clean install -pl domain
mvn clean install -pl infra
```

### Database Migrations

The application uses Liquibase for database schema management. Migrations are located in:
```
infra/src/main/resources/db/changelog/migrations/
```

### Test Data

The application automatically loads test car data from `infra/src/main/resources/testdata.csv` on first startup.

## API Documentation

The only lacking part of this assignment is for now the addition of the use of Swagger. 

For detailed API documentation, you can use the provided HTTP files:

- `infra/src/test/http/car.http` - Car management examples
- `infra/src/test/http/customer.http` - Customer management examples

## Security

### JWT Token Structure

JWT tokens contain the following claims:
- `iss`: Issuer (https://idp.leaseacar.com)
- `sub`: Subject (user123)
- `email`: User email
- `roles`: Array of user roles
- `exp`: Expiration time (1 hour)

### Role-based Access Control

- **BROKER**: Can access customer and lease rate endpoints
- **LEASE_AGENT**: Can access car management endpoints
- **Unauthenticated**: Can only access health check endpoints

## Monitoring

The application includes Spring Boot Actuator for monitoring:

- Health check: `GET /actuator/health`
- Application info: `GET /actuator/info`
- Metrics: `GET /actuator/metrics`

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Ensure PostgreSQL is running: `docker-compose ps`
   - Check database logs: `docker-compose logs postgres`

2. **JWT Authentication Fails**
   - Verify the JWT token is valid and not expired
   - Check that the token has the correct roles
   - Ensure the Authorization header format is correct

3. **Application Won't Start**
   - Check Java version: `java -version`
   - Verify Maven installation: `mvn -version`
   - Check application logs for specific errors

### Logs

Application logs can be viewed with:
```bash
# Follow application logs
docker-compose logs -f infra

# View specific service logs
docker-compose logs postgres
```

## Contributing

1. Follow the Google Java Style Guide
2. Write unit tests for new features
3. Update documentation for API changes
4. Ensure all tests pass before submitting

## License

This project is part of a technical assignment for building a lease-a-car API.

---

# Assignment

The goal of this assignment is to build a simple first version of a **Lease-a-car API**. The **Lease-a-car API** should be built according the microservices principles.

#### What is a **microservice**?

Microservices are small, autonomous services that work together. Let's break that definition down a bit and consider the characteristics that make microservices different.

Below you see a generic architecture how you can built and assemble a microservice application.

![](assessment-architectuur.jpg)

#### Lease-a-car API

The **Lease-a-car API** is REST API which allows to maintain vehicle versions, customers and other data needed to service a broker.

The end-users of the **Lease-a-car API** are:

- Brokers which calculate the leaserate for a customer, and maintain customer data.
- Leasing company which maintains data to make a accurate calculation.

## Functional Requirements

The **Lease-a-car API** has the following _functional requirements_:

- You can maintain (add, change and delete) a customer. (Name, street, housenumber, zipcode, place, email, phonenumber)
- You can maintain basic cardata attributes
    - Make
    - Model
    - Version
    - Number of Doors
    - CO2-emission
    - Gross price
    - Nett price
- The leaserate is depending on the following parameters:
    - Mileage, the amount of kilometers on annual base
    - Duration of the contract in months
    - Interest rate w/ startdate
    - Nett price
- Leaserate = ((( mileage / 12 ) * duration ) / Nett price) + ((( Interest rate / 100 ) * Nett price) / 12 )
- Example calculation:
    - Mileage: 45000 km/yr
    - Duration: 60 mnths
    - Interest rate: 4.5%
    - Nett Price: € 63000
    - **Leaserate: € 239,76 per mnth**
- The broker and employees who keep track of the data must log into the API before any subsequent call can be made.
- The identity should be validated every call.

### Lease Rate

Let the monthly cost be defined as the sum of two components:

- The monthly amortized cost based on mileage,
- The monthly interest payment based on the nett price.

Given the following variables:

- $M$: Total mileage,
- $D$: Duration (in months)
- $P$: Nett price,
- $r$: Annual interest rate (as a percentage),

then the monthly cost $C$ is calculated as:

$$C = \left( \frac{\left( \frac{M}{12} \right) \cdot D}{P} \right) + \left( \frac{\left( \frac{r}{100} \right) \cdot P}{12} \right)$$

## Non-functional Requirements

- The **Lease-a-car API** is built using Java 8+ w/ Springboot 2.1.x
- Maintainability is favoured over performance. No complex performance optimizations should be needed.
  Another developer should be able to continue where you left off.
- It should contain service-2-service communication
- Add token-based security (oauth/jwt)
- A in-memory datastore can be used this first version.
- Document your code (javadoc)
- Write unit tests for your code.
- Use Google Java Style Guide [link](https://google.github.io/styleguide/javaguide.html)

## Bonus objectives

The following are not required, but can be seen as nice-to-have's:

- Use Swagger to document to REST API
- Store the data in a persistent datastore
- Make the service ready for containerization

## Deliverables

This assignment should be delivered in the following way:

- All code is pushed to a git-like (personal) repository (github/gitlab/bitbucket).
- Documentation is provided in the [README.md](README.md) on how the API works, and **how to run it**.
- Any information, (dummy)-data, files, and other assets that are needed to run this API, are provided in this repository.

## Tips and remarks

- Think of what you're building as a real **Product**. Think of your end-users and what they want.
- Choose a suitable data structure for modeling the car and customer data.
- Design your API in an intuitive way, design it according to the best practices of the API technology you choose
- Work in an agile way! You might not be able to implement all of the features for this assignment in the alotted time,
  so be smart in picking the features you work on first.