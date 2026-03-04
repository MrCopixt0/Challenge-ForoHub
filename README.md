## ForoHub API

API REST para la gestión de tópicos de foro, respuestas, cursos y usuarios, desarrollada con Spring Boot. Proporciona operaciones CRUD, autenticación basada en JWT y documentación interactiva con OpenAPI/Swagger.

---

## Descripción del proyecto

La **ForoHub API** expone un conjunto de endpoints para administrar:

- **Tópicos**: creación, listado, detalle, actualización y eliminación lógica.
- **Respuestas**: registro, listado, detalle, actualización y eliminación de respuestas asociadas a un tópico.
- **Cursos**: alta, listado, actualización y eliminación lógica de cursos.
- **Usuarios**: registro, listado, detalle y eliminación de usuarios.
- **Autenticación**: emisión de tokens JWT a partir de credenciales de usuario válidas.

El acceso a la mayoría de los recursos está protegido mediante un esquema de autenticación **Bearer JWT**.

---

## Tecnologías utilizadas

- **Lenguaje**: Java 17 (`<java.version>17</java.version>`)
- **Framework principal**: Spring Boot `4.0.2` (parent `spring-boot-starter-parent`)
- **Maven** como gestor de dependencias
- **Módulos Spring**:
  - **Spring Web MVC** (`spring-boot-starter-webmvc`)
  - **Spring Data JPA** (`spring-boot-starter-data-jpa`)
  - **Spring Validation** (`spring-boot-starter-validation`)
  - **Spring Security** (`spring-boot-starter-security`)
  - **SpringDoc OpenAPI** (`springdoc-openapi-starter-webmvc-ui`)
- **Autenticación y JWT**:
  - `com.auth0:java-jwt`
  - Filtro personalizado `SecurityFilter` y servicio `TokenService`
- **Migraciones de base de datos**:
  - **Flyway** (`spring-boot-starter-flyway`, `flyway-mysql`)
- **Base de datos**:
  - **MySQL** (`mysql-connector-j`)
- **Otros**:
  - **Lombok**
  - **Spring Boot DevTools** (entorno de desarrollo)

---

## Funcionalidades implementadas

### Operaciones CRUD disponibles

- **Tópicos** (`/topicos`)
  - `POST /topicos`: registrar un nuevo tópico.
  - `GET /topicos`: listar tópicos activos con paginación y filtro opcional por curso y año.
  - `GET /topicos/{id}`: obtener detalle de un tópico por id.
  - `PUT /topicos/{id}`: actualizar título y mensaje de un tópico existente.
  - `DELETE /topicos/{id}`: eliminación lógica (marcado como inactivo).

- **Respuestas** (`/respuestas`)
  - `POST /respuestas`: registrar una nueva respuesta asociada a un tópico.
  - `GET /respuestas`: listar respuestas con paginación.
  - `GET /respuestas/{id}`: obtener detalle de una respuesta.
  - `PUT /respuestas/{id}`: actualizar el mensaje de una respuesta.
  - `PUT /respuestas/{id}/solucion`: marcar una respuesta como solución (solo autor del tópico).
  - `DELETE /respuestas/{id}`: eliminación física de una respuesta.

- **Cursos** (`/cursos`)
  - `POST /cursos`: registrar un nuevo curso.
  - `GET /cursos`: listar cursos con paginación.
  - `PUT /cursos`: actualizar datos de un curso.
  - `DELETE /cursos/{id}`: eliminación lógica del curso (campo `activo` a `false`).

- **Usuarios** (`/usuarios`)
  - `POST /usuarios`: registrar un nuevo usuario (con encriptación de contraseña).
  - `GET /usuarios`: listar usuarios con paginación.
  - `GET /usuarios/{id}`: detalle de un usuario.
  - `DELETE /usuarios/{id}`: eliminación física de un usuario.

- **Autenticación** (`/login`)
  - `POST /login`: autenticación de usuario y emisión de token JWT.

### Reglas de validación implementadas

Validaciones basadas en anotaciones de **Jakarta Validation**:

- **Tópicos**
  - `DatosRegistroTopico`: `titulo`, `mensaje`, `autor`, `curso` anotados con `@NotBlank`.
  - `DatosActualizacionTopico`: `titulo` y `mensaje` anotados con `@NotBlank`.

- **Respuestas**
  - `DatosRegistroRespuesta`: `mensaje` (`@NotBlank`), `idTopico` (`@NotNull`), `idAutor` (`@NotNull`).
  - `DatosActualizacionRespuesta`: `mensaje` (`@NotBlank`).

