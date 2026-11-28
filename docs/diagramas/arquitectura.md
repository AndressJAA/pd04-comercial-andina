# Arquitectura real
```mermaid
flowchart TD
 HTTP --> Controllers
 Controllers --> DTOs
 Controllers --> CatalogoService
 Controllers --> OperacionService
 Controllers --> InventarioService
 OperacionService --> Repositories
 CatalogoService --> Repositories
 InventarioService --> Repositories
 Repositories --> EntidadesJPA
 EntidadesJPA --> H2_PostgreSQL
 SecurityFilterChain --> Controllers
 Controllers --> GlobalExceptionHandler
```
