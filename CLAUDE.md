# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a legal document analysis platform with a Spring Boot backend and Vue 3 frontend. The application allows lawyers to upload legal documents (PDF, Word, images) and get AI-powered analysis for risk assessment and improvement suggestions using RAG (Retrieval-Augmented Generation) technology.

## Common Commands

### Backend (Spring Boot + Maven)
```bash
# Development and build
mvn spring-boot:run          # Start development server (port 8080)
mvn clean package           # Build the application
mvn test                    # Run all tests
mvn test -Dtest=ClassName   # Run specific test class
mvn clean install          # Clean build and install dependencies

# API Documentation
# Access Swagger UI at: http://localhost:8080/api/swagger-ui.html
```

### Frontend (Vue 3 + npm)
```bash
# Development
npm run dev                 # Start dev server with auto-open (port 3000)  
npm run serve              # Start dev server without auto-open
npm run build              # Build for production
npm run lint               # Run ESLint linter
```

## Architecture Overview

**Monorepo Structure:**
- `backend/` - Spring Boot REST API application
- `frontend/` - Vue 3 SPA application  
- Each has its own CLAUDE.md with detailed guidance

### Backend Architecture (Spring Boot)
- **Framework**: Spring Boot 3.3.4 with Java 17
- **Security**: JWT authentication + Spring Security
- **Database**: PostgreSQL with MyBatis-Plus ORM
- **Caching**: Redis with Lettuce client
- **Documentation**: Swagger/OpenAPI 3.0
- **File Processing**: Apache POI (Word) + PDFBox (PDF)

**Package Structure**: `com.legal.analysis` with standard 3-layer architecture:
- Controllers handle HTTP requests, return `R<T>` wrapper responses
- Services contain business logic with `@Transactional` support  
- Mappers use MyBatis-Plus for database operations
- All entities extend `BaseEntity` for automatic timestamps and soft deletes

### Frontend Architecture (Vue 3)
- **Framework**: Vue 3 with Composition API
- **UI**: Ant Design Vue 4 components
- **State**: Pinia stores with localStorage persistence
- **HTTP**: Axios with automatic JWT token injection
- **Styling**: SCSS with auto-imported global variables

**Key Features**:
- JWT authentication flow with route guards
- Proxy to backend API (`http://localhost:8080/api`)
- Protected routes using `meta.requiresAuth`
- Chinese language UI support

## Development Workflow

1. **Environment Setup**: 
   - Backend: PostgreSQL (port 5432) + Redis (port 6379) must be running
   - Frontend: Proxies to backend automatically during development

2. **Service Ports**:
   - Backend: `http://localhost:8080/api`
   - Frontend: `http://localhost:3000`
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`

3. **Authentication**: Default credentials - username: `admin`, password: `admin123`

## Key Integration Points

- Frontend development proxy forwards `/api/*` to backend
- Backend serves API with `/api` context path
- JWT tokens stored in localStorage, automatically sent with requests
- File uploads use multipart/form-data format
- All API responses follow standardized `R<T>` wrapper format

## Database Schema Notes

- Uses soft deletes via `deleted` field with `@TableLogic`
- Auto-increment primary keys with `IdType.AUTO`
- Automatic timestamp management via MyBatis-Plus field handlers
- Snake_case database columns map to camelCase Java fields