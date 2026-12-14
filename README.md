# ManageWithEase

Aplicación para gestionar personal operativo y su organización por tribus, células, talentos, iniciativas y soportes.

## Descripción general

El proyecto está compuesto por dos partes:

- Backend en Java con Spring Boot para la lógica empresarial y persistencia.
- Frontend en Angular para la capa de presentación.

El backend expone la API REST de todos los módulos y el frontend es una aplicación Angular con componentes standalone y signals que consume esa API. Los cinco módulos del menú (tribus, células, talentos, iniciativas y soporte) cuentan con CRUD en la interfaz.

```mermaid
flowchart LR
    subgraph FE["Frontend · Angular 22 (:4200)"]
        PAGES["Páginas y rutas<br/>app.routes.ts"]
        UI["Componentes standalone<br/>+ signals"]
        API["Servicios HTTP (@Service)<br/>API_BASE_URL"]
        PAGES --> UI
        UI --> API
    end

    subgraph BE["Backend · Spring Boot (:8080)"]
        CTRL["Controllers REST"]
        SVC["Services"]
        REPO["Repositories<br/>Spring Data JPA"]
        ENT["Entities / DTOs"]
        CTRL --> SVC
        SVC --> REPO
        REPO --> ENT
    end

    DB[("PostgreSQL 17<br/>Docker Compose")]

    API -- "HTTP / JSON" --> CTRL
    REPO --> DB
```

## Stack tecnológico

- Backend: Java 21, Spring Boot 4.1.1, Spring Data JPA, PostgreSQL, SpringDoc OpenAPI
- Frontend: Angular 22, TypeScript, Node.js/NPM
- Base de datos: PostgreSQL 17 ejecutado con Docker Compose

## Estructura del repositorio

- `Backend/proyect/`: proyecto Spring Boot
- `frontend/`: aplicación Angular
- `compose.yml`: configuración de PostgreSQL con Docker
- `README.md`: documentación del proyecto

## Requisitos previos

- Java 21
- Maven o Maven Wrapper incluido (`Backend/proyect/mvnw`)
- Node.js 18+ y npm
- Docker y Docker Compose

## Configuración de la base de datos

La base de datos de la aplicación se configura en `Backend/proyect/src/main/resources/application.properties`.

Debes dejarla apuntando a PostgreSQL local, por ejemplo:

- URL: `jdbc:postgresql://localhost:5432/appdb`
- Usuario: `postgres`
- Contraseña: la definida en la configuración local

También existe un contenedor PostgreSQL listo para levantar desde la raíz del repositorio:

```bash
docker compose up -d postgres
```

## Perfiles del backend

El backend cuenta con perfiles de desarrollo (`dev`) y producción (`prod`). El perfil
activo por defecto se configura como `dev` en
`Backend/proyect/src/main/resources/application.properties`.

- **Desarrollo (`dev`):** usa la configuración de `application-dev.properties` y ejecuta
  `DatabaseSeeder` al iniciar la aplicación. El seeder fabrica y persiste datos artificiales
  coherentes para probar el artefacto y sus flujos sin tener que cargar los registros
  manualmente. La siembra es aditiva: reutiliza tablas que ya contienen datos y completa
  únicamente las tablas vacías. Estos datos son de prueba, no datos reales de producción.
- **Producción (`prod`):** usa `application-prod.properties`, obtiene la conexión a la base
  de datos de las variables `DB_URL`, `DB_USER` y `DB_PASS`, valida el esquema existente y
  desactiva la documentación Swagger. El seeder no se ejecuta en este perfil.

Para iniciar el backend con el perfil de producción, desde `Backend/proyect/`:

```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run
```

## Ejecución local

### 1) Backend

Desde la raíz del repositorio:

```bash
cd Backend/proyect
./mvnw spring-boot:run
```

La aplicación queda disponible en:

- `http://localhost:8080`

La API expone documentación OpenAPI en:

- `http://localhost:8080/swagger-ui/index.html`
- `http://localhost:8080/v3/api-docs`

### 2) Frontend

```bash
cd frontend
npm install
npm start
```

La interfaz Angular se sirve normalmente en:

- `http://localhost:4200`

### 3) Entorno local de pruebas con `start.sh`

`start.sh` está pensado para levantar rápidamente un entorno local de pruebas. Inicia los
servicios de Docker Compose y ejecuta el backend con su perfil `dev` y el frontend mediante
el servidor de desarrollo de Angular (`ng serve`), en una sesión de terminal dividida.
No debe utilizarse como procedimiento de despliegue de producción.

Requisitos adicionales:

- Bash
- Docker con el complemento Docker Compose
- `tmux`
- `fuser` (en Debian/Ubuntu se instala con `sudo apt install psmisc`)

Java 21 y Node.js con npm también deben estar instalados y disponibles en el `PATH`.

Desde la raíz del repositorio, para pruebas locales, ejecuta:

```bash
./start.sh
```

El script construye e inicia los servicios declarados en Compose y abre una sesión de `tmux`
llamada `managewithease`, con el backend en un panel y el frontend en el otro. El frontend
instala sus dependencias con `npm i` antes de iniciar Angular.

**Aviso:** el script termina forzosamente cualquier proceso que esté usando los puertos
`8080` o `4200`, elimina los contenedores e imágenes locales de Compose (`docker compose
down --rmi local --remove-orphans`) antes de reconstruirlos y reemplaza cualquier sesión de
`tmux` existente llamada `managewithease`. No elimina los volúmenes de Docker, por lo que
los datos de PostgreSQL se conservan. Por estas acciones y porque usa servidores de
desarrollo, está destinado a pruebas, no a producción.

