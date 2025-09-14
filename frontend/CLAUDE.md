# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Vue 3 frontend application for a legal document analysis platform. The application allows users to upload legal documents, perform analysis on them, and view results.

## Common Commands

**Development:**
- `npm run dev` - Start development server with auto-open browser (port 3000)
- `npm run serve` - Start development server without auto-opening

**Build & Quality:**
- `npm run build` - Build for production
- `npm run lint` - Run ESLint linter

## Architecture

**Technology Stack:**
- Vue 3 with Composition API
- Vue Router 4 for routing
- Pinia for state management
- Ant Design Vue 4 for UI components
- Axios for HTTP requests
- SCSS for styling

**Project Structure:**
- `src/api/` - API service functions (auth.js, document.js)
- `src/components/` - Reusable Vue components
- `src/views/` - Page-level components organized by feature:
  - `auth/` - Login and registration pages
  - `dashboard/` - Main dashboard
  - `document/` - Document management (list, upload, detail)
  - `analysis/` - Analysis result display
- `src/store/` - Pinia stores (user.js for authentication state)
- `src/router/` - Vue Router configuration with auth guards
- `src/utils/` - Utility functions (request.js for Axios setup)
- `src/assets/styles/` - Global SCSS files

**Key Architectural Patterns:**

1. **Authentication Flow**: Uses JWT tokens stored in localStorage, managed by Pinia store with automatic route guards

2. **API Architecture**: Centralized HTTP client in `utils/request.js` with:
   - Automatic Bearer token injection
   - Response/error interceptors
   - Proxy to backend at `http://localhost:8080/api`

3. **Routing**: Protected routes using `meta.requiresAuth` with automatic redirects

4. **State Management**: Composition API-based Pinia stores with localStorage persistence

5. **Styling**: Global SCSS variables imported automatically, Ant Design Vue theme integration

## Backend Integration

- Development proxy configured to `http://localhost:8080` for `/api` routes
- Expected API endpoints:
  - `/api/auth/*` - Authentication services
  - `/api/document/*` - Document management and analysis
  - File uploads use multipart/form-data

## Development Notes

- Port 3000 is configured as default dev server port
- Production builds exclude source maps
- ESLint configured with Vue 3 + Prettier
- Chinese language support (页面标题, UI text)
- Sass loader configured with auto-import of variables.scss