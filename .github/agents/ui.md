# UI/UX Design System & Guidelines: Enterprise & Elegant Style

Este documento define las reglas de diseño visual y de experiencia de usuario para nuestro artefacto de programación. El objetivo es lograr una interfaz **empresarial, altamente organizada, limpia y elegante**. El agente de codificación debe seguir estas reglas estrictamente al generar componentes, vistas y estilos.

---

## 1. Arquitectura Visual y Organización
El diseño debe transmitir orden, estructura y control. No se permite la saturación de elementos.

*   **Estructura de Rejilla (Grid):** Utilizar un sistema de rejilla estricto (ej. CSS Grid o Flexbox) para alinear todos los componentes. Nada debe quedar flotando de forma asimétrica.
*   **Densidad de Información:** Moderada-Baja. Priorizar el espacio para que los datos complejos sean legibles.
*   **Jerarquía de Contenido:** 
    *   La información más crítica se ubica arriba a la izquierda.
    *   Uso de tarjetas (Cards) con bordes sutiles para agrupar información relacionada.

---

## 2. Paleta de Colores (Enterprise & Sophisticated)
Se utilizará una paleta corporativa moderna, evitando colores primarios saturados o brillantes.

*   **Fondo Principal (60%):** Tonos neutros sofisticados. 
    *   *Modo Claro:* Blancos rotos o grises extremadamente claros (ej. `#F8FAFC`, `#F1F5F9`).
    *   *Modo Oscuro:* Grises azulados profundos o negros suavizados (ej. `#0F172A`, `#1E293B`).
*   **Color Secundario/Superficies (30%):** Grises de contraste suave para tarjetas, barras laterales y paneles (ej. `#FFFFFF` en modo claro, `#1E293B` en modo oscuro).
*   **Color de Acento (10%):** Azul corporativo, verde esmeralda profundo o púrpura ejecutivo. Solo se usa para acciones principales, estados activos o elementos clave (ej. `#2563EB` o `#059669`).
*   **Colores de Estado:** Mantener semántica limpia (Éxito: verde suave, Error: rojo vino/crimson, Advertencia: ámbar).

---

## 3. Tipografía y Jerarquía Textual
La legibilidad es la máxima prioridad del diseño empresarial.

*   **Fuentes Permitidas:** Sans-serif profesionales y limpias (Recomendadas: `Inter`, `Roboto`, o `Open Sans`).
*   **Jerarquía Estricta:**
    *   `h1`: Títulos principales, peso `Bold` (700), tamaño grande.
    *   `h2` / `h3`: Subsecciones, peso `SemiBold` (600), tamaño mediano.
    *   `Body`: Texto de lectura, peso `Regular` (400), color gris oscuro/claro de alto contraste (nunca negro puro `#000` sobre blanco puro `#FFF`).
*   **Capitalización:** Uso de *Sentence case* (solo la primera letra en mayúscula) para botones y etiquetas para mantener la elegancia. Evitar el uso excesivo de mayúsculas sostenidas (`UPPERCASE`).

---

## 4. Espaciado y Geometría (Spacing & Borders)
El secreto de la elegancia empresarial radica en la consistencia de sus márgenes y esquinas.

*   **Sistema de Espaciado (Padding/Margin):** Basado estrictamente en múltiplos de **8px** (8px, 16px, 24px, 32px, 48px). No usar valores aleatorios.
*   **Bordes Redondeados (Border Radius):** Sutiles y consistentes. 
    *   Botones y elementos pequeños: `6px` o `8px` (`rounded-md`).
    *   Tarjetas, modales y paneles: `12px` (`rounded-xl`).
    *   *Regla:* Evitar esquinas completamente cuadradas (transmiten antigüedad) y esquinas demasiado circulares (transmiten un tono informal/infantil).
*   **Sombras (Box Shadows):** Extremadamente sutiles y difusas (`shadow-sm` o `shadow-md`). Deben dar una ligera sensación de elevación, no verse sucias.

---

## 5. Componentes y Consistencia Visual
Cualquier fragmento de código generado debe respetar los siguientes estándares de componentes:

*   **Botones (Buttons):**
    *   *Primario:* Color de acento con texto en alto contraste.
    *   *Secundario:* Fondo transparente con borde sutil o fondo gris muy claro.
    *   *Estados:* Implementar obligatoriamente transiciones suaves (`transition-all duration-200`) para los estados `:hover` (oscurecer ligeramente) y `:active`.
*   **Formularios (Inputs):** Campos limpios con bordes grises suaves. Al hacer foco (`:focus`), el borde debe cambiar al color de acento con un anillo de luz tenue (`ring-2 ring-offset-0`).
*   **Iconografía:** Usar un único paquete de iconos vectoriales lineales (ej. `Lucide Icons` o `Heroicons`). Todos los iconos deben tener el mismo grosor de línea (`stroke-width: 1.5` o `2`).

---

## 6. Instrucciones de Implementación para el Agente AI
Al escribir o modificar código para esta interfaz, debes:
1. Asegurarte de que cada componente tenga suficiente *padding* interno (mínimo 16px para tarjetas).
2. Agrupar la información en secciones claramente delimitadas visualmente (separadores sutiles de `1px` o cambios de fondo).
3. Mantener el diseño responsivo, pero priorizando la vista de escritorio (*Desktop-first* o *Desktop-optimized*), ya que los entornos empresariales se consumen principalmente en pantallas grandes.
4. No añadir decoraciones innecesarias, degradados llamativos ni animaciones agresivas. La elegancia es minimalista.
