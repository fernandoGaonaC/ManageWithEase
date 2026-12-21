const fs = require('fs');

// Toma la variable de entorno que le pasa Docker Compose
const apiUrl = process.env.API_URL || 'http://localhost:8080';

// Contenido exacto para src/app/core/api.config.ts
const envConfigFile = `export const API_BASE_URL = '${apiUrl}';\n`;

fs.mkdirSync('./src/app/core', { recursive: true });
fs.writeFileSync('./src/app/core/api.config.ts', envConfigFile);

console.log(`Archivo src/app/core/api.config.ts generado con API_BASE_URL: ${apiUrl}`);
