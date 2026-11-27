# 📚 Biblioteca — Gestión de libros, autores y categorías

Aplicación web Java (Servlets + JDBC puro + MySQL) desplegada con **Docker Compose**.
Proyecto de *Acceso a Datos* (2.º CFGS DAM).

## Qué hace

CRUD completo de **libros**, **autores** y **categorías** desde una interfaz web, con una API REST JSON por detrás.

- Un autor tiene muchos libros (**1:N**).
- Un libro tiene varias categorías y una categoría varios libros (**N:M**).

## Arquitectura

```
Navegador (HTML + CSS + JS fetch)
        │  JSON
        ▼
Controller (Servlets REST)  →  Service (reglas de negocio)  →  DAO (JDBC + PreparedStatement)  →  MySQL
      usa DTO                    valida y lanza excepciones       HikariCP, transacciones
```

| Paquete | Responsabilidad |
|---|---|
| `controller` | Servlets REST: HTTP ⇄ servicio, códigos de respuesta (200, 201, 400, 404, 409, 500). Sin lógica ni SQL |
| `service` | Validaciones y reglas de negocio (ISBN único, no borrar autores con libros…) |
| `dao` | Acceso a datos con `PreparedStatement`, `try-with-resources` y transacciones (commit/rollback) |
| `dto` | Objetos que viajan por la API; las entidades nunca se exponen |
| `model` | Entidades que mapean las tablas |
| `exception` | `ValidationException`, `NotFoundException`, `ConflictException`, `DuplicateException`, `DataAccessException` |
| `config` | Pool HikariCP leído de variables de entorno y arranque de la aplicación |

### Contenedores

```mermaid
flowchart LR
    U([Navegador]) -->|":8080"| APP
    U -->|":8081"| PMA
    subgraph NET["red biblioteca-net"]
        APP["app<br/>Tomcat 10.1 + ROOT.war"] -->|"JDBC :3306"| DB[("db<br/>MySQL 8")]
        PMA["phpmyadmin"] --> DB
    end
    DB --- VOL[["volumen db_data"]]
    INIT["db/init.sql"] -.->|"1.ª vez"| DB
```

`app` y `phpmyadmin` esperan a que `db` esté **healthy** (`depends_on: condition: service_healthy`), así que no hay condiciones de carrera al arrancar.

## Modelo de datos

```mermaid
erDiagram
    AUTOR ||--o{ LIBRO : "escribe (1:N)"
    LIBRO ||--o{ LIBRO_CATEGORIA : tiene
    CATEGORIA ||--o{ LIBRO_CATEGORIA : agrupa

    AUTOR {
        bigint id PK
        varchar nombre
        varchar nacionalidad
    }
    LIBRO {
        bigint id PK
        varchar titulo
        varchar isbn UK
        int anio
        bigint autor_id FK
    }
    CATEGORIA {
        bigint id PK
        varchar nombre UK
    }
    LIBRO_CATEGORIA {
        bigint libro_id PK,FK
        bigint categoria_id PK,FK
    }
```

| Relación | Regla de integridad |
|---|---|
| `libro.autor_id → autor.id` | `ON DELETE RESTRICT ON UPDATE CASCADE` (no se puede borrar un autor con libros) |
| `libro_categoria.libro_id → libro.id` | `ON DELETE CASCADE ON UPDATE CASCADE` |
| `libro_categoria.categoria_id → categoria.id` | `ON DELETE CASCADE ON UPDATE CASCADE` |

El script `db/init.sql` crea las tablas e inserta datos de prueba (3 autores, 6 libros, 4 categorías). Se ejecuta automáticamente la **primera vez** que se crea el volumen de MySQL.

## Puesta en marcha

Requisitos: **Docker** con Docker Compose v2.

```bash
# 1. Configura las variables de entorno (partiendo de la plantilla)
cp .env.example .env
#    edita .env si quieres cambiar contraseñas o puertos

# 2. Construye y levanta todo
docker compose up --build -d

# 3. Comprueba que los tres servicios están "running" / "healthy"
docker compose ps
```

