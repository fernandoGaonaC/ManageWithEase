# ManageWithEase

Aplicación para gestionar personal operativo y su organización por tribus, células, talentos, iniciativas y soportes.

## Descripción general

El proyecto está compuesto por dos partes:

- Backend en Java con Spring Boot para la lógica empresarial y persistencia.
- Frontend en Angular para la capa de presentación.

La estructura real del repositorio indica que la funcionalidad principal aún está enfocada en el backend, mientras que el frontend aparece como proyecto base en desarrollo.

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

## Arquitectura actual

El backend usa la estructura típica de Spring Boot:

- `Controller/`: controladores REST
- `Service/`: lógica de negocio
- `Repository/`: acceso a datos con JPA
- `Entity/`: entidades persistentes
- `DTO/`: carpeta disponible en el proyecto, aunque aún no se evidencia uso fuerte

Entidades y módulos detectados:

- `Talento`
- `Tribu`
- `Celula`
- `Iniciativa`
- `Soporte`
- `DetalleIniciativa`
- `TalentoCelula`

La API actual evidencia operaciones principales para `Talento` e `Iniciativa`, con endpoints en rutas bajo `/api/...`.

## Flujos principales detectados

### Talentos

El controlador `TalentoController` expone endpoints bajo `/api/talentos`:

- `GET /api/talentos/`
- `POST /api/talentos/`
- `DELETE /api/talentos/{id}`

### Iniciativas

El controlador `IniciativaController` expone endpoints bajo `api/iniciativa`:

- `GET api/iniciativa/`
- `POST api/iniciativa/`
- `DELETE api/iniciativa/{id}`

## Estado del proyecto

El repositorio tiene una base funcional del backend y una app Angular inicializada, pero no está completo ni conectado completamente en la UI:

- `frontend/src/app/app.routes.ts` está vacío.
- Algunos controladores como `TribuController`, `CelulaController` y `SoporteController` están vacíos o todavía no implementados.
- La lógica más avanzada visible está centrada en la gestión de talentos e iniciativas.

## Guía de contribución

1. Mantener el backend y el frontend coherentes con los cambios de dominio.
2. Actualizar `application.properties` localmente sin subir credenciales reales al repositorio.
3. Preferir agregar endpoints y servicios con estructura Spring limpia y nombres consistentes.
4. Cuando se complete la UI, definir rutas y componentes Angular en `frontend/src/app`.
5. Revisar la documentación Swagger para validar contratos de APIs.

## Sugerencias

- Definir una estrategia de configuración con variables de entorno para evitar credenciales fijas en archivos locales.
- Completar la capa REST para los modelos restantes (`Tribu`, `Celula`, `Soporte`).
- Continuar con la integración real entre Angular y Spring Boot para que la interfaz represente el flujo de negocio completo.

## Resumen

ManageWithEase es un proyecto en evolución para la gestión operativa de talento y organización interna. El backend es la parte más madura y documentalmente accesible, mientras que el frontend requiere continuación para convertirse en la capa de interacción completa del sistema.

