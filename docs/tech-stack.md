# Tech Stack Specification

## Backend (Server-Side)
- **Language:** Java 21 (LTS)
- **Framework:** Spring Boot 3.4+
- **Security:** Spring Security with JWT (Stateless)
- **Reactive Client:** Spring WebClient (for high-performance Xtream API proxying)
- **Build Tool:** Maven
- **Linter/Styles:** Checkstyle (Google Style)
- **Documentation:** SpringDoc OpenAPI (Swagger UI)

## Frontend (Web Client)
- **Framework:** React 19 (Vite)
- **Language:** TypeScript
- **Styling:** Tailwind CSS
- **Animations:** Framer Motion (for Apple-like smooth transitions)
- **State Management:** Zustand
- **Data Fetching:** TanStack Query v5 (React Query)
- **Video Engine:** Video.js with HLS.js or Shaka Player
- **Icons:** Lucide React

## Common Standards
- **Containerization:** Docker & Docker Compose
- **API Style:** RESTful JSON