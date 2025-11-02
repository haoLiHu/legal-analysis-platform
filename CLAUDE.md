# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an AI-powered legal document analysis platform designed to help lawyers analyze contracts and legal documents for compliance, risk assessment, and improvement recommendations using RAG (Retrieval-Augmented Generation) technology combined with Large Language Models.

**Key Architecture:**
- Monorepo with separate backend (Spring Boot) and frontend (Vue 3) applications
- JWT authentication with Spring Security
- PostgreSQL database with Redis caching
- Async document parsing and AI analysis workflow

## Quick Start Commands

### Backend (Spring Boot + Maven)

```bash
# Development mode
mvn spring-boot:run

# Build project
mvn clean package

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ClassName

# Install dependencies
mvn clean install
```

**Backend runs on:** `http://localhost:8080/api` (requires PostgreSQL on 5432, Redis on 6379)

**API Documentation:** `http://localhost:8080/api/swagger-ui.html`

### Frontend (Vue 3 + npm)

```bash
# Development with auto-open browser
npm run dev

# Development without auto-open
npm run serve

# Production build
npm run build

# Linting
npm run lint
```

**Frontend runs on:** `http://localhost:3000`

## System Architecture

### Monorepo Structure
```
legal-analysis-platform/
├── backend/              # Spring Boot REST API
│   ├── src/main/java/com/legal/analysis/
│   │   ├── config/       # Security, JWT, Redis, Swagger, MyBatis-Plus
│   │   ├── controller/   # REST endpoints
│   │   ├── service/      # Business logic (file parsing, embeddings, knowledge retrieval)
│   │   ├── mapper/       # MyBatis-Plus data access
│   │   ├── entity/       # JPA entities (User, Document, LegalCorpus, etc.)
│   │   ├── dto/          # Data transfer objects
│   │   ├── vo/           # View objects (responses)
│   │   ├── utils/        # JWT, response wrapper (R<T>)
│   │   └── exception/    # Global exception handling
│   └── pom.xml
├── frontend/             # Vue 3 SPA
│   ├── src/
│   │   ├── api/          # API service calls (auth, document, knowledge, dashboard)
│   │   ├── components/   # Reusable Vue components
│   │   ├── router/       # Vue Router with auth guards
│   │   ├── store/        # Pinia state management (user.js)
│   │   ├── utils/        # Axios setup with JWT injection
│   │   ├── views/        # Page components (auth, dashboard, document, analysis, knowledge)
│   │   └── assets/       # Styles and static assets
│   └── package.json
└── 开发设计文档.md        # Design specification (Phase 1-8 roadmap)
```

### Backend Architecture Details

**Framework Stack:**
- Spring Boot 3.1.5 + Java 17
- MyBatis-Plus 3.5.3.1 for ORM
- PostgreSQL with auto DDL
- Redis for caching/sessions
- JWT (auth0 library) for authentication
- Apache POI (Word), PDFBox (PDF), Tesseract (OCR)

**Core Architectural Patterns:**

1. **Response Wrapper**: All API responses use `R<T>` class:
   ```java
   R.success(data)
   R.error("message")
   R.error(statusCode, "message")
   ```

2. **Base Entity Pattern**: All entities inherit `BaseEntity`:
   - Auto-increment ID (`@TableId(type = IdType.AUTO)`)
   - Auto-managed timestamps (`createTime`, `updateTime`)
   - Soft delete support (`deleted` field + `@TableLogic`)

3. **Three-Layer Architecture**:
   - **Controllers** (`@RestController`): HTTP request handling
   - **Services** (`@Service`): Business logic with `@Transactional` support
   - **Mappers** (`@Mapper`): MyBatis-Plus database operations

4. **JWT Authentication Flow**:
   - `JwtAuthenticationFilter`: Intercepts requests
   - `JwtUtils`: Handles token generation/validation
   - `SecurityConfig`: Defines security rules and CORS
   - Protected endpoints require Authorization header: `Bearer <token>`

**Key Services:**
- `UserService`: User registration, login, profile
- `DocumentService`: Document upload, list, detail, deletion
- `FileParseService`: Orchestrates PDF/Word/Image parsing (async)
- `TextChunkService`: Text segmentation for RAG
- `EmbeddingService`: Vector generation (ready for LLM integration)
- `KnowledgeRetrievalService`: Semantic search in legal corpus
- `DashboardService`: Statistics and analytics

**Database Design Notes:**
- All foreign keys are logical (not enforced at DB level)
- Snake_case column names auto-map to Java camelCase fields
- Soft delete via `deleted` column + MyBatis-Plus `@TableLogic`
- Entities include: User, Document, FileParseResult, LegalCorpus

### Frontend Architecture Details

**Technology Stack:**
- Vue 3 with Composition API
- Vue Router 4 with route guards
- Pinia stores with localStorage persistence
- Ant Design Vue 4 components
- Axios with automatic JWT token injection
- SCSS with global variable auto-import

