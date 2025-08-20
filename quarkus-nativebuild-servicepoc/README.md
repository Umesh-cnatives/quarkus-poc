# Quarkus Employee Service Project

This project consists of two Quarkus Maven modules:

## 1. employeedto-lib (Quarkus Library Module)
- **Purpose**: Contains DTO classes for Employee data transfer
- **Content**: Only plain Java classes (EmployeeDTO with id, name, role, salary)
- **Packaging**: JAR file to be used as a dependency
- **No REST endpoints**: Pure library module

## 2. employee-service (Quarkus Main Service)
- **Purpose**: Main REST service with CRUD operations for Employee entities
- **Dependencies**: Uses employeedto-lib as a Maven dependency
- **Features**: 
  - CRUD REST endpoints for Employee management
  - In-memory repository
  - Uses EmployeeDTO from the library for request/response payloads
  - Optimized for small memory footprint and fast startup
  - Native image support with container builds

## Project Structure
```
quarkus-service-works/
├── employeedto-lib/          # DTO library module
│   ├── src/main/java/com/employeeDto/lib/
│   │   └── EmployeeDTO.java  # Employee DTO class
│   └── pom.xml
└── employee-service/          # Main service module
    ├── src/main/java/com/employee/service/
    │   ├── Employee.java           # Employee entity
    │   ├── EmployeeDTO.java        # Employee DTO (from library)
    │   ├── EmployeeRepository.java # In-memory repository
    │   ├── EmployeeResource.java   # REST endpoints
    │   └── StartupListener.java    # Startup monitoring
    ├── src/main/resources/
    │   └── application.properties  # Optimized configuration
    └── pom.xml
```

## Prerequisites
- Java 21+ (A GraalVM distribution is required for native builds)
- Maven 3.8+
- Docker (for container-based native builds on Linux)
- Microsoft C++ Build Tools (for native builds on Windows)

## Comprehensive Build and Run Guide

This guide provides detailed instructions for building and running the service in different modes on both Windows and Linux environments.

### Step 1: Build the `employeedto-lib` (Required for all modes)

This library must be built and installed into your local Maven repository before building the main service.

```bash
cd employeedto-lib
mvn clean install
```

### Step 2: Running the `employee-service`

You can run the main service in three different ways:

#### 1. Development Mode (Live Reload)

This is the best mode for development, as it provides live reloading of your code.

```bash
cd employee-service
./mvnw.cmd quarkus:dev
```

#### 2. JVM Mode (Runnable JAR)

This mode packages the application as a standard runnable JAR that runs on the Java Virtual Machine.

**Build the JAR:**
```bash
cd employee-service
./mvnw.cmd package
```

**Run the JAR:**
```bash
java -jar target/quarkus-app/quarkus-run.jar
```

#### 3. Native Executable Mode

This mode compiles the application into a platform-specific native executable with the fastest startup time and lowest memory usage.

##### **A. Building and Running on Windows**

Building a native executable on Windows requires a specific setup.

**Prerequisites for Windows Native Build:**

1.  **Install Microsoft C++ Build Tools:**
    *   Download and install the [Build Tools for Visual Studio](https://visualstudio.microsoft.com/downloads/#build-tools-for-visual-studio-2022).
    *   During installation, you **must** select the "**Desktop development with C++**" workload.

2.  **Install GraalVM for Windows:**
    *   Download and extract [GraalVM for Java 21](https://www.graalvm.org/downloads/) for Windows (e.g., to `C:\Program Files\graalvm-jdk-21`).

**Build and Run Steps:**

1.  **Open the Correct Command Prompt:**
    *   You must use the **x64 Native Tools Command Prompt**. Search for "x64 Native Tools Command Prompt for VS 2022" in the Start Menu and **Run as administrator**.

2.  **Navigate to the Project Directory:**
    ```cmd
    cd /d D:\quarkus-service-works\employee-service
    ```

3.  **Set `JAVA_HOME` to GraalVM:**
    ```cmd
    set JAVA_HOME=C:\Program Files\graalvm-jdk-21.0.8+12.1
    ```

4.  **Build the Native Executable:**
    ```cmd
    .\mvnw.cmd package -Pnative-windows
    ```

5.  **Run the Executable:**
    ```cmd
    .\target\employee-service-1.0.0-SNAPSHOT-runner.exe
    ```

##### **B. Building and Running on Linux (e.g., GCP, Ubuntu)**

For Linux, the project is configured to build the native executable inside a Docker container, which simplifies dependencies.

**Prerequisites for Linux Native Build:**

*   **Docker**: Ensure Docker is installed and running.

**Build and Run Steps:**

1.  **Build the Native Executable (Container Build):**
    *   The `native` profile in `pom.xml` is configured for a container-based build on Linux.
    ```bash
    cd employee-service
    ./mvnw package -Pnative
    ```
    *   This command will pull a builder image and create a Linux executable inside the `target/` directory.

2.  **Run the Executable:**
    ```bash
    ./target/employee-service-1.0.0-SNAPSHOT-runner
    ```

**Note on GCP Deployment:** When deploying to a Linux environment like a GCP VM, you can either build the native executable directly on the VM (if it has Docker installed) using the steps above or build it locally and transfer the executable to the VM.

## API Endpoints

The service provides the following REST endpoints:

- `GET /api/employees` - Get all employees
- `GET /api/employees/{id}` - Get employee by ID
- `GET /api/employees/role/{role}` - Get employees by role
- `POST /api/employees` - Create new employee
- `PUT /api/employees/{id}` - Update employee
- `DELETE /api/employees/{id}` - Delete employee
- `GET /api/employees/count` - Get employee count

## Sample API Usage

### Create Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "role": "Software Engineer",
    "salary": 75000
  }'
```

### Get All Employees
```bash
curl http://localhost:8080/api/employees
```

### Get Employee by ID
```bash
curl http://localhost:8080/api/employees/1
```

## Performance Features

### Memory Optimization
- Heap size limited to 128MB max, 64MB min
- G1 garbage collector for better performance
- Unused bean removal enabled

### Fast Startup
- Optimized Quarkus configuration
- Minimal dependencies
- Fast JVM startup with small memory footprint

### Native Image Support
- Container-based native builds enabled
- Micro image for smaller binary size
- Native profile for easy native builds

## Monitoring

The service automatically logs:
- JVM memory usage (heap + non-heap)
- Startup time and JVM uptime
- Memory efficiency metrics
- System information (JVM version, processors)

## Development

### Live Reload
The service supports live reload during development:
- Password: `changeit`
- URL: `http://localhost:8080`

### Testing
```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Run native tests
mvn verify -Pnative
```

## Docker Support

The project includes Dockerfiles for different deployment scenarios:
- `Dockerfile.jvm` - JVM-based deployment
- `Dockerfile.native` - Native image deployment
- `Dockerfile.native-micro` - Micro native image deployment

## Performance Comparison

This Quarkus service is optimized to provide:
- **Fast startup**: Similar to Go applications
- **Low memory footprint**: Minimal heap usage
- **High performance**: Native image support
- **Developer experience**: Live reload and fast feedback

The service achieves Go-like performance characteristics while maintaining Java's enterprise features and ecosystem.
