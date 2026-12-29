#!/usr/bin/env node
import { spawnSync } from 'node:child_process';
import { copyFileSync, existsSync, readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const envPath = resolve(raiz, '.env');
const envExamplePath = resolve(raiz, '.env.example');
const FRONTEND_URL = 'http://localhost:4200';
const BACKEND_URL = 'http://localhost:8080';
const BACKEND_CHECK_URL = 'http://127.0.0.1:8080/api/catalogos?tipo=CARGO';

const PERFILES = {
  dev: 'dev',
  desarrollo: 'dev',
  desarrollador: 'dev',
  development: 'dev',
  prod: 'prod',
  produccion: 'prod',
  'producción': 'prod',
  production: 'prod',
};

function normalizarPerfil(valor) {
  if (!valor) {
    return null;
  }
  return PERFILES[valor.trim().toLowerCase()] ?? null;
}

function perfilDeEnv() {
  if (!existsSync(envPath)) {
    return 'dev';
  }
  const contenido = readFileSync(envPath, 'utf8');
  for (const linea of contenido.split(/\r?\n/)) {
    const coincidencia = linea.match(/^\s*(?:export\s+)?SPRING_PROFILE\s*[:=]\s*(.*?)\s*$/);
    if (coincidencia && coincidencia[1]) {
      return coincidencia[1].replace(/^['"]|['"]$/g, '');
    }
  }
  return 'dev';
}

function ejecutar(comando, argumentos, opciones = {}) {
  const resultado = spawnSync(comando, argumentos, {
    cwd: raiz,
    stdio: 'inherit',
    ...opciones,
  });
  if (resultado.error) {
    console.error(`No se pudo ejecutar '${comando}': ${resultado.error.message}`);
    return 1;
  }
  return resultado.status ?? 1;
}

const argumentoPerfil = process.argv[2];
let perfil;
if (argumentoPerfil) {
  perfil = normalizarPerfil(argumentoPerfil);
  if (!perfil) {
    console.error(
      `Perfil no válido: '${argumentoPerfil}'. Usa 'dev' (desarrollador) o 'prod' (producción).`,
    );
    process.exit(1);
  }
} else {
  const perfilEnv = perfilDeEnv();
  perfil = normalizarPerfil(perfilEnv);
  if (!perfil) {
    console.error(
      `SPRING_PROFILE='${perfilEnv}' no es válido. Usa 'dev' o 'prod' en .env o pásalo como argumento.`,
    );
    process.exit(1);
  }
}

if (!existsSync(envPath)) {
  if (!existsSync(envExamplePath)) {
    console.error('No existe .env ni .env.example en la raíz del repositorio.');
    process.exit(1);
  }
  copyFileSync(envExamplePath, envPath);
  console.log('Se creó .env a partir de .env.example.');
}

const dockerInfo = spawnSync('docker', ['info'], { cwd: raiz, stdio: 'ignore' });
if (dockerInfo.error || dockerInfo.status !== 0) {
  console.error(
    'Docker no está disponible. Inicia Docker Desktop y vuelve a ejecutar el despliegue.',
  );
  process.exit(1);
}

const entorno = {
  ...process.env,
  SPRING_PROFILE: perfil,
  SPRING_PROFILES_ACTIVE: perfil,
};
const descripcionPerfil = perfil === 'dev' ? 'desarrollo' : 'producción';

console.log(
  `Construyendo y levantando los contenedores en perfil '${perfil}' (${descripcionPerfil})...`,
);
const estadoDespliegue = ejecutar('docker', ['compose', 'up', '-d', '--build', '--wait'], {
  env: entorno,
});
if (estadoDespliegue !== 0) {
  console.error('El despliegue de Docker Compose falló.');
  ejecutar('docker', ['compose', 'logs', '--tail', '80', 'backend', 'frontend', 'postgres'], {
    env: entorno,
  });
  process.exit(estadoDespliegue);
}

ejecutar('docker', ['compose', 'ps'], { env: entorno });

async function esperarHttp(url, intentos = 30, intervaloMs = 2000) {
  for (let intento = 1; intento <= intentos; intento += 1) {
    try {
      const respuesta = await fetch(url, { signal: AbortSignal.timeout(5000) });
      if (respuesta.status >= 200 && respuesta.status < 400) {
        return respuesta.status;
      }
    } catch {
      // El servicio aún puede estar arrancando; se reintenta.
    }
    if (intento < intentos) {
      await new Promise((resolver) => setTimeout(resolver, intervaloMs));
    }
  }
  return null;
}

console.log('Verificando que el frontend y el backend respondan...');
const [frontendStatus, backendStatus] = await Promise.all([
  esperarHttp('http://127.0.0.1:4200/'),
  esperarHttp(BACKEND_CHECK_URL),
]);

if (frontendStatus === null || backendStatus === null) {
  if (frontendStatus === null) {
    console.error(`El frontend no respondió en ${FRONTEND_URL}.`);
  }
  if (backendStatus === null) {
    console.error(`El backend no respondió en ${BACKEND_URL}.`);
  }
  ejecutar(
    'docker',
    ['compose', 'logs', '--tail', '120', 'backend', 'frontend', 'postgres'],
    { env: entorno },
  );
  process.exit(1);
}

console.log(`\nDespliegue completado correctamente (perfil ${perfil} - ${descripcionPerfil}):`);
console.log(`- Frontend: ${FRONTEND_URL}`);
console.log(`- Backend: ${BACKEND_URL}`);
if (perfil === 'dev') {
  console.log(`- Swagger: ${BACKEND_URL}/swagger-ui/index.html`);
  console.log('- Datos de demostración: activos (DatabaseSeeder)');
} else {
  console.log('- Swagger: desactivado en producción');
  console.log('- Datos de demostración: desactivados');
}
