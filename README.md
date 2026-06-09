# Primetrade Trading Intelligence Platform - Assessment Submission

### Project Overview
A secure full-stack trading intelligence ledger tracking asset profiles, constructed with a Spring Boot REST API backend and a separate componentized HTML5/CSS3/JavaScript frontend architecture. 

### Features Implemented
- **JWT-Based Authentication**: Secure stateless token authentication for user handshake cycles (`/login` and `/register`).
- **Role-Based Routing Contexts**: Clear operational barriers between data viewing access (`/user/products`) and administrative data modification mutations (`/admin/products`).
- **Dynamic Ledger Interface**: Modular asynchronous telemetry fetching with explicit document object manipulation ensuring full CRUD capability without interface context disruption.

### Tech Stack
- **Backend**: Java, Spring Boot, Spring Security, JSON Web Tokens (JWT)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (ES6+)

### How to Run Locally
1. **Backend**: Navigate to the core project workspace, run `./mvnw spring-boot:run` to launch the API on port `8080`. Ensure CORS configurations are enabled via `@CrossOrigin`.
2. **Frontend**: To prevent strict browser origin policy limitations (`file:///`), serve the frontend via a local server engine. Open the workspace directory in VS Code and select **Go Live** via the Live Server extension, or run `python -m http.server 3000` via terminal layouts.
