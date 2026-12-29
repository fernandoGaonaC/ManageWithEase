# AGENTS.md

La documentación, los comentarios y los mensajes de commit del repo están en español. Este archivo es para sesiones de agentes.

## Estructura

- Dos aplicaciones independientes, sin workspace compartido: `Backend/proyect/` (Spring Boot + Maven) y `frontend/` (Angular). Ejecuta los comandos de cada app desde su propia carpeta.
- `compose.yml` (raíz del repo) levanta PostgreSQL 17.

## Despliegue local (Docker Compose)

- Desde la raíz del repo: `npm run desplegar:dev` (perfil `dev`, desarrollador) o `npm run desplegar:prod` (perfil `prod`, producción) ejecutan `scripts/desplegar.mjs`, que fija `SPRING_PROFILE`/`SPRING_PROFILES_ACTIVE` para ese despliegue, construye y levanta todo con `docker compose up -d --build --wait` y verifica frontend y backend por HTTP. `npm run desplegar` sin argumento respeta `SPRING_PROFILE` de `.env` (por defecto `dev`). Requiere Docker activo y `.env`; si falta, cópialo de `.env.example` sin sobrescribir el existente.
- Estado: `npm run estado` (`docker compose ps`). Detener: `npm run detener` (`docker compose down`, conserva el volumen `postgres_data`). `docker compose down -v` borra la base de datos: solo con confirmación explícita.
- Perfiles: `dev` activa Swagger y `DatabaseSeeder`; `prod` desactiva ambos. URLs: frontend `http://localhost:4200`, backend `http://localhost:8080`; Swagger en `http://localhost:8080/swagger-ui/index.html` solo en `dev`.
- La skill de Copilot para esta tarea está en `.github/skills/despliegue/SKILL.md`.

## Backend (Spring Boot 4.1.1, Java 21)

- Ejecutar desde `Backend/proyect/`: `.\mvnw.cmd spring-boot:run` (usa `./mvnw` en macOS/Linux). Sirve en `:8080`; la UI de OpenAPI está en `/swagger-ui/index.html`.
- Necesita PostgreSQL en `localhost:5432/appdb`, usuario `postgres`, contraseña `postgres` — fijados en `src/main/resources/application.properties` y `compose.yml`. Levántalo desde la raíz del repo: `docker compose up -d postgres`.
- `spring.jpa.hibernate.ddl-auto=update` crea/actualiza las tablas automáticamente; no hay herramienta de migraciones.
- Tests: `.\mvnw.cmd test`. El único test (`ProyectApplicationTests.contextLoads`) levanta todo el contexto de Spring, así que Postgres debe estar corriendo o falla. Un solo test: `.\mvnw.cmd test -Dtest=ProyectApplicationTests`.
- El paquete raíz es `com.bcs.management`. Coloca las clases nuevas ahí.
- Capas: `Controller` -> `Service` (clases `@Service` concretas, sin interfaz + impl) -> `Repository` (`JpaRepository`) -> `Entity`. Los DTO en `DTO/` se usan solo para cuerpos de request; hoy los controladores devuelven entidades JPA directamente.
- Carencias del estado actual (verifícalas antes de asumir): no hay `@ControllerAdvice`/manejador global de excepciones; los servicios lanzan `RuntimeException` crudo. Las reglas en `.github/agents/agente-buenas-practica.md` describen la arquitectura objetivo, no el código actual.
- Rarezas de rutas: las rutas base son inconsistentes (`/api/talentos` vs `api/iniciativa`), y las rutas de colección terminan en `/` (`@GetMapping("/")`). El id de `Talento` es un `String` (`usuario`); las demás entidades usan `Long`.
- CORS (`Config/CorsConfig.java`) permite `http://localhost:4200` y `http://localhost:3000`.

## Frontend (Angular 22, componentes standalone + signals, Vitest)

