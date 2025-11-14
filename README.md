# Employee Management Demo - Spring Boot Application

A comprehensive Spring Boot application demonstrating CRUD operations for Employee and Library entities with Spring Security, in-memory H2 database, comprehensive logging, and extensive JUnit tests.

## Features

- **Java 1.8 Compatible**: Built with Java 1.8 compatibility
- **CRUD Operations**: Full CRUD (Create, Read, Update, Delete) operations for Employee and Library entities
- **Spring Security**: Basic Authentication with in-memory user management
- **H2 Database**: In-memory database for transactions and data persistence
- **REST API**: Clean REST API endpoints with proper HTTP status codes
- **Logging**: SLF4J with Logback for comprehensive application logging
- **JUnit Tests**: Comprehensive test suite covering repositories, services, and controllers
- **Proper Architecture**: Well-organized folder structure following Spring Boot best practices

## Project Structure

```
SpringBootDemo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/employee/demo/
│   │   │       ├── entity/
│   │   │       │   ├── Employee.java
│   │   │       │   └── Library.java
│   │   │       ├── repository/
│   │   │       │   ├── EmployeeRepository.java
│   │   │       │   └── LibraryRepository.java
│   │   │       ├── service/
│   │   │       │   ├── EmployeeService.java
│   │   │       │   └── LibraryService.java
│   │   │       ├── controller/
│   │   │       │   ├── EmployeeController.java
│   │   │       │   └── LibraryController.java
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java
│   │   │       └── EmployeeDemoApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── logback-spring.xml
│   └── test/
│       └── java/
│           └── com/employee/demo/
│               ├── EmployeeRepositoryTest.java
│               ├── EmployeeServiceTest.java
│               ├── EmployeeControllerTest.java
│               ├── LibraryRepositoryTest.java
│               ├── LibraryServiceTest.java
│               └── LibraryControllerTest.java
└── pom.xml
```

## Entities

### Employee Entity
- **id**: Long (Primary Key, Auto-generated)
- **name**: String (Required)
- **number**: String (Required, Unique)
- **address**: String (Required)
- **createdAt**: Long (Auto-set)
- **updatedAt**: Long (Auto-set)

### Library Entity
- **id**: Long (Primary Key, Auto-generated)
- **bookId**: String (Required, Unique)
- **name**: String (Required)
- **author**: String (Required)
- **createdAt**: Long (Auto-set)
- **updatedAt**: Long (Auto-set)

## Security

### Authentication
- **Type**: Basic Authentication
- **Framework**: Spring Security

### Default Users
| Username | Password | Role |
|----------|----------|------|
| user | password | ROLE_USER |
| admin | admin | ROLE_ADMIN, ROLE_USER |

### Configuration
- CSRF protection is disabled for API testing
- H2 Console is accessible without authentication for debugging
- All API endpoints require authentication

## Prerequisites

- Java 1.8 or higher
- Maven 3.6.0 or higher
- Any IDE (IntelliJ IDEA, Eclipse, VS Code, etc.)

## Dependencies

- Spring Boot 2.7.14
- Spring Web
- Spring Data JPA
- Spring Security
- H2 Database
- Lombok (Reduces boilerplate code)
- Spring Boot Test (Includes JUnit 5, Mockito)

## Installation and Setup

### 1. Clone or Download the Project
```bash
cd SpringBootDemo
```

### 2. Build the Project
```bash
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Base URL
```
http://localhost:8080/api
```

### Employee Endpoints

#### Get All Employees
```
GET /api/employees
```
**Response**: List of all employees

#### Get Employee by ID
```
GET /api/employees/{id}
```
**Response**: Employee details or 404 if not found

#### Get Employee by Number
```
GET /api/employees/number/{number}
```
**Response**: Employee details or 404 if not found

#### Create Employee
```
POST /api/employees
Content-Type: application/json

{
  "name": "John Doe",
  "number": "EMP001",
  "address": "123 Main Street"
}
```
**Response**: Created employee with 201 status code

#### Update Employee
```
PUT /api/employees/{id}
Content-Type: application/json

{
  "name": "Jane Doe",
  "number": "EMP001",
  "address": "456 Oak Street"
}
```
**Response**: Updated employee or 404 if not found

#### Delete Employee
```
DELETE /api/employees/{id}
```
**Response**: Success message or 404 if not found

#### Get Employee Count
```
GET /api/employees/count/total
```
**Response**: Total number of employees

### Library Endpoints

#### Get All Books
```
GET /api/library
```
**Response**: List of all books

#### Get Book by ID
```
GET /api/library/{id}
```
**Response**: Book details or 404 if not found

#### Get Book by BookId
```
GET /api/library/bookid/{bookId}
```
**Response**: Book details or 404 if not found

#### Add Book
```
POST /api/library
Content-Type: application/json

{
  "bookId": "BOOK001",
  "name": "Spring Boot Guide",
  "author": "John Doe"
}
```
**Response**: Added book with 201 status code

#### Update Book
```
PUT /api/library/{id}
Content-Type: application/json

