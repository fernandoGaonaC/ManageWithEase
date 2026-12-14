# Plan de pruebas de la página Iniciativas

## Alcance

Pruebas E2E para la pantalla de listado `/iniciativas`: carga de iniciativas y relaciones, tabla y gráfico, paginación, acceso al detalle, creación y edición desde diálogo, eliminación con confirmación y estados de carga, vacío y error. Los endpoints deben interceptarse con datos controlados para evitar dependencia del backend real.

**Seed:** `frontend/seed.spec.ts`

## 1. Listado, tabla y gráfico

**Archivo:** `frontend/tests/iniciativas/listado.spec.ts`

### 1.1. Mostrar iniciativas

1. Interceptar `GET /api/iniciativa/paginado` con dos iniciativas, `GET /api/iniciativa/` con todas las iniciativas, y las consultas de células y talentos con sus datos relacionados.
   - Se muestra el encabezado **Iniciativas**, el subtítulo y el botón **Nueva iniciativa**.
   - La tabla contiene las columnas ID, Nombre, Estado, Avance, Célula, Líder, Inicio, Fin y Acciones.
   - Los valores de cada iniciativa se presentan en la fila correspondiente.
   - Las fechas se muestran en formato `dd/MM/yyyy` y el avance como porcentaje.
   - Los nombres de célula y talento se resuelven desde las listas relacionadas.
   - Si no existe el nombre de una relación, se presenta el fallback con su ID.
   - El gráfico muestra **Iniciativas por estado** y resume el listado completo, no solo la página visible.

### 1.2. Navegar al detalle

1. Hacer clic sobre una fila.
   - La ruta cambia a `/iniciativas/{id_planview}` correspondiente.
2. Volver al listado, enfocar una fila y activar Enter; repetir con Espacio.
   - Ambas teclas navegan al detalle de esa iniciativa.
3. Activar Editar o Eliminar desde una fila.
   - El clic en la acción no activa la navegación de la fila.

## 2. Paginación

**Archivo:** `frontend/tests/iniciativas/paginacion.spec.ts`

### 2.1. Cambiar página y tamaño

1. Interceptar una colección de más de diez iniciativas y avanzar a la segunda página.
   - La consulta usa `page=1` y `size=10`.
   - Se muestran las filas de la segunda página y el paginador refleja el total y la página actual.
   - El paginador se deshabilita durante la petición y vuelve a habilitarse al completarla.
2. Cambiar el tamaño de página a cinco.
   - La consulta usa `page=0` y `size=5`.
   - El listado vuelve a la primera página y presenta hasta cinco filas.

### 2.2. Recuperar una página con contenido

1. Simular una respuesta vacía para una página posterior con `totalElements` mayor que cero.
   - Se solicita automáticamente la página anterior.
   - Se muestran los registros recuperados y el paginador indica el índice correcto.
   - La pantalla no queda en un estado vacío incorrecto.

## 3. Creación y edición

**Archivos:** `frontend/tests/iniciativas/formulario.spec.ts`, `crear.spec.ts` y `editar.spec.ts`

### 3.1. Validar el formulario de creación

1. Abrir **Nueva iniciativa**.
   - El diálogo muestra ID Planview, nombre, estado, célula, líder, personas, capacidad, fecha inicio, fecha fin, descripción y seguimiento.
   - Las opciones de células y talentos se cargan desde sus endpoints.
2. Intentar guardar sin completar los campos requeridos.
   - Los campos obligatorios muestran validación.
   - No se envía la solicitud POST.
3. Probar ID, personas o capacidad no positivos, además de textos que excedan su longitud máxima.
   - Se muestran los errores de validación correspondientes.
   - No se envía POST mientras el formulario sea inválido.

### 3.2. Crear una iniciativa válida

1. Completar el formulario con datos válidos, incluyendo estado, célula, líder y fechas, y guardar.
   - Se envía `POST /api/iniciativa/` con los datos ingresados.
   - Las fechas se serializan como `YYYY-MM-DD`.
   - Ante una respuesta exitosa, el diálogo se cierra.
   - Se muestra **Iniciativa creada correctamente.**
   - Se actualizan el listado y el gráfico para incluir la iniciativa.
2. Simular un error HTTP en el POST.
   - El diálogo permanece abierto y muestra **No se pudo guardar la iniciativa. Intenta nuevamente.**
   - El botón Guardar vuelve a estar habilitado al terminar la petición.

### 3.3. Editar una iniciativa

1. Abrir **Editar** en una fila existente.
   - El diálogo precarga los valores de la iniciativa.
   - ID Planview está bloqueado para edición.
   - Las fechas existentes se muestran correctamente en el datepicker.
2. Modificar los campos editables y guardar.
   - Se envía `PUT /api/iniciativa/{id_planview}` con los cambios.
   - Las fechas se serializan como `YYYY-MM-DD`.
   - Ante una respuesta exitosa, el diálogo se cierra, se muestra **Iniciativa actualizada correctamente.** y se refrescan tabla y gráfico.
3. Abrir el formulario y cancelar.
   - El diálogo se cierra sin enviar PUT ni cambiar el listado.

## 4. Eliminación

**Archivo:** `frontend/tests/iniciativas/eliminar.spec.ts`

### 4.1. Cancelar eliminación

1. Pulsar Eliminar en una fila.
   - Se muestra una confirmación con el nombre de la iniciativa y el aviso de que la acción no se puede deshacer.
2. Elegir **Cancelar**.
   - No se envía DELETE.
   - La fila permanece visible.

### 4.2. Confirmar eliminación

1. Pulsar Eliminar y confirmar.
   - Se envía `DELETE /api/iniciativa/{id_planview}`.
   - Se muestra **Iniciativa eliminada.**
   - Se actualizan listado y gráfico.
   - Si la página queda vacía y aún hay registros, se recupera la última página con contenido.
2. Simular error HTTP en DELETE.
   - Se muestra **No se pudo eliminar la iniciativa.**
   - La interfaz no representa la eliminación como exitosa.

## 5. Estados del listado

**Archivo:** `frontend/tests/iniciativas/estados.spec.ts`

1. Retrasar la respuesta de `GET /api/iniciativa/paginado`.
   - Se muestra **Cargando iniciativas…** mientras la petición está pendiente.
2. Responder con una página vacía.
   - Se muestra el icono `flag` y **No hay iniciativas registradas.**
   - No se muestra tabla ni gráfico sin iniciativas.
3. Responder con HTTP 500.
   - Se muestra **No se pudieron cargar las iniciativas. Verifica que el backend esté activo.**
   - La carga termina y el encabezado y botón **Nueva iniciativa** permanecen disponibles.
