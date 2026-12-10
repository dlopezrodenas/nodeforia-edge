# Especificaciones: Rediseño del Diálogo "Agregar Tabla de Datos"

## Información General

| Campo | Valor |
|-------|-------|
| **Proyecto** | NodeForIA - Sistema de Reportes |
| **Componente** | Diálogo de Configuración de Tablas |
| **Fecha** | Octubre 2026 |
| **Versión** | 2.0 |

---

## 1. Objetivo

Rediseñar el diálogo "Agregar tabla de datos" para mejorar la experiencia de usuario, haciéndolo más visual, intuitivo y acorde al estilo moderno de la aplicación NodeForIA.

---

## 2. Paleta de Colores NodeForIA (Actualizada)

Basada en el análisis de la aplicación actual:

| Uso | Color | Hex | Aplicación |
|-----|-------|-----|------------|
| **Verde Principal** | Verde oscuro | `#0d4f3c` | Barra lateral, header |
| **Verde Secundario** | Verde medio | `#1a5f4a` | Elementos interactivos, hover |
| **Verde Claro** | Verde suave | `#4a9b7f` | Bordes, separadores |
| **Acento Dorado** | Amarillo/Oro | `#d4af37` | Logo, botones primarios, destacados |
| **Acento Amarillo** | Amarillo claro | `#f4d03f` | Notificaciones, advertencias |
| **Fondo Principal** | Blanco | `#ffffff` | Fondo de contenido |
| **Fondo Secundario** | Gris muy claro | `#f8f9fa` | Tarjetas, paneles |
| **Texto Principal** | Gris oscuro | `#212529` | Texto principal |
| **Texto Secundario** | Gris medio | `#6c757d` | Labels, placeholders |
| **Borde** | Gris claro | `#dee2e6` | Bordes de inputs |
| **Error** | Rojo suave | `#dc3545` | Mensajes de error |
| **Éxito** | Verde brillante | `#28a745` | Confirmaciones |

---

## 3. Tipografía

- **Familia principal**: Inter, system-ui, -apple-system, sans-serif
- **Títulos**: 16px-20px, peso 600, color `#212529`
- **Cuerpo**: 14px, peso 400, color `#495057`
- **Labels**: 12px-13px, peso 500, color `#6c757d`
- **Texto pequeño**: 11px-12px, peso 400

---

## 4. Estructura del Nuevo Diálogo

### 4.1 Layout General (Desktop)

