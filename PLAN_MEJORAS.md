# Plan de mejoras — ManageWithEase

**Fecha:** 23/10/2026
**Alcance:** backend Spring Boot (`Backend/proyect`), frontend Angular (`frontend`) e infraestructura.
**Objetivo:** pasar de un prototipo funcional a una base mantenible, testeable y desplegable, sin frenar la evolución del producto.

> Los esfuerzos son estimaciones orientativas en **persona-día (pd)** y asumen una sola persona con dedicación parcial.

---

## 1. Diagnóstico actual (con evidencia)

| Área | Estado | Evidencia |
|---|---|---|
| Compilación backend | ❌ **Rota** | `Talento` ya no tiene `canal` (working tree), pero `TalentoService` sigue llamando `setCanal(...)` → `cannot find symbol` en las líneas 47 y 63 |
| Build frontend | ✅ Correcto | `ng build` y `ng test` terminan bien; `24/24` tests pasan |
| Cobertura real de tests frontend | ⚠️ Baja | 24 specs, 24 tests: todos son `should create`, sin casos de comportamiento |
| Tests backend | ⚠️ Mínimos | Solo `ProyectApplicationTests.contextLoads`, requiere PostgreSQL local |
| Contrato REST | ⚠️ Inconsistente | Entidades JPA expuestas; rutas `/api/talentos`, `api/iniciativa`, `/api/celula`, `api/talentoCel`, con y sin `/` final |
| Errores HTTP | ❌ Sin tratar | No hay `@RestControllerAdvice`; los servicios lanzan `RuntimeException` → 500 genérico |
| Validación de entrada | ❌ Ausente | No está `spring-boot-starter-validation`; no hay `@Valid` ni restricciones |
| Base de datos | ⚠️ Frágil | `ddl-auto=update`, sin Flyway/Liquibase, credenciales fijas en `application.properties` |
| Rendimiento | ⚠️ N+1 | `TalentoService.getAllTalentos()` ejecuta una consulta por talento (`calcularOcupacion`) |
| Paginación/filtros | ❌ Ausentes | Todos los listados usan `findAll()` y tablas sin `MatPaginator`/`MatSort` |
| Config frontend | ❌ Frágil | `src/app/core/api.config.ts` apunta a un host de GitHub Codespaces hardcodeado |
| Rutas Angular | ⚠️ Todo eager | `app.routes.ts` importa todos los componentes; no hay ruta 404 ni `title` |
| Calidad automatizada | ❌ Ausente | Sin CI (`.github/workflows`), sin ESLint, sin e2e |
| Trabajo en curso | ⚠️ Incompleto | `Especialidad` y `TalentoEspecialidad` sin repositorio/servicio/controlador; `Tribu.lider`/`estratega` con `@JoinColumn` sin `@ManyToOne` |
| Documentación | ⚠️ Desactualizada | El `README.md` dice que faltan controladores y rutas que ya existen; `AGENTS.md` describe una `API_BASE_URL` distinta a la real |

---

## 2. Decisiones de dominio que hay que cerrar antes de refactorizar

Estas decisiones condicionan casi todo el roadmap; conviene resolverlas en una sesión corta con negocio.

1. **`canal` vs `cargo` en Talento.** ¿Se renombra el campo o se mantienen ambos? Hoy el backend quedó a medias y el frontend sigue usando `canal`.
2. **Estrategia de identificadores.** `Tribu`, `Celula` e `Iniciativa` usan IDs asignados por el cliente (sin `@GeneratedValue`), mientras que `DetalleIniciativa`, `Soporte` y `TalentoCelula` los autogeneran. ¿`Iniciativa.id_planview` es un ID externo de Planview? Definir si el cliente puede elegir ID o lo genera la BD.
3. **Métrica de ocupación.** `DetalleService` valida contra la **suma de porcentajes de participación** (≤100), pero `calcularOcupacion` usa **carga real** (`participación × (1 − avance)`). Son dos números distintos: hay que decidir cuál es la regla de negocio y reflejarlo en UI y API.
4. **Alcance de líder/estratega de tribu y de especialidades.** Ambas entidades están a medio hacer. ¿Entran en el próximo release? Si no, se revierten o se dejan fuera de `main` para no arrastrar código muerto.
5. **Contrato JSON.** Hoy se filtran nombres `snake_case` (`id_celula`, `fecha_inicio`) y entidades anidadas. ¿Se mantiene `snake_case` por compatibilidad o se migra a `camelCase` con versión de API?
6. **Autenticación.** Si el sistema va a usarse por varias áreas, hay que decidir ya si habrá login/roles, porque impacta en frontend (guards, interceptor) y backend (Spring Security).

