# D&D Inventory — Backend

API REST para la consulta, gestión y administración de un catálogo de ítems de **Dungeons & Dragons**. Está construida con Spring Boot y PostgreSQL bajo principios de mínimo privilegio en base de datos, autenticación mediante JWT, control de acceso por roles (RBAC) y auditoría inmutable.

---

## Stack Tecnológico

* **Lenguaje y Framework:** Java 25, Spring Boot 4.2.
* **Seguridad:** Spring Security con autenticación JWT (Bearer Token) y control de acceso por roles (`USER` / `ADMIN`).
* **Persistencia:** Spring Data JPA / Hibernate 7, PostgreSQL 18.
* **Migraciones:** Flyway (migraciones versionadas y callbacks SQL de seguridad).
* **Documentación y Monitoreo:** SpringDoc OpenAPI (Swagger UI) y Spring Boot Actuator.

---

## Arquitectura y Seguridad

* **Principio de mínimo privilegio en BD:** Las migraciones corren con el usuario administrador (`postgres`), mientras que la aplicación opera en tiempo de ejecución con un rol dedicado (`dnd_app`) sin permisos de creación de esquemas.
* **Auditoría blindada:** El callback `afterMigrate.sql` de Flyway revoca automáticamente los permisos de `UPDATE` y `DELETE` sobre `public.audit_logs` para el rol `dnd_app`.
* **Control de acceso (RBAC):** Rutas públicas para consulta del catálogo, operaciones de creación/edición para usuarios autenticados (`USER` / `ADMIN`) y operaciones destructivas o administrativas exclusivas de `ADMIN`.
* **Documentación segura:** Swagger UI configurado con soporte para Bearer JWT y ocultamiento de endpoints administrativos.
* **Configuración nativa de entorno:** Lectura directa de variables desde `.env` mediante `spring.config.import`, sin depender de configuraciones específicas de un IDE.

---

## Estructura del Backend

```text
dnd-inventory-backend/
├── src/
│   └── main/
│       ├── java/com/luckyprogrammer/dnd_inventory_backend/
│       │   ├── config/          # CORS, OpenAPI/Swagger, inicializador de admin
│       │   ├── controllers/     # Endpoints REST
│       │   ├── dtos/            # Objetos de transferencia de datos
│       │   ├── entities/        # Entidades JPA
│       │   ├── enums/           # Enumeraciones de dominio
│       │   ├── exceptions/      # Manejo global de errores
│       │   ├── mappers/         # Conversión entre entidades y DTOs
│       │   ├── repositories/    # Repositorios Spring Data JPA
│       │   ├── security/        # Filtros JWT y configuración de Spring Security
│       │   ├── services/        # Lógica de negocio
│       │   └── specifications/  # Filtros dinámicos de búsqueda
│       └── resources/
│           ├── db/migration/
│           │   ├── V1__*.sql            # Esquema inicial de base de datos
│           │   ├── V2__seed_catalog.sql # Carga inicial del catálogo de D&D
│           │   └── afterMigrate.sql     # Blindaje automático de audit_logs
│           └── application.properties
├── pom.xml
└── mvnw / mvnw.cmd
```

---

## Requisitos Previos

* **Java 25 (JDK)**
* **PostgreSQL 18**
* **Maven Wrapper** incluido en el repositorio (`mvnw` / `mvnw.cmd`)

---

## Configuración Inicial

1. Clona el repositorio:
   ```bash
   git clone <URL_DE_TU_REPOSITORIO>
   cd D&DInventory
   ```

2. Asegúrate de tener creada la base de datos `dnd_inventory` y el rol `dnd_app` en tu instancia local de PostgreSQL.

3. Crea tu archivo `.env` a partir de la plantilla `.env.example`:
   ```bash
   cp .env.example .env
   ```

4. Configura tus variables de entorno en `.env`:
   ```env
   DB_URL=jdbc:postgresql://localhost:5432/dnd_inventory
   DB_USER=dnd_app
   DB_PASSWORD=tu_password_app
   FLYWAY_DB_USER=postgres
   FLYWAY_DB_PASSWORD=tu_password_admin
   JWT_SECRET=tu_clave_secreta_en_base64_de_al_menos_256_bits
   JWT_EXPIRATION_MS=86400000
   ADMIN_USERNAME=admin
   ADMIN_PASSWORD=tu_password_admin
   CORS_ALLOWED_ORIGINS=http://localhost:4200
   ```

---

## Ejecución en Local

Desde la carpeta del backend, ejecuta la aplicación con el Maven Wrapper. Spring Boot cargará automáticamente el archivo `.env` y ejecutará las migraciones de Flyway al iniciar:

```bash
cd dnd-inventory-backend
./mvnw spring-boot:run
```
*(En Windows PowerShell utiliza `.\mvnw.cmd spring-boot:run`).*

Una vez iniciada la aplicación:

* **API Base:** `http://localhost:8080`
* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
* **Health Check:** `http://localhost:8080/actuator/health`

---

## Endpoints Principales

| Recurso | Ruta Base | Público (`permitAll`) | `USER` / `ADMIN` | Solo `ADMIN` |
| :--- | :--- | :--- | :--- | :--- |
| **Autenticación** | `/dnd/v1/auth` | `POST /login` | — | — |
| **Ítems** | `/dnd/v1/items` | `GET` (listado y detalle) | `POST`, `PATCH` | `DELETE /**` |
| **Categorías** | `/dnd/v1/categories` | `GET` (listado y detalle) | `POST`, `PATCH` | `DELETE /**` |
| **Catálogos base** | `/dnd/v1/item-classes`, `/dnd/v1/damage-types` | `GET /**` | — | Escritura |
| **Usuarios** | `/dnd/v1/users` | — | — | Todo (`/**`) |
| **Auditoría** | `/dnd/v1/audit-logs` | — | — | Todo (`/**`) |

---

## Próximos Pasos (Roadmap)

### Completado
* [x] Diseño del esquema relacional y migraciones con Flyway (`V1`, `V2` y callback `afterMigrate`).
* [x] API REST en Spring Boot 4.2 con autenticación JWT y autorización por roles (RBAC).
* [x] Documentación OpenAPI / Swagger UI con soporte JWT y ocultamiento de rutas administrativas.
* [x] Configuración de CORS y carga nativa de variables `.env` mediante `spring.config.import`.

### Lo próximo por hacer
* [ ] Contenedorización del backend y PostgreSQL 18 con Docker y Docker Compose.
* [ ] Desarrollo del frontend en Angular (`dnd-inventory-frontend`) consumiendo la API.