**Key Features:**
- JWT token stored in localStorage, managed via Pinia `user` store
- Protected routes use `meta.requiresAuth` guard
- Centralized HTTP client in `utils/request.js` with interceptors
- Development proxy to backend at `http://localhost:8080/api`
- Default credentials: username `admin`, password `admin123`

**Route Structure:**
- `/auth/login` - User login
- `/auth/register` - User registration
- `/dashboard` - Main dashboard with statistics
- `/document/list` - Document management
- `/document/upload` - File upload
- `/document/:id` - Document detail view
- `/analysis/:taskId` - Analysis results display
- `/knowledge` - Legal knowledge base browser

## Development Guidelines

### Adding Backend Features

1. **Create Entity** (extends `BaseEntity`):
   - Use `@TableName`, `@TableId`, `@TableField` annotations
   - Follow camelCase naming (auto-maps to DB snake_case)

2. **Create Mapper** (extends `BaseMapper<T>`):
   - MyBatis-Plus handles basic CRUD

3. **Create Service** with business logic:
   - Use `@Service` and `@Transactional` where needed
   - Call mappers for data operations
   - Use `BusinessException` for domain errors

4. **Create Controller** (extends appropriate base):
   - Use `@RestController` and `@RequestMapping`
   - Return `R<T>` for all endpoints
   - Use `@Valid` for request validation
   - Use `@PreAuthorize` for authorization

### Adding Frontend Features

1. **Create API service** in `src/api/`:
   - Use `request` utility with automatic JWT injection
   - Export functions for each endpoint

2. **Create Pinia store** in `src/store/` if managing state:
   - Use Composition API style
   - Enable `persist` for localStorage

3. **Create page component** in `src/views/`:
   - Use Composition API with `setup()`
   - Import API functions and stores
   - Use Ant Design Vue components

4. **Update router** in `src/router/index.js`:
   - Add route with `meta.requiresAuth` if protected

## Configuration

### Backend Configuration (application.yml)

Key environment variables (can override in yml):
- `DB_USERNAME`: PostgreSQL user (default: postgres)
- `DB_PASSWORD`: PostgreSQL password (default: 123456)
- `REDIS_PASSWORD`: Redis password (optional)
- `JWT_SECRET`: JWT signing key
- `FILE_UPLOAD_PATH`: File storage directory (default: ./uploads/)

Important settings:
- Server port: 8080
- Context path: /api
- File upload limit: 100MB
- JWT expiration: 24 hours
- CORS: Enabled for development
- Database auto-update: Enabled (ddl-auto: update)

### Frontend Configuration (vue.config.js)

- Dev server port: 3000
- Proxy target: http://localhost:8080 for /api routes
- Production: Source maps excluded
- ESLint with Prettier integration

## File Organization Notes

**Backend:**
- Parse services are in `service/parse/` (separate classes for PDF, Word, Image)
- All DTOs in `dto/` folder, VOs in `vo/` folder
- Exception handling centralized in `GlobalExceptionHandler`
- Config classes in `config/` folder

**Frontend:**
- Route guards in `router/index.js`
- HTTP interceptors in `utils/request.js`
- Component organization mirrors routes structure
- SCSS variables in `assets/styles/variables.scss`

## Current Development Status

**Completed (Phase 1-2):**
- User authentication and registration
- Document management (upload, list, detail, delete)
- Dashboard statistics
- File parsing framework (PDF, Word, Image structure)
- RAG knowledge base entities and services

**In Progress / Planned:**
- Complete document parsing implementations
- Text chunking and embedding integration
- LangChain4j integration for AI analysis
- Async analysis task system
- Analysis result display and PDF export
- System audit logging

## Testing & Quality

- Unit tests run via `mvn test`
- Target coverage: ≥85%
- Use MockMvc for controller integration tests
- Swagger UI available for manual API testing

## Security Notes

- All authentication via JWT tokens in Authorization header
- Spring Security protects endpoints based on `@PreAuthorize`
- Passwords encrypted with BCrypt
- CORS configured for development (update for production)
- File uploads validated for type and size
- Database uses logical foreign keys (no constraints)
- Session management via Redis

## Integration Points

**Frontend ↔ Backend:**
- Frontend dev proxy transforms `/api/*` → `http://localhost:8080/api`
- JWT tokens auto-injected via Axios interceptor
- File uploads use `multipart/form-data`
- All responses wrapped in `R<T>` structure
- API base endpoints defined in `src/api/` files

**Database & Cache:**
- PostgreSQL (localhost:5432) for persistent data
- Redis (localhost:6379) for session/cache
- Both auto-initialized on first startup
- MyBatis-Plus handles SQL generation

## Future Extensions

Based on design document (开发设计文档.md):
- Automatic regulation updates via crawlers
- AI contract Q&A chatbot
- Multi-user collaboration
- Model fine-tuning (LoRA for contracts)
- Full-text search integration
- Advanced analytics dashboard
