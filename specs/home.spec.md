# Plan de pruebas de la página Home

## Application Overview

Plan E2E para la página de Inicio (/home) de ManageWithEase. Cubre carga inicial y redirección, indicadores administrativos, ocupación por empresa, tabla de talentos con mayor ocupación, paginación, estados de carga/error/vacío y adaptabilidad responsive.

## Test Scenarios

### 1. Carga y estructura del home

**Seed:** `seed.spec.ts`

#### 1.1. Carga inicial y redirección desde raíz

**File:** `tests/home/carga-inicial.spec.ts`

**Steps:**
  1. Abrir la URL raíz de la aplicación.
    - expect: Redirige automáticamente a /home.
    - expect: Se muestra el título Inicio.
    - expect: Se muestra el subtítulo de bienvenida.
    - expect: Los componentes del dashboard comienzan a cargar sus datos.
    - expect: No hay errores de navegación.
  2. Recargar /home.
    - expect: La URL permanece en /home.
    - expect: El encabezado sigue visible.
    - expect: Los componentes vuelven a solicitar sus datos.
    - expect: No se duplican encabezados ni secciones.

#### 1.2. Indicadores administrativos

**File:** `tests/home/indicadores.spec.ts`

**Steps:**
  1. Interceptar KPI con tarjetas válidas.
    - expect: Los KPIs se muestran en la cuadrícula.
    - expect: Cada tarjeta muestra etiqueta, valor e icono.
    - expect: El progreso queda limitado entre 0% y 100%.
    - expect: Los datos opcionales se muestran solo cuando existen.
    - expect: Una tarjeta con link navega al destino configurado.
  2. Simular error HTTP en KPI.
    - expect: Se muestra la alerta de indicadores administrativos.
    - expect: Se usa el icono y estilo de error.
    - expect: La sección de seguimientos sigue disponible.
    - expect: No se renderizan tarjetas vacías.

#### 1.3. Ocupación por empresa

**File:** `tests/home/ocupacion-empresa.spec.ts`

**Steps:**
  1. Responder ocupacion-empresa con éxito.
    - expect: Desaparece el indicador de carga.
    - expect: No se muestra alerta de error.
    - expect: La estructura del dashboard permanece estable.
  2. Responder ocupacion-empresa con HTTP 500.
    - expect: Se muestra el mensaje de ocupación por empresa.
    - expect: El resto del home sigue renderizado.
    - expect: La alerta usa el estilo visual de error.

#### 1.4. Tabla de mayor ocupación

**File:** `tests/home/seguimientos.spec.ts`

**Steps:**
  1. Responder seguimiento con hasta cinco talentos.
    - expect: Se muestra la sección Talentos con mayor ocupación.
    - expect: Se muestra el subtítulo explicativo.
    - expect: Se muestra el distintivo Top con el total.
    - expect: La tabla contiene #, Usuario, Cargo, Rol y Ocupación.
    - expect: Las filas muestran posición y ocupación entre 0% y 100%.
  2. Comprobar datos parciales.
    - expect: Cargo y rol ausentes se muestran como —.
    - expect: Las barras usan danger desde 100%, warning desde 80% y accent por debajo.
    - expect: Las posiciones respetan la página actual.
    - expect: La tabla puede desplazarse horizontalmente en móvil.

#### 1.5. Paginación de seguimientos

**File:** `tests/home/paginacion.spec.ts`

**Steps:**
  1. Navegar a la segunda página cuando existen más de cinco talentos.
    - expect: La solicitud usa page=1, size=5 y sort=ocupacion,desc.
    - expect: Se actualizan las filas sin conservar contenido obsoleto.
    - expect: Las posiciones continúan desde la segunda página.
    - expect: El paginador refleja el total y página actual.
    - expect: El paginador vuelve a habilitarse al terminar.
  2. Abrir una página sin elementos.
    - expect: No se conserva la tabla anterior.
    - expect: Se usa el estado vacío o se evita crear filas falsas.
    - expect: No hay bucles de carga ni errores falsos.

#### 1.6. Estados de seguimiento

**File:** `tests/home/seguimientos-estados.spec.ts`

**Steps:**
  1. Retrasar la respuesta de seguimientos.
    - expect: Se muestra Cargando seguimientos….
    - expect: El paginador queda deshabilitado.
    - expect: La tarjeta conserva su estructura.
  2. Responder con una colección vacía.
    - expect: Se muestra el icono insights.
    - expect: Se muestra No hay seguimientos disponibles.
    - expect: No se renderiza la tabla ni el paginador con filas falsas.
  3. Responder seguimientos con HTTP 500.
    - expect: Se muestra el mensaje de error del backend.
    - expect: No se muestra el estado vacío ni una tabla engañosa.
    - expect: Las secciones superiores permanecen visibles.

#### 1.7. Responsividad del home

**File:** `tests/home/responsividad.spec.ts`

**Steps:**
  1. Usar viewport móvil de 375 × 667.
    - expect: Encabezado y subtítulo siguen visibles.
    - expect: Los KPIs ocupan una columna.
    - expect: La tabla se desplaza horizontalmente sin desbordar.
    - expect: El paginador permanece dentro del contenedor.
  2. Usar viewport tablet de 768 × 1024.
    - expect: Los KPIs usan dos columnas cuando hay suficientes datos.
    - expect: Los textos y controles no se solapan.
    - expect: La tabla permanece legible o desplazable.
  3. Usar viewport escritorio de 1440 × 900.
    - expect: Los KPIs usan hasta tres columnas.
    - expect: La tabla ocupa el ancho disponible.
    - expect: Los estados de carga, error y vacío conservan el diseño enterprise.
    - expect: No aparecen elementos cortados ni desbordes horizontales.