```
┌─────────────────────────────────────────────────────────────────────────┐
│  [←]  Agregar Tabla de Datos                                        [×] │
│         Configura las columnas y el origen de los datos                 │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  📋 INFORMACIÓN GENERAL                                         │   │
│  │                                                                 │   │
│  │  Nombre de la tabla *              Tipo de tabla *              │   │
│  │  ┌─────────────────────────┐      ┌─────────────────────────┐  │   │
│  │  │ Ej: Reporte mensual     │      │ Entidades y valores     │  │   │
│  │  │                         │      │ actuales              ▼ │  │   │
│  │  └─────────────────────────┘      └─────────────────────────┘  │   │
│  │                                                                 │   │
│  │  Descripción (opcional)                                         │   │
│  │  ┌─────────────────────────────────────────────────────────┐   │   │
│  │  │ Descripción breve de la tabla...                        │   │   │
│  │  └─────────────────────────────────────────────────────────┘   │   │
│  │                                                                 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  📊 COLUMNAS                                    [+ Añadir columna] │   │
│  │                                                                 │   │
│  │  ┌─────────────────────────────────────────────────────────┐   │   │
│  │  │ ⋮⋮  🟢 Presión Atmosférica                    ⚙️   🗑️    │   │   │
│  │  │     Telemetría • Sensor Principal • presion              │   │   │
│  │  │     [NUMBER] [hPa]                                       │   │   │
│  │  └─────────────────────────────────────────────────────────┘   │   │
│  │                                                                 │   │
│  │  ┌─────────────────────────────────────────────────────────┐   │   │
│  │  │ ⋮⋮  🟡 Temperatura Calculada                  ⚙️   🗑️    │   │   │
│  │  │     Fórmula • column("temp_raw") * 1.8 + 32              │   │   │
│  │  │     [NUMBER] [°F]                                        │   │   │
│  │  └─────────────────────────────────────────────────────────┘   │   │
│  │                                                                 │   │
│  │  ┌─────────────────────────────────────────────────────────┐   │   │
│  │  │ ⋮⋮  🔵 Fecha de Registro                      ⚙️   🗑️    │   │   │
│  │  │     Time • Formato: DD/MM/YYYY HH:mm                     │   │   │
│  │  │     [DATETIME]                                           │   │   │
│  │  └─────────────────────────────────────────────────────────┘   │   │
│  │                                                                 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  ⏱️  VENTANA DE TIEMPO                              [Configurar ▼] │   │
│  │                                                                 │   │
│  │  [● Tiempo Real]  [○ Historial]        🕐 Últimos: 1 hora  [▼] │   │
│  │                                                                 │   │
│  │  Agregación: Ninguna [▼]    Valores máx: [========●=====] 50000 │   │
│  │                                                                 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  🎨 ESTILOS (Opcional)                              [Mostrar ▼] │   │
│  │                                                                 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│                                              [Cancelar]  [Aplicar ✓]   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 5. Componentes Detallados

### 5.1 Tarjeta de Columna (ColumnCard)

Componente reutilizable para cada columna configurada:

```
┌─────────────────────────────────────────────────────────────────┐
│ ⋮⋮  [icono-tipo]  [Nombre Alias]                    ⚙️   🗑️    │
│      ─────────────────────────────────────────────────────────  │
│      [Tipo] • [Detalle específico del tipo]                     │
│      [TipoDato] [Unidad]                                        │
└─────────────────────────────────────────────────────────────────┘
```

**Estados visuales:**

| Estado | Apariencia |
|--------|-----------|
| **Default** | Fondo `#f8f9fa`, borde `#dee2e6`, sombra sutil |
| **Hover** | Fondo `#e9ecef`, borde `#4a9b7f`, cursor grab |
| **Arrastrando** | Opacidad 60%, borde `#d4af37`, sombra pronunciada |
| **Seleccionada** | Borde `#d4af37` 2px, fondo `#fffbf0` |

**Iconos por tipo:**
- 🟢 **Telemetría**: Círculo verde con icono de señal/antena
- 🟡 **Fórmula**: Círculo amarillo con fx
- 🔵 **Time**: Círculo azul con reloj
- ⚪ **Constante**: Círculo gris con #

---

### 5.2 Modal de Configuración de Columna

Al hacer clic en ⚙️ o "Añadir columna":

```
┌─────────────────────────────────────────────────────────────────┐
│  Configurar Columna                                         [×] │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Alias (nombre visible) *                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Ej: Presión Atmosférica                                 │   │
│  └─────────────────────────────────────────────────────────┘   │
│  💡 Este será el nombre de la columna en la tabla               │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  TIPO DE DATO                                           │   │
│  │                                                         │   │
│  │  ┌───────────┐ ┌───────────┐ ┌───────────┐ ┌─────────┐ │   │
│  │  │    ⚪     │ │    🟡     │ │    🟢     │ │   🔵    │ │   │
│  │  │ Constante │ │  Fórmula  │ │ Telemetría│ │  Time   │ │   │
│  │  │           │ │           │ │ (activo)  │ │         │ │   │
│  │  └───────────┘ └───────────┘ └───────────┘ └─────────┘ │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  CONFIGURACIÓN DE TELEMETRÍA                            │   │
│  │                                                         │   │
│  │  Entidad *                                              │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │ 🔍 Buscar entidad...                          ▼ │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │ ○ Lote automático de prueba                     │   │   │
│  │  │ ○ Sensor temperatura exterior                   │   │   │
│  │  │ ● Sensor presión principal          [Seleccionado]│  │   │
│  │  │ ○ Medidor humedad relativa                      │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  │  Clave de telemetría *                                  │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │ 🔍 Buscar clave...                            ▼ │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │ ○ temperatura                                   │   │   │
│  │  │ ● presion                           [Seleccionado]│  │   │
│  │  │ ○ humedad                                       │   │   │
│  │  │ ○ timestamp                                     │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  │  ┌─────────────────────────────────────────────────┐   │   │
│  │  │ 🟢 Conectado  •  Último valor: 1013.25 hPa      │   │   │
│  │  │    Hace 2 minutos                               │   │   │
│  │  └─────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ─────────────────────────────────────────────────────────────  │
│                                                                 │
│  Formato de datos                                               │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐ │
│  │ Tipo: NUMBER  ▼ │  │ Unidad: hPa     │  │ Decimales: 2    │ │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘ │
│                                                                 │
│                                              [Cancelar]  [Guardar] │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### 5.3 Configuraciones por Tipo de Columna

#### 5.3.1 Constante ⚪

```
┌─────────────────────────────────────────────────────────┐
│  CONFIGURACIÓN DE CONSTANTE                             │
│                                                         │
│  Valor constante *                                      │
│  ┌─────────────────────────────────────────────────┐   │
│  │ 1013.25                                         │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  Tipo de dato                                           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐       │
│  │  Texto  │ │ Número  │ │ Booleano│ │  Fecha  │       │
│  │         │ │ (activo)│ │         │ │         │       │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘       │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

