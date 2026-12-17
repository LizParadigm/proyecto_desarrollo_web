# Changelog

Todos los cambios relevantes del proyecto. Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [2.0.0] - 2026-12-16

Migración de JSF 2.1 / Java 6 / Tomcat 7 a Jakarta Faces 4.0 / Java 17 / GlassFish 7.1, sin cambios de
comportamiento, y nueva funcionalidad de filtrado y paginación del catálogo.

### Añadido

- **Filtrado y paginación del catálogo** (Fase 3). Formulario sobre la tabla con búsqueda por texto
  (clave, nombre, marca y descripción, sin distinguir mayúsculas), categoría, "sólo disponibles" y
  2/5/10 artículos por página, con navegación `<< < > >>`.
  - `modelo/FiltroCatalogo.java`: lógica de filtrado y paginación en memoria sobre `Articulo.buscarTodos()`.
    Se eligió en memoria para no modificar el acceso a datos heredado ni añadir SQL concatenado.
  - `ConsultaArticulos`: criterios, acciones (`filtrar`, `limpiar`, `primera`, `anterior`, `siguiente`,
    `ultima`) y `getLista()` devuelve solo la página actual.
  - `consultarCatalogo.xhtml`: nuevo `h:form id="filtro"`; `estilos.css`: reglas `.filtroCatalogo` y `.paginacion`.
- **Pruebas automatizadas** con JUnit 5.14:
  - Unitarias (27): validadores propios, roles de `Identificado`, disponibilidad de `Articulo`,
    texto de `EdicionArticulo`, `FiltroCatalogo` y paginación de `ConsultaArticulos`.
  - Integración (7, perfil `integracion` con Failsafe): login de administrador y cliente, login incorrecto,
    catálogo, búsqueda por clave, ciclo alta → modificación → baja lógica y filtro sobre la BD real.
- `docker-compose.yml` y `docker/initdb/`: PostgreSQL 16 con la BD `tiendasw` creada y poblada automáticamente.
- `WEB-INF/beans.xml` (CDI 4.0, `bean-discovery-mode="annotated"`).
- `WEB-INF/faces-config.xml` (Faces 4.0; vacío porque la app usa navegación implícita y `@FacesValidator`).
- `WEB-INF/glassfish-web.xml`: context root `/proyectoUII` y codificación UTF-8 de parámetros.
- `.gitignore`, `README.md` y este `CHANGELOG.md`.

### Cambiado

- **Construcción: Ant (NetBeans 7.2) → Maven.** `pom.xml` con `maven.compiler.release=17`,
  `jakarta.jakartaee-web-api:10.0.0` (`provided`) y `postgresql:42.7.15`. Fuentes movidas a
  `src/main/java` y `src/main/webapp`.
- **Paquetes `javax.*` → `jakarta.*`** en 8 clases (`javax.faces`, `javax.servlet`). Sin cambios de lógica.
- **`@ManagedBean` → CDI** en los 4 beans: `@Named` con el mismo nombre EL (`oLogin`, `oIdentificado`,
  `oConsArticulos`, `oEdicion`) y `jakarta.enterprise.context.RequestScoped`/`SessionScoped`.
  `@ManagedBean` fue eliminado en Faces 4.0.
- **`LoginJB`: inyección de `Identificado`.** Antes creaba un `Identificado` y lo guardaba con
  `session.setAttribute("oIdentificado", ...)`, lo que solo funcionaba con beans JSF. Con CDI ese atributo
  no lo lee `#{oIdentificado}`, así que ahora se usa `@Inject Identificado` y `setUsuario()`.
  La lógica del login es idéntica.
- `Articulo` y `Usuario` (y `Cliente` por herencia) implementan `Serializable`; su campo `oAD` es `transient`.
  Lo exige CDI para objetos que guardan los beans de sesión.
- `ConsultaArticulos`: `@RequestScoped` → `@ViewScoped` (Fase 3), para conservar filtro y página entre
  postbacks y que los botones Modificar/Eliminar de cada fila apunten al artículo mostrado.
- `web.xml`: versión 3.0 → 6.0, espacio de nombres `jakarta.ee`, `jakarta.faces.webapp.FacesServlet`
  y `jakarta.faces.PROJECT_STAGE`. Se conservan mapeo `/faces/*`, página de bienvenida y sesión de 30 min.
- Namespaces de las 16 páginas XHTML: `http://java.sun.com/jsf/{html,core,facelets}` →
  `jakarta.faces.{html,core,facelets}` y `http://java.sun.com/jsp/jstl/core` → `jakarta.tags.core`.
- `AccesoDatos`: se quitan APIs obsoletas en Java 17 sin cambiar el resultado:
  `Class.forName(...).newInstance()` → `Class.forName(...)`; `new Float/Long/Integer/Double(...)` → `valueOf(...)`.
- Driver JDBC: `postgresql-9.1-901.jdbc4` (2011) → `postgresql 42.7.15`.

### Eliminado

- Bibliotecas empaquetadas en `WEB-INF/lib`: `jsf-api.jar`, `jsf-impl.jar` (Mojarra 2.1), `jstl.jar`,
  `standard.jar` (JSTL 1.1). Ahora las aporta GlassFish.
- `nbproject/`, `build.xml` y `src/conf/MANIFEST.MF` (build de NetBeans con rutas fijas a Tomcat 7).
- `META-INF/context.xml` (descriptor propio de Tomcat; sustituido por `glassfish-web.xml`).
- `AccesoDatos.finalize()` (deprecado para eliminación, JEP 421; cada operación ya llama `desconectar()`).

### Corregido

- `script/llenado.sql`: el cliente de prueba se insertaba con clave `opp`, pero el usuario creado era
  `opp026`; la llave foránea fallaba y no existía ningún cliente. Ahora es `opp026`.

## [1.0.0] - 2012-10-17

Versión original del proyecto "Proyecto 2" (Lenguajes Web, Instituto Tecnológico de Orizaba):
JSF 2.1 (Mojarra) con plantillas Facelets, Java 6, Apache Tomcat 7.0.27 y PostgreSQL.
Login, consulta del catálogo y altas, bajas lógicas y cambios de artículos por el administrador.
