# Taller Evaluación Unidad N°2 — Deccos Tienda Web

---

## Dónde se gestionan los usuarios

### Login
- URL: `http://localhost:8080/ingresar`
- El formulario envía a `/ingresar` (POST), Spring Security lo procesa.

### Usuarios de prueba (definidos en `src/main/resources/data.sql`)

| Email | Contraseña | Nombre |
|---|---|---|
| jperez@123.cl | 1234 | José Pérez |
| asoto@123.cl | 4321 | Andrea Soto |

### Base de datos H2 (solo en desarrollo)
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:tiendadb`
- Usuario: `sa` / Contraseña: *(vacía)*
- Tabla de clientes: `CLI_CLIENTES`

### Clases involucradas

| Clase | Ubicación | Responsabilidad |
|---|---|---|
| `Cliente` | `clientes/Cliente.java` | Entidad de dominio |
| `ClienteRepository` | `clientes/ClienteRepository.java` | Acceso a BD |
| `ClienteService` | `clientes/ClienteService.java` | Interfaz de servicio |
| `ClienteServiceImpl` | `clientes/ClienteServiceImpl.java` | Implementación |
| `AuthService` | `tienda/service/AuthService.java` | Integración con Spring Security |
| `Usuario` | `tienda/adapter/Usuario.java` | Wrapper de Cliente para Spring Security |

---

## Actividad 1 — Menú dinámico

### Patrón de diseño: **Adapter**

**Problema:** El menú espera objetos que implementen `ItemMenu`, pero el catálogo entrega objetos `Categoria` con una interfaz completamente distinta.

**Por qué Adapter:** Permite que `Categoria` (clase existente que no podemos modificar) sea compatible con `ItemMenu` sin cambiar ninguna de las dos clases. El adapter actúa como puente, traduciendo la interfaz de `Categoria` a la que exige el menú.

**Por qué NO otros patrones:**
- *Decorator*: sirve para agregar comportamiento a un objeto, no para cambiar su interfaz.
- *Facade*: simplifica múltiples interfaces, no adapta una a otra.
- *Composite*: organiza jerarquías, pero no resuelve la incompatibilidad de interfaces.

### Archivos implementados

| Archivo | Rol |
|---|---|
| `tienda/menu/ItemMenu.java` | Interfaz objetivo (ya existía) |
| `tienda/menu/EnlaceMenu.java` | Implementación para enlaces estáticos |
| `tienda/menu/CategoriaMenuAdapter.java` | **Adapter:** adapta `Categoria` → `ItemMenu` |
| `tienda/menu/MenuBuilder.java` | Construye la lista completa del menú |
| `tienda/controller/MenuControllerAdvice.java` | Expone el menú a todas las vistas |

### Cómo funciona

1. `MenuControllerAdvice` llama a `CategoriaService.getCategorias()`.
2. `MenuBuilder` recibe la lista plana de categorías y construye un mapa `padre_id → [hijos]`.
3. Por cada categoría raíz (`padre == null`) crea un `CategoriaMenuAdapter` que construye recursivamente los hijos.
4. El resultado final es la lista: Inicio / Categorías (con subcategorías anidadas) / Ubicación / Contacto.

### Diagramas UML
- Diagrama de clases: `docs/actividad1.puml`
- Diagrama de secuencia: `docs/actividad1-secuencia.puml`

---

## Actividad 2 — Productos como Avisos

### Patrón de diseño: **Adapter**

**Problema:** El componente `bodegaje` maneja `Producto` y el sitio web necesita `Aviso`. Ambas clases tienen estructura distinta y pertenecen a componentes separados.

**Por qué Adapter:** `ProductoAvisoAdapter` extiende `Aviso` y recibe un `Producto` en el constructor, traduciendo sus atributos. Así la vista trabaja siempre con `Aviso` sin saber nada de `Producto`, y los componentes bodegaje y catálogo siguen sin acoplarse.

**Lógica de conversión:**

| Campo Aviso | Origen |
|---|---|
| `titulo` | `producto.getNombre()` |
| `sku` | `producto.getSku()` |
| `precio` | `producto.getCosto() * 1.30` (30% utilidad) |
| `imagen` | `producto.getImagen()` |
| `stock` | Suma de `Stock.getCantidad()` de todas las bodegas |
| `categoria` | `ClasificacionRepository` → `CategoriaService.getCategoriaPorSku(sku)` |

**Nota sobre categorías:** Los productos se clasifican en **subcategorías** (ej. lámpara → Comedor). Al filtrar por categoría padre (ej. Lámparas), `AvisoServiceImpl` expande recursivamente todos los descendientes con el método `idsConDescendientes`.

### Archivos implementados

| Archivo | Rol |
|---|---|
| `tienda/adapter/ProductoAvisoAdapter.java` | **Adapter:** convierte `Producto` → `Aviso` |
| `tienda/service/AvisoService.java` | Interfaz del servicio de avisos |
| `tienda/service/AvisoServiceImpl.java` | Orquesta `BodegajeService` + `CategoriaService` |
| `catalogo/service/CategoriaService.java` | Agrega `getCategoriaPorSku(sku)` |
| `catalogo/service/CategoriaServiceImpl.java` | Implementa usando `ClasificacionRepository` |
| `tienda/controller/TiendaController.java` | Inyecta `AvisoService`, implementa `inicio()` y `categoria()` |

### Diagramas UML
- Diagrama de clases: `docs/actividad2.puml`
- Diagrama de secuencia: `docs/actividad2-secuencia.puml`

---

## Actividad 3 — Usuario anónimo

### Patrón de diseño: **Null Object**

**Problema:** La plantilla `nav.html` accede a `#authentication.principal.cliente.nombre`. Cuando no hay sesión, Spring Security pone `null` como principal, causando `NullPointerException`.