La sesión queda adjunta a la terminal. Para separarte sin detener los servicios, pulsa
`Ctrl+b` y luego `d`; para volver a entrar, ejecuta:

```bash
tmux attach -t managewithease
```

Para detener el entorno, vuelve a la sesión y termina los procesos de backend y frontend
con `Ctrl+c` en cada panel. Después cierra la sesión de `tmux` con:

```bash
tmux kill-session -t managewithease
```

### 4) Despliegue de producción con Docker Compose

En producción, los servicios deben desplegarse y administrarse mediante Docker Compose, con
el backend configurado para usar el perfil `prod` y sus variables `DB_URL`, `DB_USER` y
`DB_PASS`. No se debe ejecutar `start.sh` como despliegue, ya que arranca servidores de
desarrollo y elimina procesos, contenedores e imágenes locales antes de iniciar.

El `compose.yml` incluido actualmente en el repositorio solo define el servicio PostgreSQL;
no contiene servicios de backend ni frontend. Por tanto, para desplegar toda la aplicación
en producción se necesita una definición Compose de despliegue que incluya esos servicios y
su configuración de producción. El comando `docker compose up -d postgres` levanta
únicamente la base de datos definida en el archivo actual.

## Arquitectura actual

El backend usa la estructura típica de Spring Boot:

- `Controller/`: controladores REST
- `Service/`: lógica de negocio (`@Service` concretos, sin interfaz + implementación)
- `Repository/`: acceso a datos con JPA
- `Entity/`: entidades persistentes
- `DTO/`: cuerpos de request y respuestas de algunos endpoints

Entidades persistentes:

- `Talento`
- `Tribu`
- `Celula`
- `Iniciativa`
- `Soporte`
- `DetalleIniciativa`
- `TalentoCelula`
- `TribuFacilitadores`
- `CelulaEstrategas`
- `Especialidad`
- `TalentoEspecialidad`

El frontend se organiza por feature en `frontend/src/app/features/<modulo>/`, con un modelo,
un servicio HTTP (`@Service()`), el componente de listado y el diálogo de alta/edición. Las
rutas viven en `src/app/app.routes.ts` y las páginas en `src/app/pages/`.

### Catálogos editables

Los cargos, roles y estados de iniciativa se guardan en la tabla `catalogo_opcion` y se
administran desde `/api/catalogos`. Los tipos disponibles son `CARGO`, `ROL` y
`ESTADO_INICIATIVA`.

- `TalentoController` sirve los cargos y roles desde el catálogo en `/api/talentos/cargo` y `/api/talentos/rol`.
- `TalentoCelulaController` sirve el rol de célula desde el mismo catálogo de roles en `/api/talentoCel/rolCelula`.
- `IniciativaFormDialog` carga los estados de iniciativa desde `/api/catalogos?tipo=ESTADO_INICIATIVA`.
- La pantalla `/configuracion` del frontend permite crear, editar y eliminar las opciones.

## Módulos y API

Las rutas base son inconsistentes entre controladores (por ejemplo `/api/talentos` y `api/iniciativa`) y las rutas de colección suelen terminar en `/`. Cada controlador expone, en general, listado, consulta por id, creación, actualización y eliminación:

| Módulo | Ruta base |
| --- | --- |
| Talentos | `/api/talentos` (incluye `/paginado`, `/seguimiento`, `/cargo`, `/rol`) |
| Tribus | `/api/tribu` |
| Células | `/api/celula` (incluye `/paginado`) |
| Iniciativas | `api/iniciativa` (incluye `/paginado`) |
| Soporte | `api/soporte` |
| Detalle de iniciativa | `api/detalle` |
| Talentos por célula | `api/talentoCel` (incluye `/celula/{id}`, `/conteo/`, `/rolCelula`) |
| Facilitadores de tribu | `/api/tribu-facilitador` |
| Estrategas de célula | `/api/celula-estratega` |
| Especialidades | `/api/especialidades` |
| Talento–especialidad | `/api/talento-especialidad` |
| KPI | `/api/kpi` (incluye `/ocupacion-empresa`) |
| Catálogos | `/api/catalogos` (filtra con `?tipo=CARGO`, `ROL` o `ESTADO_INICIATIVA`) |

## Estado del proyecto

El repositorio tiene backend y frontend conectados para los flujos principales:

- Las rutas de Angular existen en `frontend/src/app/app.routes.ts` y todas las pantallas del menú están implementadas.
- Los controladores de `Tribu`, `Celula`, `Soporte` y el resto de módulos están implementados.
- Los formularios de talento, integrantes de célula e iniciativa cargan sus opciones desde los catálogos del backend.
- La pantalla `/configuracion` permite administrar los catálogos de cargos, roles y estados de iniciativa.
- La documentación interactiva de la API está disponible con el perfil `dev`.

## Guía de contribución

1. Mantener el backend y el frontend coherentes con los cambios de dominio.
2. Actualizar `application.properties` localmente sin subir credenciales reales al repositorio.
3. Preferir agregar endpoints y servicios con estructura Spring limpia y nombres consistentes.
4. Seguir la organización por feature del frontend al añadir pantallas o formularios.
5. Revisar la documentación Swagger para validar contratos de APIs.

## Sugerencias

- Evitar credenciales fijas en archivos locales y usar variables de entorno también en desarrollo.
- Unificar las rutas base de la API y la convención de barras finales.

## Resumen

ManageWithEase es una aplicación para la gestión operativa de talento y organización interna. El backend Spring Boot expone la API REST de todos los módulos y el frontend Angular consume esa API con pantallas de listado, detalle y formularios de alta/edición.