- Ejecutar desde `frontend/`: `npm install`, luego `npm start` (`ng serve`, `:4200`).
- Tests: `npm test` (`ng test`). Un solo spec: `npm test -- --include "src/app/features/tribus/tribu-api.spec.ts"`. Agrega `--watch=false` para una ejecución única.
- Los servicios injectable de Angular 22 usan el nuevo decorador `@Service()` de `@angular/core`, no `@Injectable()`. Es intencional — imítalo en servicios nuevos.
- `@angular/animations` (22.2.3) está instalado y `app.config.ts` provee `provideAnimationsAsync()` (requerido por los gráficos de ngx-charts, que usan propiedades sintéticas `@animationState`). No lo quites.
- Estructura por feature: `features/<x>/<x>.model.ts` (interfaces), `features/<x>/<x>-api.ts` (servicio HTTP con `HttpClient`), `features/<x>/<x>.ts|html|css` (componente de listado) y `features/<x>/<x>-form-dialog.ts|html` (formulario). Los formularios de alta/edición se abren con `MatDialog` (`dialog.open(XFormDialog, { data: { x }, width, maxWidth: '95vw', maxHeight: '90vh' })`): el diálogo hace la llamada a la API y cierra con `true`/`false`; la feature solo lista, refresca y notifica. `pages/*` es el destino de ruta y solo envuelve su componente de `features/*` (ver `src/app/app.routes.ts`).
- La URL base del backend está centralizada en `src/app/core/api.config.ts` (`API_BASE_URL`, por defecto `http://localhost:8080/api`). No la dupliques en los servicios.
- Los 5 módulos del menú (tribus, células, talentos, iniciativas, soporte) tienen CRUD completo. Los formularios con FK (célula→tribu, iniciativa→célula+talento, soporte→talento) cargan las opciones desde la API relacionada.
- Fechas (iniciativa, soporte): `LocalDate` en el backend (solo día/mes/año) y `string` `YYYY-MM-DD` en el frontend. El input es un `MatDatepicker` (calendario de Material; requiere `provideNativeDateAdapter()` y `MAT_DATE_LOCALE: 'es-ES'` en `app.config.ts`); el diálogo convierte `YYYY-MM-DD` ↔ `Date` (helpers `parseDate`/`formatDate`) y en las tablas se muestran con `| date: 'dd/MM/yyyy'`.
- Sistema de diseño "enterprise" en `.github/agents/ui.md`; sus tokens y clases compartidas (`.card`, `.btn-primary`, `.page`, `.form-actions`, etc.) viven en `src/styles.css` (Tailwind v4 con `@theme` + `@layer components`). Añade estilos nuevos ahí, no en los CSS de componente.
- Prettier: `frontend/.prettierrc` (100 columnas, comillas simples); no hay script de lint.

## Catálogos editables (cargos, roles y estados de iniciativa)

- Los catálogos se guardan en la tabla `catalogo_opcion` (`Entity/CatalogoOpcion`, `Entity/TipoCatalogo` con `CARGO`, `ROL` y `ESTADO_INICIATIVA`) y se administran por `/api/catalogos`: `GET ?tipo=`, `POST`, `PUT /{id}` y `DELETE /{id}` (el delete desactiva la opción con `activo = false`).
- `TalentoController` (`/api/talentos/cargo`, `/api/talentos/rol`) y `TalentoCelulaController` (`/api/talentoCel/rolCelula`, que usa el tipo `ROL`) devuelven los valores desde el catálogo.
- En el frontend, la feature `features/configuracion/` (ruta `/configuracion`, ítem en `layout/sidebar/sidebar.ts`) lista y edita las opciones; `iniciativa-form-dialog` carga los estados con `CatalogoApi`.
- `DatabaseSeeder` siembra los valores iniciales en `CATALOGOS_INICIALES` y migra al catálogo los valores ya existentes en talentos, iniciativas e integrantes de célula.

## Confía en el código por encima del README

El `README.md` está desactualizado en algunos puntos: dice que `app.routes.ts` está vacío y que los controladores `Tribu`/`Celula`/`Soporte` no están implementados. Las rutas existen y esos controladores sí están implementados.
