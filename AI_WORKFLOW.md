# AI_WORKFLOW.md — Registro de ingeniería

> **Plantilla para completar.** La rúbrica pide documentar los prompts, las decisiones arquitectónicas y los
> errores corregidos manualmente. Las decisiones de abajo son las reales del proyecto; las secciones marcadas con
> ✏️ **debes rellenarlas tú** con tu experiencia real (qué ejecutaste, qué falló, qué cambiaste). No inventes
> entradas: el valor de este archivo es que refleje tu trabajo.

## 1. Herramienta de IA utilizada

- Herramienta: ✏️ _(la práctica indica Junie en IntelliJ; este proyecto base se generó con Claude. Indica aquí exactamente qué usaste tú)._
- Cómo la usé: ✏️ _(generar la base, pedir tests, depurar errores, etc.)_

## 2. Prompts clave

| # | Prompt (resumido) | Resultado |
|---|---|---|
| 1 | ✏️ _Prompt inicial: biblioteca con Servlets + JDBC + MySQL + Docker Compose, por capas, con tests y documentación_ | ✏️ _Proyecto base con las capas, Docker y tests_ |
| 2 | ✏️ _…_ | ✏️ _…_ |

## 3. Decisiones arquitectónicas

| Decisión | Motivo |
|---|---|
| Temática **biblioteca** (autor → libro ↔ categoría) | Cubre 1:N y N:M con el mínimo de tablas y es fácil de explicar |
| **JDBC puro + HikariCP** en lugar de JPA | Pedido por la rúbrica (`PreparedStatement`, `try-with-resources`, pool) y permite controlar las transacciones a mano |
| **Servlets REST** con un `CrudServlet<T>` genérico | Evita repetir el mismo código HTTP en tres servlets; la lógica queda en los servicios |
| **DTOs** separados de las entidades | Los controladores nunca exponen entidades; `LibroDTO` añade autor y categorías ya resueltos |
| **Excepciones propias** (`Validation`, `NotFound`, `Conflict`, `Duplicate`, `DataAccess`) | Cada una se traduce a un código HTTP (400, 404, 409, 500) en un único sitio |
| Transacción al guardar un libro con sus categorías | O se guarda todo o nada (commit/rollback) |
| Configuración por **variables de entorno** (`System.getenv`) | Sin credenciales en el código; `.env` fuera de Git y `.env.example` como plantilla |
| Healthcheck con `mysqladmin ping -h 127.0.0.1` + `depends_on: service_healthy` | `127.0.0.1` fuerza TCP: durante la inicialización MySQL solo escucha por socket y daría un falso "healthy" |
| Tests de DAO con **H2 en modo MySQL** | Corren con `mvn test` sin Docker ni MySQL instalado |
| Frontend con `textContent` (sin `innerHTML`) | Evita inyección de HTML/XSS desde los datos |

## 4. Errores encontrados y corregidos manualmente

✏️ _Rellena esta tabla con lo que te pase de verdad al ejecutar el proyecto (compilación, tests, Docker…)._

| Error / problema | Cómo lo detecté | Cómo lo corregí |
|---|---|---|
| ✏️ _…_ | ✏️ _…_ | ✏️ _…_ |

## 5. Refactorizaciones y revisión propia

✏️ _Qué cambiaste tú respecto a lo que generó la IA y por qué (nombres, validaciones, estilos, mejoras…)._

## 6. Reflexión

✏️ _Qué funcionó bien, qué tuviste que revisar con más cuidado y qué harías distinto._
