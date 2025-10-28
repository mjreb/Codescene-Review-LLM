# Agent Application MVP

A Java-based intelligent agent application implementing the ReAct (Reasoning and Acting) pattern. Built with Spring Boot 3.x and following Clean Architecture principles.

## Overview

The Agent Application provides a flexible framework for creating conversational agents that can reason about tasks and take actions using various tools and LLM providers. The system implements the ReAct pattern, where agents alternate between reasoning about problems and acting upon the world to solve them.

## Features

- **ReAct Pattern Implementation**: Core reasoning and acting cycle
- **Multi-LLM Provider Support**: OpenAI, Ollama, and extensible provider framework
- **Tool Integration Framework**: Extensible tool system with basic tools (Calculator, File Operations, Web Search)
- **REST API**: Comprehensive REST API with OpenAPI documentation
- **Configuration Management**: Environment-specific configuration with runtime updates
- **Health Monitoring**: Comprehensive health checks and metrics
- **Token Tracking**: Real-time token usage monitoring and analytics
- **Memory Management**: In-memory conversation and message storage

## Technology Stack

- **Java 17**: Latest LTS version
- **Spring Boot 3.x**: Application framework
- **Maven**: Build and dependency management
- **Docker**: Containerization
- **Kubernetes**: Container orchestration (optional)
- **Ollama**: Local LLM provider for development
- **OpenAI**: Cloud LLM provider for production

## Project Structure

```
agent-application/
├── src/main/java/com/agentapp/
│   ├── domain/                    # Domain layer
│   │   ├── entity/               # Domain entities
│   │   ├── valueobject/          # Value objects
│   │   ├── service/              # Domain services
│   │   └── event/                # Domain events
│   ├── application/              # Application layer
│   │   ├── service/              # Application services
│   │   ├── port/                 # Port interfaces
│   │   └── dto/                  # Data transfer objects
│   ├── infrastructure/           # Infrastructure layer
│   │   ├── adapter/              # External adapters
│   │   ├── repository/           # Repository implementations
│   │   └── config/               # Configuration classes
│   └── presentation/             # Presentation layer
│       ├── controller/           # REST controllers
│       ├── dto/                  # API DTOs
│       └── exception/            # Exception handlers
├── src/test/                     # Test code
├── src/main/resources/           # Configuration files
├── docker/                       # Docker configurations
├── k8s/                         # Kubernetes manifests
└── docs/                        # Documentation
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.8 or higher
- Docker and Docker Compose
- Ollama (for local LLM testing)

### Running Locally

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd agent-application
   ```

2. **Start Ollama (for local LLM)**
   ```bash
   # Install Ollama (if not already installed)
   # Visit https://ollama.ai for installation instructions
   
   # Pull a model (e.g., llama2)
   ollama pull llama2
   
   # Start Ollama server
   ollama serve
   ```

3. **Run the application**
   ```bash
   # Using Maven
   mvn spring-boot:run
   
   # Or using Docker Compose
   docker-compose up
   ```

4. **Access the application**
   - API: http://localhost:8080/api/v1
   - Health Check: http://localhost:8081/actuator/health
   - API Documentation: http://localhost:8080/api/v1/swagger-ui.html

### Running with Docker

1. **Build and run with Docker Compose**
   ```bash
   docker-compose up --build
   ```

2. **Access the application**
   - API: http://localhost:8080/api/v1
   - Ollama: http://localhost:11434

## API Endpoints

### Conversations
- `POST /api/v1/conversations` - Start a new conversation
- `GET /api/v1/conversations` - List all conversations
- `GET /api/v1/conversations/{id}` - Get conversation details
- `DELETE /api/v1/conversations/{id}` - Delete conversation

### Messages
- `POST /api/v1/conversations/{id}/messages` - Send message
- `GET /api/v1/conversations/{id}/messages` - Get messages
- `GET /api/v1/messages/{id}` - Get message details
- `PUT /api/v1/messages/{id}` - Update message
- `DELETE /api/v1/messages/{id}` - Delete message

### Configuration
- `GET /api/v1/config` - Get configuration
- `PUT /api/v1/config` - Update configuration
- `POST /api/v1/config/refresh` - Refresh configuration
- `GET /api/v1/config/validation` - Validate configuration

### Health & Monitoring
- `GET /api/v1/health` - Basic health check
- `GET /api/v1/health/detailed` - Detailed health status
- `GET /api/v1/health/readiness` - Readiness probe
- `GET /api/v1/health/liveness` - Liveness probe
- `GET /api/v1/metrics/performance` - Performance metrics
- `GET /api/v1/metrics/usage` - Usage metrics
- `GET /api/v1/metrics/tokens` - Token usage metrics

## Configuration

The application supports multiple environments with different configurations:

- **Development** (`dev`): Local development with Ollama
- **Test** (`test`): Testing with mock services
- **Production** (`prod`): Production with OpenAI and full monitoring

### Environment Variables

Key environment variables for production:

```bash
# LLM Provider
LLM_PROVIDER_TYPE=OPENAI
LLM_PROVIDER_API_KEY=your-openai-api-key
LLM_PROVIDER_BASE_URL=https://api.openai.com/v1
LLM_PROVIDER_MODEL=gpt-3.5-turbo

# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/agentdb
DATABASE_USERNAME=agentuser
DATABASE_PASSWORD=agentpass

# Security
JWT_SECRET=your-jwt-secret-key
```

## Development

### Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Run integration tests
mvn verify
```

### Code Quality

```bash
# Check code style
mvn checkstyle:check

# Run static analysis
mvn spotbugs:check

# Generate test coverage report
mvn jacoco:report
```

### Building

```bash
# Build application
mvn clean package

# Build Docker image
docker build -t agent-application:latest .

# Run Docker image
docker run -p 8080:8080 -p 8081:8081 agent-application:latest
```

## Architecture

The application follows Clean Architecture principles with clear separation of concerns:

- **Domain Layer**: Core business logic and entities
- **Application Layer**: Use cases and application services
- **Infrastructure Layer**: External integrations and data access
- **Presentation Layer**: REST API and user interface

### ReAct Pattern

The ReAct pattern is implemented with the following components:

1. **ReActOrchestrator**: Coordinates reasoning and acting cycles
2. **ReasoningEngine**: Handles the reasoning phase
3. **ActingEngine**: Handles the acting phase
4. **Tool Integration**: Extensible tool system for actions

## Monitoring

The application includes comprehensive monitoring:

- **Health Checks**: Multiple health check endpoints
- **Metrics**: Performance and usage metrics via Micrometer
- **Logging**: Structured logging with correlation IDs
- **Tracing**: Distributed tracing support

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:

- Create an issue in the repository
- Contact the development team
- Check the documentation in the `docs/` directory

## Roadmap

### Phase 1 (Current) - Foundation
- ✅ Project setup and basic structure
- ✅ Domain models and value objects
- ✅ Configuration management
- ✅ Docker setup

### Phase 2 - ReAct Pattern Core
- 🔄 ReAct orchestration implementation
- 🔄 Reasoning and acting engines
- 🔄 LLM provider integration

### Phase 3 - Tool Integration
- ⏳ Tool framework implementation
- ⏳ Basic tools (Calculator, FileOps, WebSearch)
- ⏳ Token tracking system

### Phase 4 - REST API
- ⏳ Complete API implementation
- ⏳ Request/response validation
- ⏳ Memory management

### Phase 5 - Production Ready
- ⏳ Comprehensive testing
- ⏳ Monitoring and observability
- ⏳ Deployment automation