- **Cursos**
  - `DatosRegistroCurso`: `nombre` (`@NotBlank`), `categoria` (`@NotNull`).
  - `DatosActualizacionCurso`: `id` (`@NotNull`), resto de campos opcionales.

- **Usuarios**
  - `DatosRegistroUsuario`: `login`, `clave`, `nombre` (`@NotBlank`), `email` (`@NotBlank @Email`).

### Prevención de tópicos duplicados

La prevención de duplicados se implementa a dos niveles:

- **Restricción a nivel de base de datos**:
  - La entidad `Topico` tiene una restricción única sobre las columnas `titulo` y `mensaje` (`@Table(... uniqueConstraints = @UniqueConstraint(columnNames = {"titulo", "mensaje"}))`).

- **Regla de negocio en el controlador**:
  - En `TopicoController.registrarTopico` se valida:
    - Si `TopicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())` es `true`, se devuelve **400 Bad Request** con el mensaje:
      - `"Error: Ya existe un tópico con el mismo título y mensaje."`
  - En `TopicoController.actualizar` se valida que, si el título o el mensaje cambian, no exista otro tópico con la misma combinación `titulo` + `mensaje`; en caso contrario, se devuelve **400 Bad Request** con mensaje equivalente.

### Filtros y paginación

- **Paginación**:
  - Implementada usando `Pageable` y `@PageableDefault` para:
    - `GET /topicos`
    - `GET /respuestas`
    - `GET /cursos`
    - `GET /usuarios`
  - Por ejemplo, `GET /topicos` utiliza un tamaño por defecto de `10` y orden por `fechaCreacion`.

- **Filtros**:
  - `GET /topicos`:
    - Parámetros opcionales:
      - `curso` (`String`)
      - `anio` (`Integer`)
    - Si ambos parámetros están presentes, se usa `TopicoRepository.findByCursoYAnio(curso, anio, paginacion)` para filtrar por curso y año de creación.
    - Si faltan, se listan todos los tópicos activos (`findAllByActivoTrue`).

### Eliminación lógica (soft delete)

- **Tópicos**
  - Campo `activo` (`Boolean`) en la entidad `Topico`.
  - Método `eliminar()` en `Topico` que marca `activo = false`.
  - `DELETE /topicos/{id}`:
    - Obtiene el tópico y llama a `topico.eliminar()`.
    - No elimina físicamente el registro.
  - Métodos de listado:
    - `TopicoRepository.findAllByActivoTrue(Pageable)` asegura que solo se devuelvan tópicos con `activo = true`.

- **Cursos**
  - Campo `activo` (`Boolean`) en la entidad `Curso`.
  - Método `eliminar()` en `Curso` que marca `activo = false`.
  - `DELETE /cursos/{id}`:
    - Llama a `curso.eliminar()` y mantiene el registro.

- **Respuestas**
  - La entidad `Respuesta` tiene campo `activo` y método `eliminar()`, pero el controlador utiliza `respuestaRepository.delete(respuesta)`, por lo que actualmente la eliminación es **física**, no lógica.

- **Usuarios**
  - `DELETE /usuarios/{id}` usa `repository.delete(usuario)`, por lo que la eliminación es **física**.

---

## Endpoints de la API

Todos los endpoints, excepto `/login` y la documentación Swagger, requieren autenticación **Bearer JWT**.

### Autenticación (POST)

- **POST `/login`**

  **Request body (JSON):**

  ```json
  {
    "login": "usuario1",
    "clave": "passwordSeguro"
  }
  ```

  **Respuesta exitosa (200 OK):**

  ```json
  {
    "tokenJWT": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
  ```

El token debe enviarse en el header:

```http
Authorization: Bearer <token>
```

### Tópicos (`/topicos`)

#### GET

- **GET `/topicos`**

  - Parámetros opcionales:
    - `curso` (query string, opcional)
    - `anio` (query string, opcional)
    - Parámetros estándar de paginación de Spring (`page`, `size`, `sort`).

  **Ejemplo:**

  ```http
  GET /topicos?curso=Spring%20Boot&anio=2024&page=0&size=10
  Authorization: Bearer <token>
  ```

- **GET `/topicos/{id}`**

  Devuelve el detalle de un tópico o `404 Not Found` si no existe.

#### POST

- **POST `/topicos`**

  **Request body (JSON):**

  ```json
  {
    "titulo": "Problema con configuración de Spring Security",
    "mensaje": "No logro configurar el filtro JWT correctamente.",
    "autor": "Nombre del autor",
    "curso": "Spring Boot"
  }
  ```

  - Devuelve `201 Created` con el detalle del tópico creado o `400 Bad Request` si el tópico ya existe con el mismo título y mensaje.

#### PUT

