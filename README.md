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