---

## 3. Roadmap priorizado

### Fase 0 — Estabilización (≈3 pd)

Objetivo: `main` siempre compilando y con el working tree limpio.

| # | Mejora | Detalle | Criterio de aceptación |
|---|---|---|---|
| 0.1 | Resolver `canal`/`cargo` | Unificar entidad, DTO, servicio y frontend (`talento.model.ts`, formulario, tabla, ficha) | `./mvnw -DskipTests compile` y `npm test` en verde; CRUD de talentos probado |
| 0.2 | Terminar o revertir el WIP de `Tribu` | Añadir `@ManyToOne(fetch = LAZY)` a `lider` y `estratega`, o quitar los campos | El esquema refleja las FKs; no hay columnas fantasma |
| 0.3 | Decidir `Especialidad`/`TalentoEspecialidad` | Completar la vertical (repo → service → controller → DTO → UI) o sacarlas de `main` | Sin entidades huérfanas ni tablas creadas por accidente |
| 0.4 | Quitar `@CrossOrigin` de `TribuController` | Centralizar CORS en `Config/CorsConfig.java` y parametrizar orígenes | Un único punto de configuración de CORS |
| 0.5 | Arreglar `AGENTS.md`/`README.md` | Documentar la URL real y el estado actual | Docs coherentes con el código |

### Fase 1 — Contrato de API y calidad backend (≈8 pd)

Objetivo: que la API sea predecible y los errores útiles para la UI.

| # | Mejora | Detalle | Criterio de aceptación |
|---|---|---|---|
| 1.1 | DTOs de respuesta | Dejar de devolver entidades JPA. Mapear en servicio (`toDTO`) para todas las entidades; evitar ciclos y `LazyInitializationException` | Ningún método de controlador recibe/devuelve `@Entity`; OpenAPI muestra solo DTOs |
| 1.2 | Manejo global de errores | `@RestControllerAdvice` + `ProblemDetail`; excepciones propias (`RecursoNoEncontrado`, `ReglaNegocio`) y mapeo de `DataIntegrityViolationException` → 409 | 404/400/409 con cuerpo JSON estable; la UI puede mostrar el mensaje |
| 1.3 | Validación | Añadir `spring-boot-starter-validation`; `@Valid` + `@NotBlank`, `@Size`, `@Positive`, fechas coherentes | Errores por campo en la respuesta 400 |
| 1.4 | Rutas y versionado | `/api/v1/tribus`, `/api/v1/celulas`, `/api/v1/talentos`, `/api/v1/iniciativas`, `/api/v1/soportes`, sin `/` final | Contrato único documentado en Swagger |
| 1.5 | Reglas de negocio fuera de controllers | Mover cálculo de avance/ocupación y validaciones a servicios testeables | Servicios con tests unitarios |
| 1.6 | Fechas y estados | Validar `fecha_fin >= fecha_inicio`; normalizar estados de iniciativa (enum o catálogo) | No se persisten iniciativas con fechas invertidas |

### Fase 2 — Persistencia y rendimiento (≈7 pd)

| # | Mejora | Detalle | Criterio de aceptación |
|---|---|---|---|
| 2.1 | Migraciones | Flyway (o Liquibase) con esquema versionado; `ddl-auto=validate` | BD reproducible desde cero con `migrate` |
| 2.2 | Configuración por entorno | `application-dev.properties` / `application-prod.properties`; datasource por variables de entorno; `.env.example`; quitar `show-sql` en prod | Sin secretos en el repo |
| 2.3 | Eliminar N+1 | Consulta agregada/proyección para ocupación por talento; `@EntityGraph` donde aplique | `GET /talentos` con un número constante de consultas |
| 2.4 | Paginación y orden | `Pageable` en listados; respuesta `Page<T>` o envoltorio estable | La UI puede pedir página, tamaño y orden |
| 2.5 | Integridad | `UNIQUE (usuario, id_celula)` en `talento_celula`; política de borrado explícita (restringir o cascada); `@Version` en entidades editables | Duplicados y borrados con FKs devuelven 409 con mensaje claro |
| 2.6 | Campo derivado | `porcentaje_proyecto` se recalcula en lectura pero se persiste: decidir si se elimina de la tabla o se actualiza por job | Una única fuente de verdad |