#### 5.3.2 Fórmula 🟡

```
┌─────────────────────────────────────────────────────────┐
│  CONFIGURACIÓN DE FÓRMULA                           [?] │
│                                                         │
│  Expresión matemática *                                 │
│  ┌─────────────────────────────────────────────────┐   │
│  │ column("temp_raw") * 1.8 + 32                   │   │
│  │                                                 │   │
│  │                                                 │   │
│  └─────────────────────────────────────────────────┘   │
│  💡 Usa column("id") para referenciar otras columnas    │
│                                                         │
│  [📖 Ver documentación de funciones]                    │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

**Panel de ayuda contextual (al hacer clic en [?]):**

```
┌─────────────────────────────────────────────────────────┐
│  Ayuda: Fórmulas                                    [×] │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Sintaxis básica:                                       │
│  • column("id") - Referencia a otra columna             │
│  • Operadores: + - * / % ^ ( )                          │
│                                                         │
│  Funciones disponibles:                                 │
│  ┌─────────────────────────────────────────────────┐   │
│  │ Matemáticas:  abs, sqrt, pow, round, floor, ceil│   │
│  │ Estadísticas: avg, sum, min, max, count         │   │
│  │ Lógicas:      if, and, or, not                  │   │
│  │ Texto:        concat, upper, lower, trim        │   │
│  │ Fecha:        now, dateAdd, dateDiff            │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  Ejemplos:                                              │
│  ┌─────────────────────────────────────────────────┐   │
│  │ • column("a") + column("b")                     │   │
│  │ • avg(column("t1"), column("t2"), column("t3")) │   │
│  │ • if(column("x") > 100, "Alto", "Bajo")         │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

#### 5.3.3 Telemetría 🟢

```
┌─────────────────────────────────────────────────────────┐
│  CONFIGURACIÓN DE TELEMETRÍA                            │
│                                                         │
│  Entidad *                                              │
│  ┌─────────────────────────────────────────────────┐   │
│  │ 🔍 [Sensor de presión principal]              ▼ │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  Clave de telemetría *                                  │
│  ┌─────────────────────────────────────────────────┐   │
│  │ 🔍 [presion]                                  ▼ │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  Vista previa en tiempo real:                           │
│  ┌─────────────────────────────────────────────────┐   │
│  │ 🟢 1013.25 hPa          Actualizado: hace 2 min │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

#### 5.3.4 Time 🔵

```
┌─────────────────────────────────────────────────────────┐
│  CONFIGURACIÓN DE TIME                                  │
│                                                         │
│  Esta columna mostrará la fecha/hora de los datos       │
│  de telemetría asociados.                               │
│                                                         │
│  Formato de visualización                               │
│  ┌─────────────────────────────────────────────────┐   │
│  │ DD/MM/YYYY HH:mm:ss                           ▼ │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  Opciones:                                              │
│  [✓] Usar zona horaria local del usuario                │
│  [ ] Mostrar solo fecha                                 │
│  [ ] Mostrar solo hora                                  │
│  [ ] Incluir milisegundos                               │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## 6. Selector de Ventana de Tiempo

