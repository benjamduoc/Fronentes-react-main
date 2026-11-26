# Fronentes — tienda online (React + Spring Boot)

Frontend React (Vite) conectado por REST a un backend Spring Boot con base de datos, JWT y Swagger.

```
fronentes-react-main/
├── src/        Frontend React
└── backend/    API Spring Boot (JPA, Spring Security + JWT, Swagger)
```

## Cómo ejecutar

**1. Backend** (Java 17+ y Maven)
```
cd backend
mvn spring-boot:run
```
- API: http://localhost:8080/api · Swagger: http://localhost:8080/swagger-ui.html
- Base de datos por defecto: H2 en archivo (`backend/data/`), consola en `/h2-console` (JDBC URL `jdbc:h2:file:./data/fronentes`, usuario `sa`).
- MySQL: crear la base `fronentes` y ejecutar con `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` (variables `DB_HOST`, `DB_USER`, `DB_PASSWORD`).
- En el primer arranque se cargan categorías, productos y dos usuarios.

**2. Frontend**
```
npm install
npm run dev
```
Vite reenvía `/api` a `localhost:8080` (ver `vite.config.js`).

## Usuarios de prueba
| Correo | Contraseña | Rol |
|---|---|---|
| admin@gmail.com | admin123 | admin |
| benja@duoc.cl | 1234 | cliente |

## Endpoints
| Recurso | Público | Autenticado | ADMIN |
|---|---|---|---|
| `POST /api/auth/login`, `/register`, `/refresh` | ✔ | | |
| `GET /api/auth/me` | | ✔ | |
| `GET /api/productos`, `/{id}`, `/api/categorias`, `/{id}` | ✔ | | |
| `POST/PUT/DELETE /api/productos`, `/api/categorias` | | | ✔ |
| `/api/usuarios` (CRUD) | | | ✔ |
| `PUT /api/usuarios/me` | | ✔ | |
| `POST /api/ordenes` (compra, invitado o cliente) | ✔ | | |
| `GET /api/ordenes/mias` | | ✔ | |
| `GET /api/ordenes`, `/{id}` | | | ✔ |
| `POST /api/contactos` | ✔ | | |
| `GET /api/contactos` | | | ✔ |

Errores: JSON `{status, mensaje, errores[]}` con 400 (validación), 401 (sin sesión), 403 (sin permiso), 404, 409 (conflicto, p. ej. sin stock).

## Seguridad
- Contraseñas con BCrypt; nunca se devuelven en las respuestas.
- JWT firmado (HS256): token de acceso de 15 min y de renovación de 7 días. El secreto se configura con `JWT_SECRET` (base64, ≥ 32 bytes).
- Filtro JWT: en cada petición se carga el usuario desde la BD, por lo que un usuario eliminado o con otro rol pierde acceso de inmediato.
- Roles `ADMIN` / `CLIENTE` aplicados en `SecurityConfig`; el frontend además oculta/restringe rutas con `RutaProtegida`.
- CORS limitado a `http://localhost:5173` (`CORS_ORIGINS`).

## Frontend: sesión y datos
- `src/api/cliente.js`: cliente HTTP que agrega el token, renueva la sesión automáticamente ante un 401 y la cierra si el refresh venció.
- `SesionContext`: guarda la sesión en `sessionStorage` (persiste al recargar), la valida con `/auth/me` al iniciar y expone `iniciarSesion` / `cerrarSesion`.
- `DatosContext`: carga catálogo desde la API (y usuarios/órdenes sólo si es admin) y expone las operaciones CRUD.
- `RutaProtegida`: `/admin/**` sólo admin; `/mis-compras` cualquier usuario autenticado; sin permiso → `/acceso-denegado`.

## Lógica de negocio en el backend
- Compra: en una transacción se valida existencia y stock (con bloqueo de filas), el precio se toma de la BD (no del cliente) y se descuenta el stock.
- Oferta debe ser menor al precio normal; una categoría con productos no se puede eliminar; no se puede eliminar al último admin ni a uno mismo; correo único.