- **PUT `/topicos/{id}`**

  **Request body (JSON):**

  ```json
  {
    "titulo": "Título actualizado del tópico",
    "mensaje": "Contenido actualizado del mensaje del tópico"
  }
  ```

  - Todos los campos del cuerpo son obligatorios (según validación).

#### DELETE

- **DELETE `/topicos/{id}`**

  - Marca el tópico como inactivo (`activo = false`).
  - Respuesta: `204 No Content` o `404 Not Found` si el id no existe.

### Respuestas (`/respuestas`)

#### GET

- **GET `/respuestas`**
  - Soporta paginación mediante `page`, `size`, etc.

- **GET `/respuestas/{id}`**
  - Devuelve detalle de una respuesta específica.

#### POST

- **POST `/respuestas`**

  **Request body (JSON):**

  ```json
  {
    "mensaje": "Esta es una posible solución al problema.",
    "idTopico": 1,
    "idAutor": 2
  }
  ```

#### PUT

- **PUT `/respuestas/{id}`**

  **Request body (JSON):**

  ```json
  {
    "mensaje": "Mensaje de la respuesta actualizado."
  }
  ```

- **PUT `/respuestas/{id}/solucion`**

  - Sin cuerpo.
  - Marca la respuesta como solución y actualiza el estado del tópico a solucionado, **solo si** el usuario autenticado es el autor del tópico.

#### DELETE

- **DELETE `/respuestas/{id}`**

  - Eliminación física de la respuesta.

### Cursos (`/cursos`)

#### GET

- **GET `/cursos`**
  - Devuelve una página de cursos.

#### POST

- **POST `/cursos`**

  **Request body (JSON):**

  ```json
  {
    "nombre": "Spring Boot",
    "categoria": "PROGRAMACION"
  }
  ```

#### PUT

- **PUT `/cursos`**

  **Request body (JSON):**

  ```json
  {
    "id": 1,
    "nombre": "Spring Boot Avanzado",
    "categoria": "PROGRAMACION"
  }
  ```

  - El campo `id` es obligatorio; el resto de campos son opcionales.

#### DELETE

- **DELETE `/cursos/{id}`**

  - Realiza eliminación lógica estableciendo `activo = false`.

### Usuarios (`/usuarios`)

#### GET

- **GET `/usuarios`**
  - Devuelve una página de usuarios.

- **GET `/usuarios/{id}`**
  - Devuelve detalle de un usuario.

#### POST

- **POST `/usuarios`**

  **Request body (JSON):**

  ```json
  {
    "login": "usuario1",
    "clave": "passwordSeguro",
    "nombre": "Usuario Uno",
    "email": "usuario1@dominio.com"
  }
  ```

  - La contraseña se almacena encriptada con `BCryptPasswordEncoder`.

#### DELETE

- **DELETE `/usuarios/{id}`**

- Eliminación física del usuario.

---

## Reglas de negocio

- **Todos los campos requeridos en los DTOs de entrada están anotados con `@NotBlank`, `@NotNull` o `@Email`, según corresponda.**
  - En la práctica, esto implica que:
    - Para registrar tópicos, respuestas, cursos y usuarios, **todos los campos definidos en los respectivos DTOs son obligatorios**.
    - Para actualizaciones, los campos marcados como obligatorios en cada DTO deben estar presentes.

- **No se permiten tópicos duplicados**
  - Un tópico está definido por la combinación de `titulo` + `mensaje`.
  - Si se intenta registrar o actualizar un tópico a una combinación ya existente, el sistema devuelve un error `400 Bad Request`.

- **Marcado de solución en respuestas**
  - Solo el **autor del tópico** puede marcar una respuesta como solución (`PUT /respuestas/{id}/solucion`).

---

## Instrucciones para ejecutar el proyecto

### Requisitos previos

- **Java**: JDK 17 instalado y configurado en el `PATH`.
- **Maven**: versión compatible con Spring Boot 4.x (por ejemplo Maven 3.8+).
- **Base de datos MySQL** en ejecución.

### Configuración de variables de entorno

Definir las siguientes variables de entorno antes de ejecutar la aplicación:

- `DB_USER`: usuario de la base de datos MySQL.
- `DB_PASSWORD`: contraseña de la base de datos MySQL.
- `JWT_SECRET`: clave secreta para firmar los tokens JWT (opcional, por defecto `123456`).

### Compilación

En la raíz del proyecto:

```bash
mvn clean install
```

### Ejecución

- **Con Maven**:

```bash
mvn spring-boot:run
```

- **Desde el IDE (IntelliJ, Eclipse, VS Code, etc.)**:
  - Ejecutar la clase `ForoHubApplication` como aplicación Spring Boot.

