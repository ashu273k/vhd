# Spring Boot RESTful API Learning Documentation
## Vehicle Management Service (VHD)

---

## 📋 Table of Contents
1. [Project Overview](#project-overview)
2. [Key Concepts Learned](#key-concepts-learned)
3. [Architecture & Design Patterns](#architecture--design-patterns)
4. [Application Flow](#application-flow)
5. [Core Components Explained](#core-components-explained)
6. [Important Annotations](#important-annotations)
7. [Configuration Management](#configuration-management)
8. [Database Integration](#database-integration)
9. [API Versioning](#api-versioning)
10. [Best Practices Implemented](#best-practices-implemented)

---

## 🎯 Project Overview

**Project Name:** Vehicle Management Service (VHD)  
**Purpose:** Learning RESTful API development with Spring Boot and MongoDB  
**Tech Stack:**
- Spring Boot 4.0.1
- Java 21
- MongoDB (NoSQL Database)
- Maven (Build Tool)

**What This Project Does:**
This is a REST API service for managing vehicle data. It demonstrates how to build a complete CRUD application using Spring Boot with MongoDB as the database.

---

## 🧠 Key Concepts Learned

### 1. **Spring Boot Fundamentals**
- Auto-configuration and convention over configuration
- Dependency injection and Inversion of Control (IoC)
- Component scanning and bean management
- Embedded server (Tomcat) - no need for external server setup

### 2. **RESTful API Design**
- HTTP methods: GET, POST, PUT, DELETE
- Resource-based URL design (`/api/v1/vehicles`)
- Request/Response handling with JSON
- HTTP status codes and ResponseEntity

### 3. **Layered Architecture**
- **Separation of Concerns**: Each layer has a specific responsibility
- **Controller → Service → Repository pattern**
- Makes the code maintainable, testable, and scalable

### 4. **MongoDB Integration**
- NoSQL database usage with Spring Data MongoDB
- Document-based storage (no tables, but collections)
- MongoTemplate for custom queries
- Automatic ID generation

### 5. **Configuration Management**
- Externalized configuration using `application.yaml`
- Custom configuration properties with `@ConfigurationProperties`
- Environment-specific settings

---

## 🏗️ Architecture & Design Patterns

### Three-Tier Architecture

```
┌─────────────────────────────────────────────┐
│          PRESENTATION LAYER                 │
│  (Controllers - Handle HTTP Requests)       │
│  - VehicleControllerV1                      │
│  - AppController                            │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│          BUSINESS LOGIC LAYER               │
│  (Services - Business Rules & Logic)        │
│  - VehicleService                           │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────┐
│          DATA ACCESS LAYER                  │
│  (Repository - Database Operations)         │
│  - VehicleRepository                        │
└──────────────────┬──────────────────────────┘
                   │
                   ▼
            ┌──────────────┐
            │   MongoDB    │
            │  (Database)  │
            └──────────────┘
```

### Design Patterns Used

1. **Dependency Injection Pattern**
   - Using `@Autowired` to inject dependencies
   - Spring manages object creation and lifecycle

2. **Repository Pattern**
   - Abstracts data access logic
   - Separates business logic from database operations

3. **DTO Pattern** (Data Transfer Object)
   - Separate objects for request/response (VehicleRequestDTO, VehicleResponseDTO)
   - Decouples API layer from domain model

4. **Configuration Properties Pattern**
   - AppConfig class for managing application settings
   - Type-safe configuration

---

## 🔄 Application Flow

### Startup Flow
```
1. JVM starts → main() method in VhdApplication
2. @SpringBootApplication triggers:
   ├── Component Scanning (finds @Controller, @Service, @Repository)
   ├── Auto-configuration (MongoDB, Web MVC, etc.)
   └── Embedded Tomcat server starts on port 8082
3. Spring creates beans and injects dependencies
4. Application is ready to accept HTTP requests
```

### Request Flow (Example: GET all vehicles)

```
Client Request: GET http://localhost:8082/api/v1/vehicles/
                        │
                        ▼
┌───────────────────────────────────────────────────────┐
│ 1. VehicleControllerV1.getAllVehicles()              │
│    - @GetMapping("/") maps the request               │
│    - Controller receives the HTTP request             │
└───────────────┬───────────────────────────────────────┘
                │
                ▼
┌───────────────────────────────────────────────────────┐
│ 2. VehicleService.getAllVehicles()                   │
│    - Business logic layer (currently just delegates)  │
│    - Could add validation, transformation here        │
└───────────────┬───────────────────────────────────────┘
                │
                ▼
┌───────────────────────────────────────────────────────┐
│ 3. VehicleRepository.findAll()                       │
│    - Uses MongoTemplate.findAll(Vehicle.class)       │
│    - Executes MongoDB query                          │
└───────────────┬───────────────────────────────────────┘
                │
                ▼
┌───────────────────────────────────────────────────────┐
│ 4. MongoDB Database                                   │
│    - Queries "vehicles" collection                    │
│    - Returns documents                                │
└───────────────┬───────────────────────────────────────┘
                │
                ▼ (Response flows back up)
┌───────────────────────────────────────────────────────┐
│ 5. Controller returns List<Vehicle>                  │
│    - Spring Boot auto-converts to JSON               │
│    - HTTP 200 OK response sent to client             │
└───────────────────────────────────────────────────────┘
```

### POST Request Flow (Create Vehicle)

```
Client Request: POST http://localhost:8082/api/v1/vehicles
Body: {"brand": "Toyota", "model": "Camry", "year": "2024"}
                        │
                        ▼
1. Spring deserializes JSON → Vehicle object
                        │
                        ▼
2. VehicleControllerV1.saveVehicle(@RequestBody Vehicle vehicle)
                        │
                        ▼
3. VehicleService.saveVehicle(vehicle)
                        │
                        ▼
4. VehicleRepository.save(vehicle)
                        │
                        ▼
5. MongoTemplate.save(vehicle) → Stores in MongoDB
                        │
                        ▼
6. Response: Vehicle object with generated ID
                        │
                        ▼
7. Spring serializes → JSON → HTTP 200 OK
```

---

## 🔧 Core Components Explained

### 1. **VhdApplication.java** (Entry Point)

```java
@SpringBootApplication
public class VhdApplication {
    public static void main(String[] args) {
        SpringApplication.run(VhdApplication.class, args);
    }
}
```

**What it does:**
- Entry point of the application
- `@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`
- Starts Spring context and embedded server

---

### 2. **Vehicle.java** (Model/Entity)

```java
@Document(collection = "vehicles ")
public class Vehicle {
    @Id
    private String id;
    private String brand;
    private String model;
    private String year;
    // getters, setters, constructors
}
```

**Key Concepts:**
- **@Document**: Marks this as a MongoDB document
- **collection = "vehicles "**: Maps to MongoDB collection name
- **@Id**: Marks the primary key field (MongoDB auto-generates ObjectId)
- **POJO (Plain Old Java Object)**: Simple class with properties and accessors

---

### 3. **VehicleRepository.java** (Data Access Layer)

```java
@Repository
public class VehicleRepository {
    @Autowired
    private MongoTemplate mongoTemplate;
    
    public List<Vehicle> findAll() {
        return mongoTemplate.findAll(Vehicle.class);
    }
    
    public Vehicle findById(String id) {
        return mongoTemplate.findById(id, Vehicle.class);
    }
    
    public Vehicle save(Vehicle vehicle) {
        return mongoTemplate.save(vehicle);
    }
    
    public boolean deleteById(String id) {
        Query q = Query.query(Criteria.where("id").is(id));
        return mongoTemplate.remove(q, Vehicle.class).getDeletedCount()>0;
    }
    
    public List<Vehicle> findByBrand(String brand) {
        Query q = Query.query(Criteria.where("brand").is(brand));
        return mongoTemplate.find(q, Vehicle.class);
    }
}
```

**Key Concepts:**
- **@Repository**: Marks this as a data access component
- **MongoTemplate**: Spring's template for MongoDB operations
  - Provides CRUD operations
  - Allows custom queries
- **Query & Criteria**: Build MongoDB queries programmatically
- **Custom Queries**: `findByBrand()` shows how to create custom queries

**Why not Spring Data Repository Interface?**
- This project uses MongoTemplate for more control
- Could also use `interface VehicleRepository extends MongoRepository<Vehicle, String>`
- MongoTemplate gives you flexibility for complex queries

---

### 4. **VehicleService.java** (Business Logic Layer)

```java
@Service
public class VehicleService {
    @Autowired
    private VehicleRepository vehicleRepository;
    
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }
    
    public Vehicle getVehicleById(String id) {
        return vehicleRepository.findById(id);
    }
    
    public Vehicle saveVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }
}
```

**Key Concepts:**
- **@Service**: Marks this as a service component
- **Separation of Concerns**: Business logic goes here
- Currently delegates to repository, but could add:
  - Validation (check if brand is valid)
  - Business rules (price calculations, discounts)
  - Data transformation
  - Exception handling
  - Logging

---

### 5. **VehicleControllerV1.java** (API Layer)

```java
@Controller
@RequestMapping("/api/v1/vehicles")
public class VehicleControllerV1 {
    @Autowired
    private VehicleService vehicleService;
    
    @GetMapping("/")
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }
    
    @GetMapping("/{id}")
    private ResponseEntity<Vehicle> getVehicleById(@PathVariable String id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(vehicle);
    }
    
    @PostMapping()
    public ResponseEntity<Vehicle> saveVehicle(@RequestBody Vehicle vehicle) {
        Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);
        return ResponseEntity.ok(savedVehicle);
    }
}
```

**Key Concepts:**

1. **@Controller**: Marks this as a web controller (could use @RestController instead)
2. **@RequestMapping("/api/v1/vehicles")**: Base URL for all endpoints
3. **@GetMapping**, **@PostMapping**: Map HTTP methods to methods
4. **@PathVariable**: Extracts value from URL path
5. **@RequestBody**: Deserializes JSON to Java object
6. **ResponseEntity**: Allows controlling HTTP status code and headers

**API Endpoints:**
- `GET /api/v1/vehicles/` → Get all vehicles
- `GET /api/v1/vehicles/{id}` → Get vehicle by ID
- `POST /api/v1/vehicles` → Create a vehicle

---

### 6. **AppConfig.java** (Configuration Properties)

```java
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    private String name;
    private String version;
    private String description;
    private Maintainer maintainer = new Maintainer();
    
    // getters and setters
    
    public static class Maintainer {
        private String name;
        private String email;
        // getters and setters
    }
}
```

**Key Concepts:**
- **@Configuration**: Marks this as a configuration class
- **@ConfigurationProperties(prefix = "app")**: Binds to properties in application.yaml starting with "app"
- **Type-safe Configuration**: Better than using @Value for multiple related properties
- **Nested Configuration**: Maintainer class for nested properties

**Maps to application.yaml:**
```yaml
app:
  name: Vehicle Management Service API
  version: 1.0.0
  description: API for managing vehicles
  maintainer:
    email: ashu@gmail.com
    name: Ashu Kumar
```

---

### 7. **AppController.java** (Using Configuration)

```java
@RestController
@RequestMapping("/api")
public class AppController {
    @Autowired
    private AppConfig appConfig;
    
    @GetMapping("/info")
    public Map<String, Object> getAppInfo() {
        return Map.of(
            "name", appConfig.getName(),
            "description", appConfig.getDescription(),
            "version", appConfig.getVersion(),
            "maintainer", Map.of(
                "name", appConfig.getMaintainer().getName(),
                "email", appConfig.getMaintainer().getEmail()
            )
        );
    }
}
```

**Key Concepts:**
- **@RestController**: Combination of @Controller + @ResponseBody
- **Dependency Injection**: AppConfig is injected
- **Using Configuration**: Demonstrates how to use custom config in controllers
- Returns application metadata via API

---

## 📝 Important Annotations

### Class-Level Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@SpringBootApplication` | Entry point, enables auto-config & component scan | Main class |
| `@Controller` | Marks class as web controller | VehicleControllerV1 |
| `@RestController` | @Controller + @ResponseBody (returns JSON/XML) | AppController |
| `@Service` | Marks class as service (business logic) | VehicleService |
| `@Repository` | Marks class as repository (data access) | VehicleRepository |
| `@Configuration` | Marks class as configuration source | AppConfig |
| `@Document` | Marks class as MongoDB document | Vehicle |
| `@ConfigurationProperties` | Binds external config to POJO | AppConfig |

### Method-Level Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@GetMapping` | Maps HTTP GET requests | `@GetMapping("/vehicles")` |
| `@PostMapping` | Maps HTTP POST requests | `@PostMapping("/vehicles")` |
| `@PutMapping` | Maps HTTP PUT requests | For updates |
| `@DeleteMapping` | Maps HTTP DELETE requests | For deletions |
| `@RequestMapping` | Generic request mapping | `@RequestMapping("/api")` |

### Parameter Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@PathVariable` | Extracts from URL path | `/vehicles/{id}` |
| `@RequestBody` | Deserializes request body to object | JSON → Vehicle |
| `@RequestParam` | Extracts query parameter | `?brand=Toyota` |

### Field-Level Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@Autowired` | Dependency injection | Inject service into controller |
| `@Id` | Marks primary key field | MongoDB ID |

---

## ⚙️ Configuration Management

### application.yaml Structure

```yaml
# Spring Framework Settings
spring:
  application:
    name: vhd                        # Application name
  mongodb:
    uri: mongodb://localhost/vehicles # MongoDB connection

# Server Settings
server:
  port: 8082                          # Application runs on port 8082

# Custom Application Settings
app:
  name: Vehicle Management Service API
  version: 1.0.0
  description: API for managing vehicles
  maintainer:
    email: ashu@gmail.com
    name: Ashu Kumar
```

**Why YAML over Properties?**
- More readable for nested properties
- Supports complex hierarchies
- Better for microservices configuration

---

## 🗄️ Database Integration

### MongoDB Concepts

1. **NoSQL Database**
   - Document-based (JSON-like BSON format)
   - No fixed schema (flexible structure)
   - Collections instead of tables

2. **MongoTemplate vs Spring Data Repository**

   **MongoTemplate (What you used):**
   ```java
   mongoTemplate.findAll(Vehicle.class)
   mongoTemplate.save(vehicle)
   Query q = Query.query(Criteria.where("brand").is("Toyota"));
   mongoTemplate.find(q, Vehicle.class)
   ```
   
   **Alternative: Spring Data Repository Interface:**
   ```java
   public interface VehicleRepository extends MongoRepository<Vehicle, String> {
       List<Vehicle> findByBrand(String brand);
   }
   ```
   
   **Your choice (MongoTemplate) is better when:**
   - Need complex queries
   - Want full control
   - Learning MongoDB operations in detail

3. **How Data is Stored**
   ```json
   {
     "_id": "507f1f77bcf86cd799439011",
     "brand": "Toyota",
     "model": "Camry",
     "year": "2024",
     "_class": "com.ashu.vhd.models.Vehicle"
   }
   ```

---

## 🔢 API Versioning

### Why Version APIs?

You have two controller packages: `v1` and `v2`

```
controller/
├── v1/
│   └── VehicleControllerV1.java
└── v2/
    └── VehicleControllerV2.java
```

**Benefits:**
- **Backward Compatibility**: Old clients keep working with v1
- **New Features**: Add v2 with improvements without breaking v1
- **Migration Path**: Gradually move clients from v1 to v2

**URL Structure:**
- V1: `/api/v1/vehicles`
- V2: `/api/v2/vehicles` (when implemented)

**Real-world Example:**
- V1: Returns basic vehicle info
- V2: Returns vehicle + owner info + maintenance history

---

## ✅ Best Practices Implemented

### 1. **Layered Architecture**
✅ Separation of Controller, Service, Repository  
✅ Each layer has single responsibility

### 2. **Dependency Injection**
✅ Using @Autowired for loose coupling  
✅ Spring manages object lifecycle

### 3. **RESTful URL Design**
✅ Resource-based URLs (`/vehicles` not `/getVehicles`)  
✅ HTTP methods for actions (GET, POST, not URLs)

### 4. **Configuration Externalization**
✅ Settings in application.yaml  
✅ Type-safe config with @ConfigurationProperties

### 5. **API Versioning**
✅ Separate packages for v1, v2  
✅ Allows backward compatibility

### 6. **Use of DTOs** (Prepared but not yet used)
✅ VehicleRequestDTO, VehicleResponseDTO exist  
✅ Ready for separating API contract from domain model

---

## 🚀 Areas for Enhancement

### 1. **Implement DTOs**
Currently returning `Vehicle` entity directly. Better approach:

```java
// Request DTO
public class VehicleRequestDTO {
    private String brand;
    private String model;
    private String year;
}

// Response DTO
public class VehicleResponseDTO {
    private String id;
    private String brand;
    private String model;
    private String year;
    private LocalDateTime createdAt;
}

// In Controller
@PostMapping()
public ResponseEntity<VehicleResponseDTO> saveVehicle(@RequestBody VehicleRequestDTO dto) {
    Vehicle vehicle = convertToEntity(dto);
    Vehicle saved = vehicleService.saveVehicle(vehicle);
    return ResponseEntity.ok(convertToDTO(saved));
}
```

### 2. **Exception Handling**
Add global exception handler:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(ex.getMessage()));
    }
}
```

### 3. **Validation**
Add validation annotations:

```java
public class VehicleRequestDTO {
    @NotBlank(message = "Brand is required")
    private String brand;
    
    @NotBlank(message = "Model is required")
    private String model;
    
    @Pattern(regexp = "\\d{4}", message = "Year must be 4 digits")
    private String year;
}

// In Controller
public ResponseEntity<Vehicle> saveVehicle(@Valid @RequestBody VehicleRequestDTO dto) {
    // ...
}
```

### 4. **Complete CRUD Operations**
Implement UPDATE and DELETE in service:

```java
public Vehicle updateVehicle(String id, Vehicle vehicle) {
    vehicle.setId(id);
    return vehicleRepository.save(vehicle);
}

public boolean deleteVehicle(String id) {
    return vehicleRepository.deleteById(id);
}
```

### 5. **Add PUT and DELETE Endpoints**
```java
@PutMapping("/{id}")
public ResponseEntity<Vehicle> updateVehicle(@PathVariable String id, 
                                             @RequestBody Vehicle vehicle) {
    Vehicle updated = vehicleService.updateVehicle(id, vehicle);
    return ResponseEntity.ok(updated);
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteVehicle(@PathVariable String id) {
    vehicleService.deleteVehicle(id);
    return ResponseEntity.noContent().build();
}
```

### 6. **Pagination & Filtering**
For large datasets:

```java
@GetMapping("/")
public Page<Vehicle> getAllVehicles(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size) {
    return vehicleService.getAllVehicles(page, size);
}
```

### 7. **Logging**
Add logging for debugging:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class VehicleService {
    private static final Logger log = LoggerFactory.getLogger(VehicleService.class);
    
    public Vehicle saveVehicle(Vehicle vehicle) {
        log.info("Saving vehicle: {}", vehicle);
        return vehicleRepository.save(vehicle);
    }
}
```

---

## 🧪 Testing the API

### Using cURL

**Get all vehicles:**
```bash
curl http://localhost:8082/api/v1/vehicles/
```

**Get vehicle by ID:**
```bash
curl http://localhost:8082/api/v1/vehicles/507f1f77bcf86cd799439011
```

**Create a vehicle:**
```bash
curl -X POST http://localhost:8082/api/v1/vehicles \
  -H "Content-Type: application/json" \
  -d '{"brand":"Toyota","model":"Camry","year":"2024"}'
```

**Get app info:**
```bash
curl http://localhost:8082/api/info
```

---

## 📚 Key Takeaways

### What You Learned:

1. **Spring Boot Ecosystem**
   - How Spring Boot simplifies Java development
   - Auto-configuration and convention over configuration
   - Embedded server - no need for separate Tomcat

2. **REST API Development**
   - How to design RESTful endpoints
   - HTTP methods and status codes
   - Request/Response handling with JSON

3. **Dependency Injection**
   - How Spring manages objects (beans)
   - @Autowired for automatic wiring
   - Benefits: loose coupling, testability

4. **Layered Architecture**
   - Controller → Service → Repository pattern
   - Why separation of concerns matters
   - Making code maintainable and scalable

5. **MongoDB Integration**
   - NoSQL database concepts
   - MongoTemplate for database operations
   - Document-based data modeling

6. **Configuration Management**
   - Externalizing configuration
   - Type-safe configuration with @ConfigurationProperties
   - YAML for hierarchical config

7. **API Versioning**
   - Why versioning is important
   - How to structure versioned APIs
   - Backward compatibility

---

## 🎓 Revision Checklist

When revising, make sure you can answer:

- [ ] What is the purpose of each layer (Controller, Service, Repository)?
- [ ] How does a request flow through the application?
- [ ] What is dependency injection and why is it useful?
- [ ] What's the difference between @Controller and @RestController?
- [ ] How does MongoTemplate work?
- [ ] What is @ConfigurationProperties used for?
- [ ] Why use DTOs instead of entities in API responses?
- [ ] How does API versioning work?
- [ ] What HTTP methods are used for CRUD operations?
- [ ] How does Spring Boot auto-configure MongoDB?

---

## 🔗 Related Spring Boot Concepts

### Not Yet in This Project (Future Learning):
- Spring Security (Authentication & Authorization)
- Spring Data JPA (for SQL databases)
- Spring Boot Actuator (Monitoring & Health checks)
- Exception Handling with @ControllerAdvice
- Validation with Bean Validation API
- Unit Testing with JUnit & Mockito
- Integration Testing
- Swagger/OpenAPI for API documentation
- Caching with Spring Cache
- Async processing with @Async
- Scheduling with @Scheduled
- Message queues (RabbitMQ, Kafka)

---

## 📖 Quick Reference

### Project Structure Pattern
```
src/main/java/com/ashu/vhd/
├── VhdApplication.java          # Entry point
├── config/                      # Configuration classes
│   └── AppConfig.java
├── controller/                  # REST controllers
│   ├── AppController.java
│   └── v1/VehicleControllerV1.java
├── dto/                         # Data Transfer Objects
│   ├── VehicleRequestDTO.java
│   └── VehicleResponseDTO.java
├── models/                      # Domain entities
│   └── Vehicle.java
├── repository/                  # Data access layer
│   └── VehicleRepository.java
└── service/                     # Business logic
    └── VehicleService.java
```

### Common Annotations Quick Reference
```java
// Spring Stereotypes
@SpringBootApplication  // Main class
@Controller            // Web controller
@RestController       // REST controller (returns JSON)
@Service              // Business logic
@Repository           // Data access
@Configuration        // Configuration class

// Request Mapping
@RequestMapping("/api")
@GetMapping("/vehicles")
@PostMapping("/vehicles")
@PutMapping("/vehicles/{id}")
@DeleteMapping("/vehicles/{id}")

// Parameters
@PathVariable String id
@RequestBody Vehicle vehicle
@RequestParam String brand

// MongoDB
@Document(collection = "vehicles")
@Id

// Configuration
@ConfigurationProperties(prefix = "app")

// Dependency Injection
@Autowired
```

---

**Remember:** This project is a solid foundation for understanding Spring Boot and REST API development. Each component works together to create a complete, working application. Keep experimenting and adding features to deepen your understanding!

**Next Steps:**
1. Implement the TODO items (update, delete methods)
2. Add proper exception handling
3. Implement DTOs in controllers
4. Add validation
5. Write unit tests
6. Add Swagger documentation

Happy Learning! 🚀