**Por qué Null Object:** En lugar de hacer chequeos `if (usuario != null)` en la vista o en el controlador, se provee un objeto `UsuarioAnonimo` que implementa la misma interfaz que `Usuario` pero con datos neutros (nombre "Anónimo"). La vista nunca recibe `null`.

**Por qué NO otros patrones:**
- *Proxy*: añade control de acceso o indirección, no resuelve ausencia de objeto.
- *Strategy*: cambia comportamiento en tiempo de ejecución, el problema aquí es simplemente la ausencia de valor.
- *Factory*: crea objetos, pero no reemplaza la ausencia de un objeto.

### Archivos implementados / modificados

| Archivo | Cambio |
|---|---|
| `tienda/adapter/UsuarioAnonimo.java` | Ya existía — `new Cliente("","Anónimo","","")` |
| `SecurityConfig.java` | Se habilitó `.anonymous(a -> a.principal(new UsuarioAnonimo()))` |
| `templates/includes/nav.html` | Reemplazado fragmento USUARIO Y CARRO con `data-th-object="${#authentication.principal.cliente}"` |

### Cómo funciona

1. Si el usuario **no está autenticado**: Spring Security asigna `UsuarioAnonimo` como principal. La plantilla lee `cliente.nombre` → `"Anónimo"`.
2. Si el usuario **está autenticado**: Spring Security asigna el `Usuario` real cargado por `AuthService`. La plantilla lee el nombre real del cliente.
3. En ambos casos `#authentication.principal.cliente` siempre es un objeto válido, nunca `null`.

### Diagramas UML
- Diagrama de clases: `docs/actividad3.puml`
- Diagrama de secuencia: `docs/actividad3-secuencia.puml`

---

## Resumen de archivos creados / modificados

### Archivos nuevos
```
tienda/menu/EnlaceMenu.java
tienda/menu/CategoriaMenuAdapter.java
tienda/menu/MenuBuilder.java
tienda/adapter/ProductoAvisoAdapter.java
tienda/service/AvisoService.java
tienda/service/AvisoServiceImpl.java
docs/actividad1.puml
docs/actividad1-secuencia.puml
docs/actividad2.puml
docs/actividad2-secuencia.puml
docs/actividad3.puml
docs/actividad3-secuencia.puml
```

### Archivos modificados
```
tienda/controller/MenuControllerAdvice.java   → inyecta CategoriaService, llama MenuBuilder
tienda/controller/TiendaController.java       → inyecta AvisoService, implementa inicio() y categoria()
catalogo/service/CategoriaService.java        → agrega getCategoriaPorSku()
catalogo/service/CategoriaServiceImpl.java    → inyecta ClasificacionRepository, implementa método
SecurityConfig.java                           → habilita anonymous con UsuarioAnonimo
templates/includes/nav.html                   → fragmento de usuario con Thymeleaf Security
build.gradle                                  → compatibilidad Java 17+
```

---

## Checklist de entrega

| Ítem | Estado |
|---|---|
| Actividad 1 — código implementado | ✅ |
| Actividad 1 — diagrama de clases UML | ✅ `actividad1.puml` |
| Actividad 1 — diagrama de secuencia | ✅ `actividad1-secuencia.puml` |
| Actividad 1 — justificación patrón Adapter | ✅ en este documento |
| Actividad 2 — código implementado | ✅ |
| Actividad 2 — diagrama de clases UML | ✅ `actividad2.puml` |
| Actividad 2 — diagrama de secuencia | ✅ `actividad2-secuencia.puml` |
| Actividad 2 — justificación patrón Adapter | ✅ en este documento |
| Actividad 3 — código implementado | ✅ |
| Actividad 3 — diagrama de clases UML | ✅ `actividad3.puml` |
| Actividad 3 — diagrama de secuencia | ✅ `actividad3-secuencia.puml` |
| Actividad 3 — justificación patrón Null Object | ✅ en este documento |
| Documento Word/PDF (Arial 12, interlineado 1.15) | ⚠️ pendiente: copiar este contenido a Word |
| Nombre de archivo: TuNombre_TuApellido | ⚠️ pendiente: renombrar al exportar |
| Código fuente en ZIP o GitHub público | ⚠️ pendiente: comprimir o subir repo |
