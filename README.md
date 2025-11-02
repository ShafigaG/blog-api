# Mini-Blog API

A RESTful blog API built with Spring Boot, featuring JWT-based authentication and secure endpoints. This application allows users to register, authenticate, and manage blog posts with role-based access control.

## 🚀 Features

- **User Management**
  - User registration with validation
  - User authentication with JWT tokens
  - Password encryption using BCrypt
  - Role-based access control (USER, ADMIN)

- **Post Management**
  - Create, read, update, and delete blog posts
  - Post associations with users
  - Full CRUD operations

- **Security**
  - JWT token-based authentication
  - Stateless session management
  - Password encryption
  - Protected API endpoints
  - Custom security configuration

- **Testing**
  - Comprehensive unit tests with Mockito
  - Controller tests with MockMvc
  - Service layer tests
  - Security component tests

## 📋 Tech Stack

- **Framework**: Spring Boot 3.5.5
- **Language**: Java 21
- **Database**: PostgreSQL
- **Security**: Spring Security with JWT (JJWT 0.12.3)
- **ORM**: Spring Data JPA / Hibernate
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Mapping**: ModelMapper 3.2.4
- **Validation**: Jakarta Validation

## 📦 Prerequisites

Before running this application, ensure you have the following installed:

- **Java 21** or higher
- **Maven 3.6+**
- **PostgreSQL 12+**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code) - optional

