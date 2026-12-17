# SOFT W-LEARN (proyectoUII)

Tienda de software web en **Jakarta Faces**, desarrollada originalmente en 2012 con JSF 2.1, Java 6 y Tomcat 7,
y migrada en 2026 a **Java 17 + Jakarta EE 10 (Faces 4.0, CDI 4.0) sobre Eclipse GlassFish 7.1**.

Funcionalidad:

- **Catálogo de productos**: público; muestra los artículos activos (sin baja lógica).
- **Filtrado y paginación del catálogo** *(nuevo en 2.0)*: búsqueda por texto, categoría, "sólo disponibles" y 2/5/10 artículos por página.
- **Login / logout** de administradores y clientes, con validadores propios.
- **Altas, modificaciones y bajas lógicas** de artículos (solo administrador firmado).
- **Vista de cliente** en el catálogo: cantidad, "Agregar al carrito" / "Apartar".

## Requisitos

| Componente | Versión probada |
|---|---|
| JDK | 17 o superior (compila con `--release 17`) |
| Maven | 3.9.x |
| Servidor | Eclipse GlassFish 7.1.1 (Jakarta EE 10) |
| Base de datos | PostgreSQL 16 (vía Docker) o cualquier PostgreSQL 12+ |
| Docker Desktop | Opcional, para levantar la BD con `docker compose` |

## Estructura

```
proyectoUII/
├── pom.xml                      Construcción Maven (war, release 17)
├── docker-compose.yml           BD PostgreSQL lista para usar
├── docker/initdb/               Scripts que ejecuta el contenedor al crearse
├── script/                      creacion.sql y llenado.sql (BD tiendasw)
├── docs/                        Diagramas y enunciado original (2012)
└── src/
    ├── main/java/modelo/        Dominio, acceso a datos, FiltroCatalogo
    │   ├── jbs/                 Beans CDI (oLogin, oIdentificado, oConsArticulos, oEdicion)
    │   ├── validadores/         @FacesValidator propios
    │   └── filtro/              FiltroAcceso (heredado, no registrado)
    ├── main/webapp/             Páginas XHTML, plantillas Facelets, estilos e imágenes
    │   └── WEB-INF/             web.xml 6.0, faces-config.xml 4.0, beans.xml, glassfish-web.xml
    └── test/java/               Pruebas JUnit 5 (*Test unitarias, *IT de integración)
```

## 1. Base de datos

### Opción A: Docker (recomendada)

Con Docker Desktop abierto, en la carpeta del proyecto:

```bash
docker compose up -d
docker exec -it tiendasw-db psql -U postgres -d tiendasw -c "select clave from usuario;"
```

Crea la BD `tiendasw` en LATIN1 (igual que el script original), el usuario `usrtiendasw` y carga los datos.
Para empezar de cero: `docker compose down -v` y de nuevo `docker compose up -d`.

> El puerto 5432 debe estar libre. Si tienes PostgreSQL instalado como servicio de Windows, detenlo
> (`net stop postgresql-x64-NN` como administrador); si no, la app se conectará a él en lugar del contenedor.

### Opción B: PostgreSQL instalado

En `psql` como `postgres`:

```sql
CREATE DATABASE tiendasw ENCODING 'LATIN1' LC_COLLATE 'C' LC_CTYPE 'C' TEMPLATE template0;
\c tiendasw
\i 'ruta/al/proyecto/script/creacion.sql'
SET client_encoding = 'LATIN1';
\i 'ruta/al/proyecto/script/llenado.sql'
```

La aplicación se conecta a `jdbc:postgresql://localhost/tiendasw` con `usrtiendasw` / `usrtiendasw`
(valores fijos en `AccesoDatos.java`, heredados de la versión 2012).

## 2. Compilación

```bash
mvn clean package
```

Compila con Java 17, ejecuta las **27 pruebas unitarias** y genera `target/proyectoUII.war`.

Pruebas de integración (requieren la BD del paso 1 en marcha):

```bash
mvn verify -Pintegracion
```

Ejecuta además las **7 pruebas de integración** (`BaseDatosIT`) contra PostgreSQL.

## 3. Despliegue en GlassFish

```bash
# Windows (PowerShell o Git Bash): usar asadmin.bat
C:/glassfish7/bin/asadmin.bat start-domain
C:/glassfish7/bin/asadmin.bat deploy target/proyectoUII.war

# Para volver a desplegar tras un cambio
C:/glassfish7/bin/asadmin.bat redeploy --name proyectoUII target/proyectoUII.war
```

En Linux/macOS se usa `bin/asadmin` (sin `.bat`).

Abrir: **http://localhost:8080/proyectoUII/**

Errores de despliegue o de BD: `glassfish7/glassfish/domains/domain1/logs/server.log`.

## Credenciales de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `123456` |
| Cliente | `opp026` | `123456` |

## Limitaciones conocidas (heredadas de 2012)

La migración se hizo **sin cambios de comportamiento**, así que estos defectos se conservan y están
documentados en el informe de diagnóstico:

- Consultas SQL construidas por concatenación (riesgo de inyección SQL) y contraseñas en texto plano.
- Las imágenes con ruta relativa (`images/...`) no cargan bajo `/faces/` (ya ocurría en Tomcat 7).
- El registro de clientes (`registrarCliente.xhtml`) no está implementado.
- `Articulo.modificar()` suma un día a la fecha de salida al guardar (parche de zona horaria original).
- Los outcomes `failure` / `error` no tienen página: la vista se queda igual y, en modo Development,
  Faces muestra un aviso.

## Documentación

- [CHANGELOG.md](CHANGELOG.md): registro de cada cambio de la migración y de la nueva funcionalidad.
- Informe de diagnóstico y plan de migración (PDF, Fase 1).
- `docs/enunciado-2012.pdf` y `docs/diagramas/`: material del proyecto original.

## Autor

Elias Jesus Rendon Calvario. Proyecto final de Desarrollo de sistemas web, diciembre de 2026.