Basado en tu diseño actual, adaptado a la nueva paleta:

```
┌─────────────────────────────────────────────────────────────────┐
│  ⏱️  Ventana de tiempo                              [⚙️]  [×]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────┐  ┌─────────────────┐                      │
│  │  [ Tiempo Real ] │  │   [ Historial ] │        UTC+02:00 [▼]│
│  │    (activo)     │  │                 │                      │
│  └─────────────────┘  └─────────────────┘                      │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                         │   │
│  │   [● Últimos]   [○ Relativo]   [○ Absoluto]            │   │
│  │                                                         │   │
│  │   Duración                                              │   │
│  │   ┌─────────────────────────────────────────────────┐   │   │
│  │   │  1 hora                                       ▼ │   │   │
│  │   └─────────────────────────────────────────────────┘   │   │
│  │                                                         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  Agregación                          Valores máximos            │
│  ┌─────────────────────────┐        ┌─────────────────────────┐│
│  │ Ninguno               ▼ │        │ [════════●═════] 50000  ││
│  └─────────────────────────┘        └─────────────────────────┘│
│                                                                 │
│  [✓] Guardar como ventana predeterminada                        │
│                                                                 │
│                                              [Cancelar]  [Actualizar] │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## 7. Estilos de Tabla (Sección Colapsable)

```
┌─────────────────────────────────────────────────────────────────┐
│  🎨 Estilos de tabla                                [Ocultar ▲] │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────────┐  ┌─────────────────────────┐      │
│  │    ESTILO CABECERA      │  │     ESTILO FILAS        │      │
│  │                         │  │                         │      │
│  │  Tamaño fuente (px)     │  │  Tamaño fuente (px)     │      │
│  │  ┌─────────────────┐    │  │  ┌─────────────────┐    │      │
│  │  │ 14              │    │  │  │ 13              │    │      │
│  │  └─────────────────┘    │  │  └─────────────────┘    │      │
│  │                         │  │                         │      │
│  │  Fuente                 │  │  Fuente                 │      │
│  │  ┌─────────────────┐    │  │  ┌─────────────────┐    │      │
│  │  │ Inter         ▼ │    │  │  │ Inter         ▼ │    │      │
│  │  └─────────────────┘    │  │  └─────────────────┘    │      │
│  │                         │  │                         │      │
│  │  Color texto            │  │  Color texto            │      │
│  │  ┌────┐ #212529         │  │  ┌────┐ #495057         │      │
│  │  │ ██ │                 │  │  │ ██ │                 │      │
│  │  └────┘                 │  │  └────┘                 │      │
│  │                         │  │                         │      │
│  │  Color fondo            │  │  Color fondo            │      │
│  │  ┌────┐ #f8f9fa         │  │  ┌────┐ #ffffff         │      │
│  │  │ ██ │                 │  │  │ ██ │                 │      │
│  │  └────┘                 │  │  └────┘                 │      │
│  │                         │  │                         │      │
│  │  [✓] Negrita            │  │  [✓] Filas alternas     │      │
│  │  [ ] Subrayado          │  │  Color alterno: #f8f9fa │      │
│  │                         │  │                         │      │
│  └─────────────────────────┘  └─────────────────────────┘      │
│                                                                 │
│  Vista previa:                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  Presión    Temperatura    Fecha      Estado           │   │
│  │  ─────────────────────────────────────────────────────  │   │
│  │  1013 hPa   25.4 °C       09/10/2026  ● Activo         │   │
│  │  1012 hPa   25.1 °C       09/10/2026  ● Activo         │   │
│  │  (fila alterna con fondo diferente)                     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## 8. Comportamientos e Interacciones

### 8.1 Drag & Drop para Reordenar Columnas

