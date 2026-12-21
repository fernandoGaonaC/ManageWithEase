# Plan de pruebas de la página Células

## Alcance

Pruebas E2E para el listado `/celulas`: tabla y relaciones con tribus y talentos, gráfico de talentos por célula, navegación al detalle, paginación, creación y edición desde diálogo, eliminación con confirmación y estados de carga, vacío y error. Las APIs se interceptan con datos controlados para no depender del backend real.

**Seed:** `frontend/seed.spec.ts`

## 1. Listado, relaciones y gráfico

**Archivo:** `frontend/tests/celulas/listado.spec.ts`

### 1.1. Mostrar células y columnas

1. Interceptar `GET /api/celula/paginado` con células con líder asignado y sin líder, además de `GET /api/tribu/` y `GET /api/talentos/` con sus relaciones.
   - Se muestra el encabezado **Células**, el subtítulo y el botón **Nueva célula**.
   - La tabla contiene las columnas ID, Nombre, Tribu, Líder, Talentos requeridos y Acciones.
   - Las filas muestran los datos de las células correspondientes.
   - La tribu y el líder se muestran por nombre cuando existen en las respuestas relacionadas.
   - Una célula sin líder muestra **Sin líder**.
   - Si no se encuentra la tribu o el líder relacionado, se muestra el fallback **Tribu #{id}** o **Talento #{id}**.

### 1.2. Mostrar el gráfico de talentos por célula

1. Interceptar `GET /api/talentoCel/conteo/` con conteos asociados a células.
   - Se muestra el gráfico **Talentos por célula**.
   - Cada barra representa el nombre de la célula y su número de talentos.
   - El gráfico representa la respuesta completa de conteo, no solamente las filas de la página actual.

### 1.3. Navegar al detalle

1. Hacer clic sobre una fila.
   - La aplicación navega a `/celula/{id_celula}` para la célula seleccionada.
2. Enfocar la fila y activar Enter; repetir con Espacio.
   - Ambas teclas navegan al detalle de esa célula.
3. Pulsar Editar o Eliminar desde una fila.
   - Se abre la acción correspondiente sin navegar al detalle de la fila.

## 2. Paginación

**Archivo:** `frontend/tests/celulas/paginacion.spec.ts`

### 2.1. Cambiar página y tamaño

1. Interceptar más de diez células y avanzar a la segunda página.
   - La solicitud a `/api/celula/paginado` usa `page=1` y `size=10`.
   - Se muestran las filas de la segunda página y el paginador refleja total y página actual.
   - El paginador queda deshabilitado mientras se carga la página y se habilita al finalizar.
2. Cambiar el tamaño de página a cinco.
   - La solicitud usa `page=0` y `size=5`.
   - El listado vuelve a la primera página y presenta hasta cinco células.

### 2.2. Recuperar una página con contenido

1. Simular una respuesta vacía en una página posterior con `totalElements` mayor que cero.
   - Se solicita automáticamente la página anterior.
   - Se muestran las células recuperadas y el paginador indica el índice correcto.
   - La pantalla no queda en un estado vacío incorrecto.

## 3. Creación y edición

**Archivos:** `frontend/tests/celulas/formulario.spec.ts`, `crear.spec.ts` y `editar.spec.ts`

### 3.1. Validar el formulario de creación

1. Abrir **Nueva célula**.
   - El diálogo muestra Nombre, Tribu, Líder y Talentos requeridos.
   - Las opciones de tribu se cargan desde `GET /api/tribu/`.
   - Las opciones de líder se cargan desde `GET /api/talentos/`.
2. Intentar guardar con los campos requeridos vacíos.
   - El nombre, la tribu y el líder muestran los mensajes de validación.
   - No se envía POST mientras el formulario sea inválido.
3. Ingresar un nombre con más de 80 caracteres o un valor negativo para talentos requeridos.
   - Se aplican las validaciones de longitud y valor mínimo.
   - No se envía POST mientras el formulario sea inválido.
4. Probar `talento_requerido = 0`.
   - El valor es aceptado porque el mínimo permitido es cero.

### 3.2. Crear célula válida y manejar error

1. Completar los campos con datos válidos, seleccionar una tribu y un líder, e iniciar el guardado.
   - Se envía `POST /api/celula/` con `nombre`, `id_lider`, `id_tribu` y `talento_requerido`.
   - Ante una respuesta exitosa, el diálogo se cierra.
   - Se muestra **Célula creada correctamente.**
   - Se actualizan el listado y el gráfico de conteos.
2. Simular un error HTTP en POST.
   - El diálogo permanece abierto y muestra **No se pudo guardar la célula. Intenta nuevamente.**
   - Guardar vuelve a estar disponible al terminar la petición.

### 3.3. Editar célula existente

1. Abrir **Editar** en una fila.
   - El diálogo precarga nombre, tribu, líder y talentos requeridos.
2. Cambiar los valores y guardar.
   - Se envía `PUT /api/celula/{id_celula}` con los nuevos valores.
   - Ante una respuesta exitosa, se cierra el diálogo, se muestra **Célula actualizada correctamente.** y se refresca el listado.
3. Cancelar la edición.
   - El diálogo se cierra sin enviar PUT ni cambiar los datos del listado.

## 4. Eliminación

**Archivo:** `frontend/tests/celulas/eliminar.spec.ts`

### 4.1. Cancelar eliminación

1. Pulsar Eliminar en una fila.
   - La confirmación indica el nombre de la célula y advierte que la acción no se puede deshacer.
2. Elegir **Cancelar**.
   - No se envía DELETE y la célula permanece visible.

### 4.2. Confirmar eliminación

1. Pulsar Eliminar y confirmar.
   - Se envía `DELETE /api/celula/{id_celula}`.
   - Se muestra **Célula eliminada.**
   - Se actualiza el listado y se refresca el gráfico de conteos.
   - Si la página queda vacía y aún hay células, se recupera la última página con contenido.
2. Simular error HTTP en DELETE.
   - Se muestra **No se pudo eliminar la célula.**
   - La interfaz no representa la eliminación como exitosa.

## 5. Estados del listado

**Archivo:** `frontend/tests/celulas/estados.spec.ts`

1. Retrasar `GET /api/celula/paginado`.
   - Se muestra **Cargando células…** mientras la petición está pendiente.
   - El encabezado y el botón **Nueva célula** permanecen disponibles.
2. Responder con una página vacía.
   - Se muestra el icono `diversity_3` y **No hay células registradas.**
   - No se muestran filas de tabla inexistentes.
   - El gráfico conserva el estado que corresponde a su respuesta de conteo.
3. Responder la consulta paginada con HTTP 500.
   - Se muestra **No se pudieron cargar las células. Verifica que el backend esté activo.**
   - El encabezado y el botón **Nueva célula** siguen disponibles.