> El proyecto incluye ya un `.env` con valores de desarrollo para poder arrancar directamente. **No lo subas a Git** (está en `.gitignore`).

### Variables de entorno (`.env`)

| Variable | Descripción | Ejemplo |
|---|---|---|
| `DB_HOST` | Nombre del servicio de BD en la red de Compose | `db` |
| `DB_PORT` | Puerto de MySQL dentro de la red | `3306` |
| `DB_NAME` | Base de datos que se crea | `biblioteca` |
| `DB_USER` / `DB_PASSWORD` | Usuario de la aplicación | `biblioteca_user` / `biblioteca_pass` |
| `DB_ROOT_PASSWORD` | Contraseña de `root` en MySQL | `root_pass` |
| `APP_PORT` | Puerto publicado de la aplicación | `8080` |
| `PMA_PORT` | Puerto publicado de phpMyAdmin | `8081` |

El código Java **no contiene credenciales ni URLs**: `Database.java` las lee con `System.getenv()`.

### Puertos y credenciales de prueba

| Servicio | URL | Credenciales |
|---|---|---|
| Aplicación web | http://localhost:8080 | — |
| phpMyAdmin | http://localhost:8081 | usuario `biblioteca_user` / contraseña `biblioteca_pass` (o `root` / `root_pass`) |

### Comprobar la persistencia

```bash
docker compose down        # borra los contenedores, NO el volumen
docker compose up -d       # los datos siguen ahí
docker compose down -v     # (solo si quieres empezar de cero: borra el volumen)
```

## Manual de uso

1. Abre http://localhost:8080. Arriba hay tres pestañas: **Libros**, **Autores** y **Categorías**.
2. **Crear**: rellena el formulario y pulsa *Guardar*. Para un libro elige un autor (obligatorio) y marca las categorías que quieras.
3. **Editar**: pulsa *Editar* en la fila; el formulario se rellena y el botón pasa a *Actualizar*. *Cancelar edición* descarta los cambios.
4. **Borrar**: pulsa *Borrar* y confirma. Un autor con libros no se puede borrar (mensaje de error).
5. Los mensajes verdes/rojos de la parte superior indican éxito o el motivo del error (ISBN duplicado, año inválido, etc.).

## API REST

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/{recurso}` | 200 lista |
| GET | `/api/{recurso}/{id}` | 200 / 404 |
| POST | `/api/{recurso}` | 201 / 400 / 409 |
| PUT | `/api/{recurso}/{id}` | 200 / 400 / 404 / 409 |
| DELETE | `/api/{recurso}/{id}` | 200 / 404 / 409 |

`{recurso}` ∈ `libros`, `autores`, `categorias`. Los errores devuelven `{"error": "mensaje"}`.

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/libros \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Rayuela","isbn":"978-84-376-0496-1","anio":1963,"autorId":1,"categoriaIds":[1]}'
```

## Tests

```bash
mvn test
```

- **Servicio** (JUnit 5 + Mockito): caso feliz, validaciones, ISBN duplicado, registros inexistentes, borrar autor con libros.
- **DAO** (integración con H2 en memoria, modo MySQL): CRUD completo, clave duplicada, violación de FK, rollback transaccional, borrado en cascada.

No necesitan Docker ni MySQL.

## Ejecutar desde IntelliJ IDEA

1. *File → Open* y selecciona la carpeta del proyecto (detecta el `pom.xml` y descarga las dependencias).
2. Para los tests: botón derecho en `src/test/java` → *Run 'All Tests'*.
3. Para ejecutar la app, lo más sencillo es `docker compose up --build -d`.

## Estructura

```
.
├── docker-compose.yml
├── Dockerfile
├── .env.example  /  .env
├── db/init.sql
├── pom.xml
├── README.md
├── AI_WORKFLOW.md
└── src
    ├── main
    │   ├── java/com/biblioteca/{controller,service,dao,dto,model,exception,config}
    │   └── webapp/{index.html,css/,js/}
    └── test
        ├── java/com/biblioteca/{dao,service}
        └── resources/schema-test.sql
```
