# ManageWithEase

Aplicación de gestión operativa: tribus, células, talentos, iniciativas y soportes.

- **Backend:** Java 21, Spring Boot 4.1.1, Spring Data JPA, PostgreSQL, SpringDoc.
- **Frontend:** Angular 22 (standalone + signals), Material, Tailwind v4.
- **Base de datos:** PostgreSQL 17.
- **Despliegue local:** Docker Compose.

## Estructura

```
Backend/proyect/   Proyecto Spring Boot (Maven, empaquetado WAR)
Backend/Dockerfile Dockerfile del backend
frontend/          Aplicación Angular
compose.yml        PostgreSQL + backend + frontend
.env.example       Variables de entorno de ejemplo
start.sh           Entorno local con tmux (opcional)
```

## Requisitos

- Docker y Docker Compose (recomendado).
- Para ejecución sin contenedores: Java 21, Node.js 22+ y npm.

## Puesta en marcha con Docker Compose

1. Crea el archivo de entorno en la raíz:

   ```bash
   cp .env.example .env
   ```

2. Rellena `.env`:

   ```env
   DB_NAME=appdb
   DB_USER=postgres
   DB_PASS=postgres
   CORS_ALLOWED_ORIGINS=http://localhost:4200
   API_BASE_URL=http://localhost:8080
   SPRING_PROFILE=dev
   ```

   - `SPRING_PROFILE=dev` ejecuta `DatabaseSeeder` (datos de demostración). Usa `prod` para desactivar Swagger y el seeder.
   - `API_BASE_URL` se inyecta en el frontend al construir la imagen.
   - `DB_NAME` es opcional; por defecto es `appdb`.

3. Construye y levanta los servicios:

   ```bash
   docker compose up -d --build
   ```

4. Comprueba el estado:

   ```bash
   docker compose ps
   docker logs backend --tail 30
   ```

Servicios:

| Servicio | URL |
| --- | --- |
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080 |
| Swagger (perfil `dev`) | http://localhost:8080/swagger-ui/index.html |

Para detener todo:

```bash
docker compose down
```

Los datos de PostgreSQL se conservan en el volumen `postgres_data`. Usa `docker compose down -v` solo si quieres borrarlos.

## Ejecución local sin contenedores de aplicación

1. Levanta solo PostgreSQL:

   ```bash
   docker compose up -d postgres
   ```

2. Backend (desde `Backend/proyect/`):

   ```bash
   ./mvnw spring-boot:run
   ```

   Requiere las variables `DB_URL`, `DB_USER` y `DB_PASS` (puede leerlas del `.env` de la raíz o exportarlas). El perfil por defecto es `dev`.

3. Frontend (desde `frontend/`):

   ```bash
   npm install
   API_URL=http://localhost:8080 node set-env.js
   npm start
   ```

   `set-env.js` regenera `src/app/core/api.config.ts` con la URL del backend. Si no lo ejecutas, revisa esa constante manualmente.

## Perfiles del backend

- `dev`: `ddl-auto=update`, Swagger activo y `DatabaseSeeder` con datos de prueba.
- `prod`: `ddl-auto=validate`, Swagger desactivado y sin seeder. Usa `DB_URL`, `DB_USER`, `DB_PASS` y `CORS_ALLOWED_ORIGINS`.

En Docker Compose, `SPRING_JPA_HIBERNATE_DDL_AUTO=update` permite crear el esquema en un arranque limpio.

## Pruebas

```bash
# Backend (requiere PostgreSQL activo)
cd Backend/proyect && ./mvnw test

# Frontend
cd frontend && npm test
```

## Notas

- La configuración CORS del backend se define con `app.cors.allowed-origins` (`CORS_ALLOWED_ORIGINS` en `prod`).
- `start.sh` levanta Compose y ejecuta backend/frontend en una sesión `tmux`; requiere `tmux` y `fuser`. Está pensado para desarrollo local, no para producción.