## 🔧 Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd miniblog-main
```

### 2. Database Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE miniblog;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/miniblog
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

**Option 1: Using Maven**
```bash
mvn spring-boot:run
```

**Option 2: Using the JAR file**
```bash
mvn clean package
java -jar target/mini-blog-0.0.1-SNAPSHOT.jar
```

**Option 3: Run from IDE**
- Open the project in your IDE
- Run `MiniBlogApplication.java`

The application will start on **http://localhost:8080**

## ⚙️ Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/miniblog
spring.datasource.username=postgres
spring.datasource.password=admin123

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT Configuration
jwt.secret=mySecretKeyForJWTTokenGenerationThatIsAtLeast512BitsLongForHS512AlgorithmToWorkProperlyAndSecurelyInProduction
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Security Configuration

- **Public Endpoints**:
  - `POST /api/auth/register` - User registration
  - `POST /api/auth/login` - User authentication
  - `POST /api/users` - User registration (alternative)

- **Protected Endpoints**:
  - All `/api/users/**` endpoints (except POST /api/users)
  - All `/api/posts/**` endpoints

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/shafigag/mb/
│   │   ├── config/
│   │   │   ├── ModelMapperConfig.java      # ModelMapper configuration
│   │   │   └── SecurityConfig.java          # Spring Security configuration
│   │   ├── controllers/
│   │   │   ├── AuthController.java          # Authentication endpoints
│   │   │   ├── PostController.java          # Post management endpoints
│   │   │   └── UserController.java          # User management endpoints
│   │   ├── data/
│   │   │   ├── dto/                         # Data Transfer Objects
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── CreatePostRequest.java
│   │   │   │   ├── CreateUserRequest.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   └── PostResponse.java
│   │   │   │   └── UserResponse.java
│   │   │   ├── entities/
│   │   │   │   ├── Post.java                # Post entity
│   │   │   │   ├── Role.java                # Role enum (USER, ADMIN)
│   │   │   │   └── User.java                # User entity (implements UserDetails)
│   │   │   └── repos/
│   │   │       ├── PostRepository.java      # Post repository interface
│   │   │       └── UserRepository.java       # User repository interface
│   │   ├── exceptions/
│   │   │   └── GlobalExceptionHandler.java  # Global exception handling
│   │   ├── security/
│   │   │   ├── CustomUserDetailsService.java # UserDetailsService implementation
│   │   │   ├── JwtAuthenticationFilter.java # JWT filter for requests
│   │   │   └── JwtTokenProvider.java         # JWT token utility
│   │   ├── services/
│   │   │   ├── AuthenticationService.java   # Authentication logic
│   │   │   ├── PostService.java             # Post business logic
│   │   │   └── UserService.java             # User business logic
│   │   └── MiniBlogApplication.java         # Main application class
│   └── resources/
│       └── application.properties           # Application configuration
└── test/
    └── java/com/shafigag/mb/
        ├── controllers/                      # Controller tests
        ├── security/                         # Security component tests
        └── services/                         # Service layer tests
```

## 🔌 API Endpoints

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "userName": "john_doe",
  "password": "password123"
}
```

**Response (201 Created)**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "userId": 1,
  "userName": "john_doe",
  "role": "USER"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "userName": "john_doe",
  "password": "password123"
}
```

**Response (200 OK)**: Same as registration response

### User Endpoints

All user endpoints require JWT authentication (except POST /api/users).

#### Get All Users
```http
GET /api/users
Authorization: Bearer {token}
```

#### Get User by ID
```http
GET /api/users/{id}
Authorization: Bearer {token}
```

#### Update User
```http
PUT /api/users/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "userName": "updated_name",
  "password": "newpassword123"
}
```

#### Delete User
```http
DELETE /api/users/{id}
Authorization: Bearer {token}
```

### Post Endpoints

All post endpoints require JWT authentication.

#### Create Post
```http
POST /api/posts
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "My First Post",
  "content": "This is the content of my blog post!",
  "userId": 1
}
```

**Response (201 Created)**:
```json
{
  "id": 1,
  "title": "My First Post",
  "content": "This is the content of my blog post!"
}
```

#### Get All Posts
```http
GET /api/posts
Authorization: Bearer {token}
```

#### Get Post by ID
```http
GET /api/posts/{id}
Authorization: Bearer {token}
```

#### Update Post
```http
PUT /api/posts/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Updated Title",
  "content": "Updated content",
  "userId": 1
}
```

#### Delete Post
```http
DELETE /api/posts/{id}
Authorization: Bearer {token}
```

## 🔐 Security

### Authentication Flow

1. **Registration/Login**: User provides credentials
2. **Token Generation**: Server generates JWT token
3. **Token Usage**: Client includes token in `Authorization: Bearer {token}` header
4. **Token Validation**: Server validates token on each request

### Password Security

- Passwords are encrypted using BCrypt
- Minimum password length: 6 characters
- Maximum password length: 50 characters

### JWT Configuration

- **Algorithm**: HS512
- **Expiration**: 24 hours (86400000 ms)
- **Secret Key**: Must be at least 64 bytes (512 bits)

### Role-Based Access

- **USER**: Default role for registered users
- **ADMIN**: Can be assigned for administrative access (future implementation)

## 🧪 Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run all controller tests
mvn test -Dtest="*ControllerTest"

# Run with coverage (if JaCoCo is configured)
mvn clean test jacoco:report
```

### Test Coverage

- **Service Layer**: 26 tests covering all CRUD operations
- **Controller Layer**: 18 tests with MockMvc
- **Security Components**: 10 tests for JWT and authentication
- **Total**: 54+ unit tests

### Test Structure

```
tests/
├── controllers/
│   ├── AuthControllerTest.java      # 4 tests
│   ├── PostControllerTest.java      # 7 tests
│   └── UserControllerTest.java      # 7 tests
├── security/
│   ├── CustomUserDetailsServiceTest.java  # 3 tests
│   └── JwtTokenProviderTest.java          # 7 tests
└── services/
    ├── AuthenticationServiceTest.java     # 6 tests
    ├── PostServiceTest.java              # 10 tests
    └── UserServiceTest.java              # 10 tests
```

## 📝 Validation Rules

### User Registration/Update
- **Username**: 5-25 characters, required
- **Password**: 6-50 characters, required

### Post Creation/Update
- **Title**: 1-140 characters, required
- **Content**: Required, no length limit
- **UserId**: Required, must exist in database

## 🛠️ Usage Examples

### Complete Workflow Example

1. **Register a new user**:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"userName":"john_doe","password":"password123"}'
```

2. **Login and get token**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userName":"john_doe","password":"password123"}'
```

3. **Create a post** (use token from step 2):
```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{"title":"My First Post","content":"Post content here","userId":1}'
```

4. **Get all posts**:
```bash
curl -X GET http://localhost:8080/api/posts \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Using HTTP Test File

The project includes `test-api.http` for easy testing with REST Client extensions in VS Code or IntelliJ IDEA.

## 🐛 Troubleshooting

### Common Issues

**1. Database Connection Error**
- Verify PostgreSQL is running
- Check database credentials in `application.properties`
- Ensure database `miniblog` exists

**2. Port Already in Use**
```properties
# Add to application.properties
server.port=8081
```

**3. 401 Unauthorized Errors**
- Verify JWT token is included in `Authorization` header
- Check token hasn't expired (24 hours default)
- Ensure token format is correct: `Bearer {token}`

**4. JWT Token Generation Error**
- Verify `jwt.secret` in `application.properties` is at least 64 characters
- Check JWT dependencies are correctly included in `pom.xml`

**5. Validation Errors**
- Ensure request body matches DTO validation constraints
- Check required fields are not null
- Verify field lengths are within limits

### Logs

Enable debug logging by adding to `application.properties`:
```properties
logging.level.com.shafigag.mb=DEBUG
logging.level.org.springframework.security=DEBUG
```

## 📚 Dependencies

### Core Dependencies
- `spring-boot-starter-web` - Web framework
- `spring-boot-starter-data-jpa` - JPA and Hibernate
- `spring-boot-starter-security` - Security framework
- `spring-boot-starter-validation` - Validation support

### Security Dependencies
- `jjwt-api`, `jjwt-impl`, `jjwt-jackson` - JWT handling

### Utility Dependencies
- `modelmapper` - Object mapping
- `postgresql` - PostgreSQL driver

### Testing Dependencies
- `spring-boot-starter-test` - Includes JUnit, Mockito, AssertJ

## 🗄️ Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    user_name VARCHAR(25) UNIQUE NOT NULL,
    password VARCHAR NOT NULL,
    role VARCHAR NOT NULL DEFAULT 'USER'
);
```

### Posts Table
```sql
CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(140) NOT NULL,
    content TEXT NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id)
);
```

> **Note**: Tables are created automatically by Hibernate (`ddl-auto=update`)

## 🚦 Status Codes

- `200 OK` - Successful GET, PUT requests
- `201 Created` - Successful POST requests (create)
- `204 No Content` - Successful DELETE requests
- `400 Bad Request` - Validation errors, bad input
- `401 Unauthorized` - Missing or invalid JWT token
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server errors

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👤 Author

**Shafigag**
- Project: Mini-Blog API
- Version: 0.0.1-SNAPSHOT

## 🙏 Acknowledgments

- Spring Boot Team for the excellent framework
- JJWT library for JWT implementation
- PostgreSQL community

---

**Built with ❤️ using Spring Boot**