### Fase 3 — Frontend consistente y UX (≈8 pd)

| # | Mejora | Detalle | Criterio de aceptación |
|---|---|---|---|
| 3.1 | Configuración real | `src/environments/environment*.ts` + `proxy.conf.json`; eliminar el host de Codespaces de `api.config.ts` | `npm start` funciona en local sin tocar código |
| 3.2 | Interceptor HTTP | Prefijo de API + manejo central de errores con `MatSnackBar`; `retry` solo en GET idempotentes | Mensajes uniformes; sin `error: () => {}` repetidos |
| 3.3 | Lazy loading | Cargar rutas con `loadComponent`; añadir ruta `**` a 404 y `title` por ruta | Bundle inicial reducido y navegación clara |
| 3.4 | Listados | `MatPaginator` + `MatSort` + buscador por texto en talentos, iniciativas y soportes | Listados usables con >50 registros |
| 3.5 | Estados de UI | Skeleton/spinner, estado vacío, reintento y feedback tras guardar | Sin pantallas en blanco ni bloqueos |
| 3.6 | Accesibilidad y responsive | `aria-label` en botones de icono, foco visible, tablas con scroll, contraste | Navegación por teclado y revisión con axe sin fallos críticos |
| 3.7 | Limpieza | Unificar `features/tribus/tribus_feature.ts` con el resto; resolver la carpeta anidada `pages/talentos/talento-info/talento-info/` | Estructura homogénea |
| 3.8 | OnPush | `ChangeDetectionStrategy.OnPush` en componentes de presentación | Sin regresiones visuales |

### Fase 4 — Automatización y entrega (≈6 pd)

| # | Mejora | Detalle | Criterio de aceptación |
|---|---|---|---|
| 4.1 | Tests backend | Unitarios de servicios (avance, ocupación, validación ≤100) + `@WebMvcTest`/`MockMvc`; Testcontainers PostgreSQL | `./mvnw test` sin depender de una BD local |
| 4.2 | Tests frontend | Sustituir los `should create` por tests de API, formularios y estados | Cobertura de los flujos CRUD principales |
| 4.3 | E2E | Playwright: login (si aplica), alta/edición/borrado en los 5 módulos | Suite e2e ejecutable en CI |
| 4.4 | Lint y formato | ESLint + angular-eslint, `prettier --check`, scripts `lint` y `format` | PRs sin errores de lint |
| 4.5 | CI | GitHub Actions: backend (Postgres como service) + frontend (lint, test, build) | Checks obligatorios en cada PR |
| 4.6 | Despliegue | `compose.yml` con backend + frontend; Dockerfile de frontend; variables de entorno | `docker compose up` levanta el sistema completo |
| 4.7 | Documentación viva | Swagger con ejemplos, README actualizado, ADRs de las decisiones de la sección 2 | Un nuevo dev puede arrancar solo con el README |

### Fase 5 — Producto (continuo)

Ordenadas por relación valor/esfuerzo:

1. **Dashboard de inicio** con KPIs reales (talentos activos, ocupación media, iniciativas por estado, avance). Ya existen gráficos de células e iniciativas que se pueden reutilizar.
2. **Módulo de especialidades** (si se aprueba en la Fase 0): catálogo + asignación talento-especialidad.
3. **Líder y estratega de tribu** en formulario y ficha de tribu.
4. **Filtros avanzados** por tribu/célula/estado/rango de fechas y búsqueda global.
5. **Exportación** de listados a CSV/Excel.
6. **Auditoría** (`created_at`, `updated_at`, `updated_by`) y historial de cambios.
7. **Autenticación y roles** (ADMIN/RRHH/LÍDER) si se confirma el alcance.
8. **Alertas de sobreasignación** (talento >100% de carga real) visibles en el listado.

---

## 4. Quick wins (primeras 48 h)