{
  "bookId": "BOOK001",
  "name": "Advanced Spring Boot",
  "author": "Jane Smith"
}
```
**Response**: Updated book or 404 if not found

#### Delete Book
```
DELETE /api/library/{id}
```
**Response**: Success message or 404 if not found

#### Get Book Count
```
GET /api/library/count/total
```
**Response**: Total number of books

## Testing with cURL

### Example 1: Create Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"name":"John Doe","number":"EMP001","address":"123 Main St"}'
```

### Example 2: Get All Employees
```bash
curl -X GET http://localhost:8080/api/employees \
  -u user:password
```

### Example 3: Add Book
```bash
curl -X POST http://localhost:8080/api/library \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"bookId":"BOOK001","name":"Spring Boot","author":"John Doe"}'
```

## Testing with Postman

1. **Create a new request in Postman**
2. **Set Authorization**:
   - Type: Basic Auth
   - Username: `user`
   - Password: `password`
3. **Set URL**: `http://localhost:8080/api/employees`
4. **Set Method**: GET, POST, PUT, DELETE as needed
5. **Set Body** (for POST/PUT): JSON format with employee/book details

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=EmployeeRepositoryTest
```

### Run Tests with Coverage
```bash
mvn clean test jacoco:report
```

## Test Coverage

The project includes comprehensive test cases:

- **Repository Tests**: Test database operations
  - `EmployeeRepositoryTest.java`
  - `LibraryRepositoryTest.java`

- **Service Tests**: Test business logic
  - `EmployeeServiceTest.java`
  - `LibraryServiceTest.java`

- **Controller Tests**: Test REST API endpoints
  - `EmployeeControllerTest.java`
  - `LibraryControllerTest.java`

## Logging

### Configuration
- **File**: `logback-spring.xml`
- **Log File Location**: `logs/application.log`
- **Console Output**: Enabled
- **Log Level**: 
  - `DEBUG` for `com.employee.demo`
  - `INFO` for Spring Framework
  - `INFO` for Root logger

### Log Format
```
yyyy-MM-dd HH:mm:ss.SSS [ThreadName] LEVEL LoggerName - Message
```

### View Logs
```bash
# View live logs
tail -f logs/application.log

# View logs on Windows
Get-Content -Path .\logs\application.log -Wait
```

## Database Access

### H2 Console
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (leave empty)

### Tables
- `EMPLOYEES`: Stores employee records
- `LIBRARIES`: Stores book records

## Configuration Files

### application.yml
- Server port: 8080
- Context path: /api
- JPA auto DDL: create-drop (recreates on restart)
- H2 console enabled

### logback-spring.xml
- Console appender with colored output
- File appender with rolling policy
- Max file size: 10MB
- Max history: 30 days
- Total cap: 1GB

## Development Notes

### Technology Stack
- **Framework**: Spring Boot 2.7.14
- **Language**: Java 1.8
- **Database**: H2 (In-memory)
- **Authentication**: Spring Security
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Build Tool**: Maven
- **Logging**: SLF4J + Logback
- **Utilities**: Lombok

### Code Standards
- **Package Structure**: Organized by feature (entity, repository, service, controller, config)
- **Naming Conventions**: Follow Java naming conventions
- **Documentation**: JavaDoc comments for public methods
- **Error Handling**: Proper exception handling with meaningful messages
- **Logging**: Comprehensive logging at each layer

### Best Practices Implemented
- ✅ Separation of Concerns (entity, repository, service, controller)
- ✅ Dependency Injection using Spring
- ✅ Transaction Management with @Transactional
- ✅ RESTful API design
- ✅ Comprehensive logging
- ✅ Input validation and error handling
- ✅ Unit and Integration tests
- ✅ Security with Spring Security
- ✅ In-memory database for isolation

## Troubleshooting

### Port 8080 Already in Use
```bash
# Change port in application.yml
server:
  port: 8081
```

### Tests Failing with "User already exists"
This is normal if tests are run multiple times. H2 database recreates on restart.

### H2 Console Not Accessible
Ensure H2 console is enabled in `application.yml`:
```yaml
spring:
  h2:
    console:
      enabled: true
```

## Future Enhancements

- [ ] Add pagination and sorting to list endpoints
- [ ] Implement JWT authentication
- [ ] Add validation constraints
- [ ] Implement caching with Redis
- [ ] Add OpenAPI/Swagger documentation
- [ ] Implement audit logging
- [ ] Add role-based access control (RBAC)
- [ ] Implement API versioning

## License

This project is open source and available under the MIT License.

## Author

Spring Boot Demo Application

## Support

For issues or questions, please refer to the test classes and comments in the source code for usage examples.

---

**Version**: 1.0.0  
**Last Updated**: November 2025  
**Java Version**: 1.8  
**Spring Boot Version**: 2.7.14
