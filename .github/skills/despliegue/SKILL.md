---
name: despliegue
description: Despliega, verifica, detiene y consulta el estado local de ManageWithEase usando Docker Compose en perfil de desarrollo (dev) o producción (prod) (PostgreSQL, backend Spring Boot y frontend Angular). Úsala cuando el usuario pida desplegar como desarrollador/en desarrollo o como producción/en producción, levantar, iniciar, arrancar, publicar, ver el estado, revisar logs o detener la aplicación o sus contenedores.
argument-hint: "[dev|prod|estado|logs|detener]"
---

# Despliegue local de ManageWithEase

Este repositorio se despliega localmente con Docker Compose (`compose.yml` en la raíz) y tiene tres servicios: `postgres` (PostgreSQL 17), `backend` (Spring Boot en `:8080`) y `frontend` (Angular en `:4200`).

Ejecuta siempre los comandos desde la raíz del repositorio y responde en español.

## Elegir el perfil (dev o prod)

- Si el usuario pide desplegar **como desarrollador**, **en desarrollo**, **modo dev** o similar: usa el perfil `dev` con `npm run desplegar:dev`.
- Si pide desplegar **como producción**, **en producción**, **modo prod** o similar: usa el perfil `prod` con `npm run desplegar:prod`.
- Si el usuario no indica perfil: usa `npm run desplegar` (respeta `SPRING_PROFILE` de `.env`; si no está definido, usa `dev`). Si es ambiguo y las consecuencias importan, puedes preguntar, pero no bloquees un despliegue claro.
- El perfil se aplica como variable de entorno para ese despliegue, sin modificar el archivo `.env`.
- Diferencias importantes: en `dev` se ejecuta `DatabaseSeeder` con datos de demostración y Swagger queda activo; en `prod` el seeder y Swagger quedan desactivados y se usa `CORS_ALLOWED_ORIGINS` del `.env`. Ambos perfiles usan la misma base de datos y el mismo volumen `postgres_data`.

## Desplegar o actualizar la aplicación

1. Comprueba que Docker esté disponible con `docker info`. Si falla, pide al usuario que inicie Docker Desktop y detente; no sigas intentando.
2. Verifica que exista `.env` en la raíz. Si no existe, créalo copiando `.env.example`:
   - Bash: `cp .env.example .env`
   - PowerShell: `Copy-Item .env.example .env`
   Nunca sobrescribas un `.env` existente, nunca muestres su contenido ni sus credenciales.
3. Ejecuta el comando que corresponda al perfil:
   - Desarrollo: `npm run desplegar:dev`
   - Producción: `npm run desplegar:prod`
   - Sin perfil indicado: `npm run desplegar`
   También puedes usar `node scripts/desplegar.mjs dev` o `node scripts/desplegar.mjs prod`. El script construye y levanta los contenedores con `docker compose up -d --build --wait`, muestra `docker compose ps` y comprueba que el frontend y el backend respondan por HTTP.
4. Si el despliegue falla, revisa `docker compose ps` y `docker compose logs --tail 120 backend frontend postgres`, identifica el error concreto y repórtalo. Solo corrige código o configuración del repositorio si el usuario lo pidió o si el arreglo es claro y está dentro del alcance; vuelve a ejecutar el despliegue tras corregir.
5. Al terminar, informa en español del resultado, del perfil activo y de estas URLs:
   - Frontend: http://localhost:4200
   - Backend: http://localhost:8080
   - Swagger: http://localhost:8080/swagger-ui/index.html (activo en `dev`; desactivado en `prod`)
   - En `dev`, indica que los datos de demostración están activos; en `prod`, que están desactivados.

Nunca ejecutes `docker compose down -v` sin confirmación explícita del usuario: borra el volumen `postgres_data` y con él la base de datos.

## Otras operaciones

- **Estado de los contenedores:** `npm run estado` (o `docker compose ps`).
- **Logs:** `docker compose logs --tail 100 backend frontend` (añade `-f` solo si el usuario quiere seguirlos en vivo).
- **Detener sin borrar datos:** `npm run detener` (o `docker compose down`). Conserva el volumen de PostgreSQL.
- **Cambiar de perfil:** vuelve a ejecutar `npm run desplegar:dev` o `npm run desplegar:prod`; Docker recrea el backend con el nuevo perfil.
- **Reconstruir tras cambios de código:** vuelve a ejecutar el despliegue del perfil deseado.
- **Si npm no está disponible pero Docker sí:** ejecuta `docker compose up -d --build --wait` desde la raíz con la variable de entorno `SPRING_PROFILE=dev` o `SPRING_PROFILE=prod` (y `SPRING_PROFILES_ACTIVE` con el mismo valor), y verifica los servicios por HTTP.

## Límites

- Este flujo es únicamente de despliegue local con Docker Compose, no un despliegue a la nube.
- No modifiques `.env` ni lo agregues a Git (ya está en `.gitignore`).
- No borres volúmenes, imágenes ni contenedores ajenos a este proyecto.
