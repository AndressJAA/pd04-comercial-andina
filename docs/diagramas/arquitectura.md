# Arquitectura real
```mermaid
flowchart TD
 Navegador --> HTML_CSS_ModulosJS
 HTML_CSS_ModulosJS --> FetchAPI
 FetchAPI --> HTTP
 HTTP --> BrowserWriteFilter
 BrowserWriteFilter --> SecurityFilterChain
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