La aplicación se levantará por defecto en:

```text
http://localhost:8080
```

---

## URL de documentación Swagger / OpenAPI

La documentación interactiva de la API se genera con **SpringDoc OpenAPI** y es accesible en:

- `http://localhost:8080/swagger-ui.html`
- o directamente en:
  - `http://localhost:8080/swagger-ui/index.html`

Los documentos OpenAPI JSON se encuentran en:

- `http://localhost:8080/v3/api-docs`

---

## Configuración de base de datos

La configuración de la base de datos se encuentra en `application.properties`:

- **URL JDBC (ejemplo)**:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forohub_db
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

Otros parámetros relevantes:

- `spring.jpa.hibernate.ddl-auto=none` (la estructura se gestiona exclusivamente con Flyway).
- `spring.jpa.show-sql=true` y `spring.jpa.properties.hibernate.format_sql=true` para depuración de consultas.
- `spring.flyway.enabled=true` para aplicar migraciones al inicio.

Las migraciones se encuentran en `src/main/resources/db/migration`:

- `V1__create-table-topicos.sql`
- `V2__create-table-usuarios.sql`
- `V3__alter-table-usuarios-add-nombre-email.sql`
- `V4__create-table-respuestas.sql`
- `V5__create-table-cursos-and-add-fk-to-topicos.sql`

---

## Estructura general del proyecto

Estructura principal de paquetes:

- `com.aluracursos.forohub`
  - `ForoHubApplication`: clase principal de arranque de Spring Boot.

- `com.aluracursos.forohub.controller`
  - `TopicoController`: endpoints para gestión de tópicos.
  - `RespuestaController`: endpoints para gestión de respuestas.
  - `CursoController`: endpoints para gestión de cursos.
  - `UsuarioController`: endpoints para gestión de usuarios.
  - `AutenticacionController`: endpoint de autenticación `/login`.

- `com.aluracursos.forohub.domain.topico`
  - `Topico`: entidad JPA de tópicos.
  - `TopicoRepository`: repositorio JPA para tópicos.
  - `StatusTopico`: enumeración de estados del tópico.
  - `DatosRegistroTopico`, `DatosActualizacionTopico`, `DatosListadoTopico`, `DatosDetalleTopico`: DTOs de entrada/salida.

- `com.aluracursos.forohub.domain.respuesta`
  - `Respuesta`: entidad JPA de respuestas.
  - `RespuestaRepository`: repositorio JPA.
  - `DatosRegistroRespuesta`, `DatosActualizacionRespuesta`, `DatosDetalleRespuesta`: DTOs.

- `com.aluracursos.forohub.domain.curso`
  - `Curso`: entidad JPA de cursos.
  - `CursoRepository`: repositorio JPA.
  - `Categoria`: enumeración para categorías de curso.
  - `DatosRegistroCurso`, `DatosActualizacionCurso`, `DatosDetalleCurso`: DTOs.

- `com.aluracursos.forohub.domain.usuario`
  - `Usuario`: entidad JPA que implementa `UserDetails`.
  - `UsuarioRepository`: repositorio JPA.
  - `DatosRegistroUsuario`, `DatosListadoUsuario`, `DatosDetalleUsuario`, `DatosAutenticacionUsuario`: DTOs.

- `com.aluracursos.forohub.infra.security`
  - `SecurityConfigurations`: configuración de seguridad HTTP, rutas públicas y filtro JWT.
  - `SecurityFilter`: filtro que valida el token JWT y establece el contexto de seguridad.
  - `TokenService`: generación y verificación de tokens JWT.
  - `DatosJWTToken`: DTO de respuesta para el token.

- `com.aluracursos.forohub.infra.springdoc`
  - `SpringDocConfig`: configuración de OpenAPI/Swagger (título, descripción, contacto, licencia y esquema de seguridad Bearer).

- `com.aluracursos.forohub.infra.errores`
  - `TratamientoDeErrores`: manejo centralizado de errores (según implementación en el código).

---

## Posibles mejoras futuras

- Implementar **eliminación lógica** también para usuarios y respuestas, unificando el comportamiento de borrado.
- Añadir **roles y autoridades** (por ejemplo, ADMIN/USER) y restricciones de acceso más granular por tipo de recurso.
- Incluir **tests automatizados** más extensivos (unitarios e integrados) para controladores, servicios y repositorios.
- Extender los filtros de búsqueda en tópicos y respuestas (por estado, autor, curso, fecha, etc.).
- Agregar soporte para **cambio de contraseña**, recuperación de cuenta y verificación de email.
- Internacionalización de mensajes de error y validación.

---

## Autor

Anderson Collazos | Peru
