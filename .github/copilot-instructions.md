# Instrucciones para GitHub Copilot

La documentación, los comentarios y las respuestas del repositorio están en español. Lee `AGENTS.md` para conocer la arquitectura, las capas y los comandos del proyecto.

## Despliegue local

Cuando el usuario pida desplegar, levantar, iniciar, arrancar, publicar o detener la aplicación, o consultar sus contenedores, usa la skill `despliegue` (`.github/skills/despliegue/SKILL.md`). En resumen, desde la raíz del repositorio:

- Desplegar como desarrollador / en desarrollo (perfil `dev`): `npm run desplegar:dev`.
- Desplegar como producción / en producción (perfil `prod`): `npm run desplegar:prod`.
- Desplegar sin indicar perfil: `npm run desplegar` (respeta `SPRING_PROFILE` de `.env`; por defecto `dev`).
- El perfil se aplica como variable de entorno durante el despliegue, sin modificar `.env`.
- Estado: `npm run estado` (`docker compose ps`).
- Detener sin borrar datos: `npm run detener` (`docker compose down`).
- Si falta `.env`, créalo copiando `.env.example`; nunca sobrescribas el `.env` existente ni muestres sus credenciales.
- Si Docker no responde, pide al usuario que inicie Docker Desktop y detente.
- Nunca ejecutes `docker compose down -v` sin confirmación explícita del usuario: borra el volumen de PostgreSQL.

URLs tras desplegar: frontend http://localhost:4200, backend http://localhost:8080 y Swagger http://localhost:8080/swagger-ui/index.html (activo en `dev`, desactivado en `prod`). En `dev` los datos de demostración están activos; en `prod` están desactivados. Informa siempre el resultado y el perfil activo en español.