- **Inicio**: Al hacer clic y mantener en el área ⋮⋮ de la tarjeta
- **Durante**: La tarjeta se vuelve semitransparente (60%), cursor grabbing
- **Indicador**: Línea horizontal dorada (#d4af37) muestra posición de inserción
- **Fin**: Animación suave de 200ms al soltar

### 8.2 Validación en Tiempo Real

| Campo | Validación | Feedback Visual |
|-------|-----------|-----------------|
| Alias | No vacío, único en la tabla | Borde rojo + mensaje si error |
| Fórmula | Sintaxis válida | Borde rojo + tooltip con error específico |
| Entidad | Selección obligatoria | Borde rojo + mensaje |
| Clave | Selección obligatoria | Borde rojo + mensaje |

### 8.3 Estados del Botón Aplicar

| Estado | Condición | Apariencia |
|--------|-----------|------------|
| **Deshabilitado** | Errores de validación presentes | Gris #6c757d, cursor not-allowed |
| **Habilitado** | Todo válido | Verde #0d4f3c, cursor pointer |
| **Hover** | Mouse sobre botón habilitado | Verde oscuro #0a3d2f, elevación |
| **Cargando** | Procesando solicitud | Spinner animado + texto "Aplicando..." |

---

## 9. Responsive Design

### 9.1 Desktop (> 1024px)
- Diálogo centrado, ancho máximo 900px
- Dos columnas para campos relacionados
- Panel de ayuda lateral para fórmulas

### 9.2 Tablet (768px - 1024px)
- Diálogo a pantalla completa con padding 20px
- Una columna para campos
- Panel de ayuda como modal superpuesto

### 9.3 Mobile (< 768px)
- Diálogo a pantalla completa
- Navegación por pestañas: General | Columnas | Tiempo | Estilos
- Teclado virtual optimizado por tipo de campo

---

## 10. Accesibilidad (WCAG 2.1 AA)

| Criterio | Implementación |
|----------|---------------|
| **Contraste** | Mínimo 4.5:1 para texto normal, 3:1 para texto grande |
| **Teclado** | Navegación completa con Tab, Shift+Tab, Enter, Escape |
| **Screen readers** | Labels ARIA, roles, live regions para cambios dinámicos |
| **Focus visible** | Outline dorado 2px en todos los elementos interactivos |
| **Reducción movimiento** | Respetar prefers-reduced-motion |

---

## 11. Animaciones y Transiciones

| Elemento | Animación | Duración | Easing |
|----------|-----------|----------|--------|
| Apertura diálogo | Fade in + scale 0.95→1 | 250ms | ease-out |
| Cierre diálogo | Fade out + scale 1→0.95 | 200ms | ease-in |
| Hover tarjetas | Elevación + sombra | 150ms | ease |
| Drag & drop | Transform suave | 100ms | linear |
| Validación error | Shake horizontal 3px | 300ms | ease-in-out |
| Cambio tipo columna | Slide down + fade in | 300ms | ease-out |
| Colapsar sección | Height auto→0 + opacity | 250ms | ease-in-out |

---

## 12. Mockups de Referencia

> **Nota**: Los mockups están en formato SVG y se pueden importar directamente a Penpot o cualquier herramienta de diseño.

### 12.1 Vista General del Diálogo Principal
![Mockup - Vista General](.//01-dialogo-principal.svg)

**Características:**
- Diseño por pasos claramente definidos
- Paleta de colores verde oscuro (#0D4F3C) y dorado (#D4AF37)
- Tarjetas de columna con drag & drop
- Indicadores visuales por tipo de columna (🟢 Telemetría, 🟡 Fórmula, 🔵 Time)

### 12.2 Configuración de Columna - Tipo Telemetría
![Mockup - Config Telemetría](./02-modal-configuracion-columna.svg)

**Características:**
- Selector visual de tipo de columna
- Dropdown de entidades con búsqueda
- Dropdown de claves dependiente de la entidad
- Vista previa de conexión en tiempo real
- Indicador de estado (🟢 Conectado)

### 12.3 Configuración de Columna - Tipo Fórmula
![Mockup - Config Fórmula](./03-modal-formula.svg)

**Características:**
- Editor de código con números de línea
- Botón de ayuda contextual
- Referencias rápidas a funciones comunes
- Syntax highlighting básico

### 12.4 Configuración de Columna - Tipo Constante
![Mockup - Config Constante](./04-modal-constante.svg)

**Características:**
- Campo de texto simple para valor fijo
- Selector de tipo de dato (Texto, Número, Booleano, Fecha)
- Interfaz minimalista y clara

### 12.5 Configuración de Columna - Tipo Time
![Mockup - Config Time](./05-modal-time.svg)

**Características:**
- Explicación clara del propósito
- Selector de formato de fecha/hora
- Opciones adicionales (zona horaria, solo fecha, etc.)

### 12.6 Selector de Ventana de Tiempo
![Mockup - Ventana Tiempo](./06-ventana-tiempo.svg)

**Características:**
- Toggle principal Tiempo Real / Historial
- Sub-opciones: Últimos, Relativo, Absoluto
- Selector de duración con opciones rápidas
- Control deslizante para valores máximos
- Selector de zona horaria

### 12.7 Estilos de Tabla
![Mockup - Estilos](./07-estilos-tabla.svg)

**Características:**
- Configuración separada para cabecera y filas
- Vista previa en tiempo real
- Opción de filas alternas
- Selectores de color visuales

### 12.8 Panel de Ayuda de Fórmulas
![Mockup - Ayuda](./08-ayuda-formulas.svg)

**Características:**
- Sintaxis básica explicada
- Lista de funciones disponibles
- Ejemplos de uso
- Diseño compacto tipo sidebar

---

## 13. Notas de Implementación

### 13.1 Tecnologías Sugeridas
- **Framework**: React 18+ con TypeScript
- **Estilos**: CSS Modules o Tailwind CSS con configuración personalizada
- **Drag & Drop**: @dnd-kit/core (más moderno y accesible que react-beautiful-dnd)
- **Editor fórmulas**: CodeMirror 6 con modo personalizado
- **Validación**: Zod para schemas de validación
- **Iconos**: Lucide React o Heroicons

### 13.2 Estructura de Componentes

```
components/
├── TableConfigDialog/
│   ├── index.tsx                 # Componente principal
│   ├── GeneralSection.tsx        # Paso 1: Información general
│   ├── ColumnsSection.tsx        # Paso 2: Lista de columnas
│   ├── ColumnCard.tsx            # Tarjeta individual de columna
│   ├── ColumnConfigModal.tsx     # Modal de configuración
│   ├── TimeWindowSection.tsx     # Paso 3: Selector de tiempo
│   ├── StylesSection.tsx         # Paso 4: Estilos (colapsable)
│   ├── types.ts                  # TypeScript types
│   ├── hooks/
│   │   ├── useColumns.ts         # Lógica de columnas
│   │   ├── useValidation.ts      # Validación en tiempo real
│   │   └── useDragAndDrop.ts     # Drag & drop
│   └── utils/
│       ├── formulaParser.ts      # Parser de fórmulas
│       └── colorUtils.ts         # Utilidades de color
```

### 13.3 Consideraciones de Performance
- Lazy loading del editor de fórmulas (CodeMirror)
- Virtualización de listas largas (>100 entidades/claves)
- Debounce 300ms en campos de búsqueda
- Memoización de ColumnCard con React.memo
- Uso de useCallback para handlers estables

---

## 14. Checklist de Entrega

- [ ] Mockups aprobados en Penpot
- [ ] Prototipo interactivo funcional
- [ ] Documentación de componentes (Storybook)
- [ ] Guía de estilo actualizada
- [ ] Tests unitarios (Jest + React Testing Library)
- [ ] Tests de accesibilidad (axe-core)
- [ ] Tests E2E (Cypress/Playwright)
- [ ] Revisión de diseño completada
- [ ] Aprobación de Product Owner

---

*Documento generado el: 9 de Octubre, 2026*
*Versión: 2.0*
*Autor: AI Assistant para NodeForIA*
