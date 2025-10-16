# Proyecto MVC Java - CRUD de Empleados (Spring Boot + PostgreSQL)

Aplicación web MVC construida con Spring Boot y Thymeleaf que permite gestionar empleados (crear, listar, editar y eliminar) conectándose a una base de datos PostgreSQL.

## Requisitos

- Java 17 o superior
- Maven 3.9+
- PostgreSQL 14+ (o compatible)
- Docker / Docker Compose (opcional para ejecutar contenedores)

## Estructura del proyecto

```
├── pom.xml
├── src
│   ├── main
│   │   ├── java/com/example/employees
│   │   │   ├── EmployeesMvcApplication.java  # Punto de entrada Spring Boot
│   │   │   ├── controller/                   # Controladores web (Thymeleaf)
│   │   │   ├── service/                      # Reglas de negocio
│   │   │   ├── repository/                   # Acceso a datos con JDBC
│   │   │   └── model/                        # Entidades y validaciones
│   │   └── resources
│   │       ├── application.properties        # Configuración (datasource, Thymeleaf)
│   │       ├── schema.sql                    # Definición de tabla employees
│   │       ├── templates/employees/          # Vistas HTML Thymeleaf
│   │       └── static/css/                   # Recursos estáticos (CSS)
│   └── test/java
```

## Base de datos

1. Crear la base de datos y un usuario con permisos sobre ella, por ejemplo:

   ```sql
   CREATE DATABASE empleados_db;
   CREATE USER empleados_user WITH ENCRYPTED PASSWORD 'empleados_pass';
   GRANT ALL PRIVILEGES ON DATABASE empleados_db TO empleados_user;
   ```

2. Ajustar las credenciales en `src/main/resources/application.properties` o suministrarlas mediante variables de entorno (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).

3. Al iniciar la aplicación Spring Boot ejecutará automáticamente `schema.sql` para crear la tabla `employees` si no existe.

## Ejecución local

### Con Maven

```bash
mvn spring-boot:run
```

La aplicación quedará disponible en `http://localhost:8080/employees`.

### Como JAR

```bash
mvn clean package
java -jar target/employees-mvc-1.0.0.jar
```

## Ejecución con Docker

```bash
docker build -t employees-mvc .
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/empleados_db \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  employees-mvc
```

Ajusta las variables de entorno según tu entorno de base de datos. El sitio quedará accesible en `http://localhost:8080/employees`.

## Ejecución con Docker Compose

```bash
docker compose up --build
```

- `app`: construye este proyecto y expone el puerto `8080`.
- `db`: levanta PostgreSQL 16 con las credenciales de ejemplo (`empleados_user/empleados_pass`) y expone `5432`.
- El volumen `db_data` preserva los datos entre reinicios.

Para detener y limpiar recursos: `docker compose down -v`.

## Notas

- Se usa JDBC mediante `NamedParameterJdbcTemplate` para mantener un control explícito de las consultas SQL.
- Thymeleaf gestiona las vistas, incluyendo validaciones y mensajes flash.
- Puedes extender el proyecto agregando autenticación, pruebas de integración o una capa REST con API externa sin romper la separación MVC.
