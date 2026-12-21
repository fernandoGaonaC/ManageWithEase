# Plan de pruebas de la página Talentos

## Alcance

Pruebas E2E para la página de listado `/talentos`: presentación de datos, gráfico de ocupación por empresa, paginación, acceso a información de talento, altas, ediciones, eliminación y estados de carga, vacío y error. Se interceptan las APIs con respuestas controladas para evitar depender del backend real.

**Seed:** `frontend/seed.spec.ts`

## 1. Listado de talentos

**Archivo:** `frontend/tests/talentos/listado.spec.ts`

### 1.1. Mostrar datos y columnas

1. Interceptar `GET /api/talentos/paginado` con talentos que incluyan valores completos y opcionales nulos.
   - Se muestra el encabezado **Talentos**, el subtítulo y el botón **Nuevo talento**.
   - La tabla contiene las columnas Usuario, Nombre, Empresa, Cargo, Rol, Celular, Ocupación y Acciones.
   - Cada fila presenta los valores correspondientes.
   - Cargo o rol nulos se muestran como `-`; ocupación nula se muestra como `—`.
   - La ocupación numérica se muestra con dos decimales y el estilo refleja los valores críticos (0 y 100) y normales.

### 1.2. Abrir la información de talento

1. Hacer clic sobre una fila.
   - La ruta cambia a `/talento/{id}` para el talento seleccionado.
2. Enfocar una fila y activar Enter; repetir con Espacio.
   - Ambas teclas navegan a la información del talento.
3. Pulsar Editar o Eliminar dentro de una fila.
   - La acción abre su diálogo sin activar la navegación de la fila.

## 2. Gráfico de ocupación por empresa

**Archivo:** `frontend/tests/talentos/ocupacion-empresa.spec.ts`

### 2.1. Mostrar resumen por empresa

1. Interceptar `GET /api/kpi/ocupacion-empresa` con un promedio general y empresas con conteos de talentos disponibles, en ocupación óptima y sobrecargados.
   - Se muestra el gráfico **Ocupación de talento por empresa**.
   - Con empresas disponibles, se muestra el promedio general como porcentaje.
   - El gráfico representa las empresas y las series Disponible (<50%), Óptima (50-85%) y Sobrecargada (>85%).
2. Responder con `empresas: []`.
   - Se muestra **No hay talentos registrados para comparar por empresa.**
   - El listado de talentos permanece disponible.

### 2.2. Error de carga del gráfico

1. Responder `GET /api/kpi/ocupacion-empresa` con error HTTP.
   - El listado y sus acciones siguen utilizables.
   - Se registra el estado visible del área del gráfico; el componente actualmente conserva el indicador **Cargando ocupación...** cuando la consulta falla.

## 3. Paginación

**Archivo:** `frontend/tests/talentos/paginacion.spec.ts`

### 3.1. Cambiar página y tamaño

1. Interceptar más de diez talentos y avanzar a la segunda página.
   - La solicitud a `/api/talentos/paginado` usa `page=1` y `size=10`.
   - Se muestran las filas de la segunda página y el paginador refleja el total y la página actual.
   - El paginador queda deshabilitado durante la petición y vuelve a habilitarse al terminar.
2. Cambiar el tamaño de página a cinco.
   - La solicitud usa `page=0` y `size=5`.
   - El listado vuelve a la primera página y presenta hasta cinco filas.

### 3.2. Recuperar una página con contenido

1. Simular una respuesta vacía en una página posterior con `totalElements` mayor que cero.
   - Se solicita automáticamente la página anterior.
   - Se muestran los talentos recuperados y el paginador indica el índice correcto.
   - La pantalla no queda en un estado vacío incorrecto.

## 4. Creación y edición

**Archivos:** `frontend/tests/talentos/formulario.spec.ts`, `crear.spec.ts` y `editar.spec.ts`

### 4.1. Validar el formulario de creación

1. Abrir **Nuevo talento**.
   - El diálogo muestra Usuario, Nombre, Empresa, Cargo, Rol y Celular.
   - Las opciones de cargo se cargan desde `GET /api/talentos/cargo`.
   - Las opciones de rol se cargan desde `GET /api/talentos/rol`.
2. Intentar guardar sin completar los campos requeridos.
   - Se muestran los errores de campos obligatorios.
   - Guardar permanece deshabilitado y no se envía POST.
3. Probar Usuario con más de ocho caracteres y Celular con más de diez.
   - Se muestran los errores de longitud máxima y no se envía POST.

### 4.2. Crear talento válido y manejar error

1. Completar todos los campos con datos válidos, eligiendo cargo y rol, y guardar.
   - Se envía `POST /api/talentos/` con los datos recortados de espacios al inicio/final.
   - El diálogo se cierra ante una respuesta exitosa.
   - Se muestra **Talento creado correctamente.**
   - El listado se actualiza e incluye el nuevo talento.
2. Simular error HTTP en POST.
   - El diálogo permanece abierto y muestra **No se pudo guardar el talento. Intenta nuevamente.**
   - El botón Guardar vuelve a habilitarse al terminar la petición.

### 4.3. Editar talento existente

1. Abrir **Editar** en una fila.
   - El diálogo precarga los datos existentes.
   - Usuario aparece bloqueado para edición.
2. Cambiar los campos editables y guardar.
   - Se envía `PUT /api/talentos/{id}` con los nuevos valores.
   - El diálogo se cierra ante una respuesta exitosa.
   - Se muestra **Talento actualizado correctamente.** y se refresca el listado.
3. Cancelar la edición.
   - El diálogo se cierra sin enviar PUT ni cambiar los datos del listado.

## 5. Eliminación

**Archivo:** `frontend/tests/talentos/eliminar.spec.ts`

### 5.1. Cancelar eliminación

1. Pulsar Eliminar en una fila.
   - La confirmación indica el nombre y usuario del talento y avisa que la acción no se puede deshacer.
2. Elegir **Cancelar**.
   - No se envía DELETE y el talento permanece en la tabla.

### 5.2. Confirmar eliminación

1. Pulsar Eliminar y confirmar.
   - Se envía `DELETE /api/talentos/{id}`.
   - Se muestra **Talento eliminado.** y se actualiza el listado.
   - Si la página queda vacía y aún hay talentos, se recupera la última página con contenido.
2. Simular error HTTP en DELETE.
   - Se muestra **No se pudo eliminar el talento.**
   - La interfaz no representa la eliminación como exitosa.

## 6. Estados del listado

**Archivo:** `frontend/tests/talentos/estados.spec.ts`

1. Retrasar la respuesta de `GET /api/talentos/paginado`.
   - Se muestra **Cargando talentos…** mientras la petición está pendiente.
   - El encabezado y el botón **Nuevo talento** permanecen disponibles.
2. Responder con una página vacía.
   - Se muestra el icono `badge` y **No hay talentos registrados.**
   - No se muestra una tabla con filas ficticias.
3. Responder la consulta paginada con HTTP 500.
   - Se muestra **No se pudieron cargar los talentos. Verifica que el backend esté activo.**
   - El encabezado y el botón **Nuevo talento** permanecen disponibles.