1. Completar `canal`/`cargo` y dejar el backend compilando (**bloqueante**).
2. Corregir el mapeo de `Tribu.lider`/`estratega`.
3. Quitar el `@CrossOrigin` hardcodeado de `TribuController`.
4. Mover `api.config.ts` a `environments` con `localhost:8080`.
5. Añadir `spring-boot-starter-validation` y `@Valid` en los `POST/PUT`.
6. Añadir `@RestControllerAdvice` mínimo (404 + 400 + 409).
7. Actualizar el `README.md` para que no contradiga al código.

---

## 5. Orden recomendado de PRs

1. `fix: unificar canal/cargo en talento` (Fase 0).
2. `fix: mapear líder y estratega de tribu` (Fase 0).
3. `chore: configuración de CORS centralizada` (Fase 0).
4. `refactor: DTOs de respuesta y mappers` (1.1).
5. `feat: manejo global de errores con ProblemDetail` (1.2).
6. `feat: validación de entrada en la API` (1.3).
7. `refactor: rutas /api/v1 consistentes` (1.4).
8. `chore: Flyway + perfiles + variables de entorno` (2.1, 2.2).
9. `perf: eliminar N+1 en talentos y añadir paginación` (2.3, 2.4).
10. `feat: environments + interceptor HTTP en Angular` (3.1, 3.2).

> Mantener PRs pequeños y con un solo tema. Los cambios de rutas y de contrato JSON deben ir acompañados del ajuste en los servicios Angular en el mismo PR o en uno inmediatamente posterior.

---

## 6. Definition of Done global

Un cambio se considera terminado cuando:

- [ ] Compila (`./mvnw -DskipTests compile` / `npm run build`).
- [ ] Pasa tests backend y frontend.
- [ ] Tiene tests del comportamiento nuevo (no solo `should create`).
- [ ] No añade entidades JPA en firmas de controladores.
- [ ] Devuelve errores con código HTTP correcto y mensaje útil.
- [ ] Actualiza Swagger y README si cambia el contrato.
- [ ] Pasa lint y formato.
- [ ] No introduce secretos ni URLs de entorno en el código.

---

## 7. Métricas de éxito

| Métrica | Hoy | Objetivo (3 meses) |
|---|---|---|
| Backend compila en `main` | ❌ | ✅ 100% del tiempo |
| Tests backend | 1 (context load) | ≥ 25 con Testcontainers |
| Tests frontend | 24 smoke | ≥ 60 con flujos CRUD |
| Cobertura backend (servicios) | ~0% | ≥ 70% |
| Endpoints paginados | 0 | 100% de listados grandes |
| Tiempo de `GET /talentos` con 500 registros | N+1 | Consultas constantes y < 500 ms |
| Pipeline CI | No existe | Obligatorio en PR |
| Secretos en repo | 1 (password BD) | 0 |
| Rutas con `/` final | 6 | 0 |

---

## 8. Riesgos y mitigaciones

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Cambiar el contrato JSON/rutas rompe la UI | Alto | Versionar (`/api/v1`), ajustar Angular en el mismo ciclo, mantener compatibilidad temporal |
| Cobertura de tests baja → refactor inseguro | Alto | Escribir tests de caracterización antes de tocar ocupación/avance |
| Decisiones de dominio abiertas (canal/cargo, ocupación, IDs) | Alto | Cerrarlas antes de la Fase 1 (sección 2) |
| `ddl-auto=update` ya creó tablas inconsistentes | Medio | Migración inicial que refleje el esquema real y validación con `ddl-auto=validate` |
| Deuda de UI (componentes grandes, sin lazy loading) | Medio | Abordar junto con el interceptor y el paginador, no en un big bang |
| Dependencia de un solo entorno (Codespaces) | Medio | Environments + `proxy.conf.json` + compose completo |

---

## 9. Comandos de referencia

```bash
# Backend
cd Backend/proyect
./mvnw -DskipTests compile
./mvnw test

# Frontend
cd frontend
npm test -- --watch=false
npm run build

# Base de datos
docker compose up -d postgres
```

---

**Siguiente paso sugerido:** cerrar las decisiones de la sección 2 y ejecutar la Fase 0 completa (≈3 pd). Sin eso, cualquier refactor posterior se apoya en un `main` que no compila.
