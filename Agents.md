# AGENTS.md

## Contexto del proyecto
Proyecto Maven de Acceso a Datos (2º DAM) que combina trabajo con **ficheros**, **JDBC** y **Hibernate** con **Lombok**, manteniendo el estilo y los patrones vistos en clase.

## Estructura de carpetas y clases
- `pom.xml`: dependencias de Hibernate ORM (`hibernate-core`), driver MySQL (`mysql-connector-j`) y Lombok (`lombok`), con Java 27 y UTF-8.
- `src/main/resources/hibernate.cfg.xml`: configuración de Hibernate apuntando a MySQL (`localhost:3306`), `hbm2ddl.auto` en `validate` y `current_session_context_class` en `thread`.
- `src/main/java/org/example/models/`:
    - `Cliente.java`
    - `Cita.java`
- `src/main/java/org/example/services/`:
    - `FicheroService.java`
    - `JdbcService.java`
    - `HibernateService.java`
- `src/main/java/org/example/Main.java`: clase principal para probar el flujo completo.

## Convenciones y reglas de trabajo
- Usar únicamente conceptos, anotaciones y clases trabajadas en clase de 2º DAM.
- Cuidar las relaciones bidireccionales y los métodos *helper* para evitar bucles en `toString`, `equals` y `hashCode` (`StackOverflowError`).
- Usar tipos acordes a la base de datos (por ejemplo, `Integer` para `INT`, `BigDecimal` para importes decimales, `LocalDate` / `LocalDateTime` para fechas).
- Gestionar conexiones y transacciones de forma limpia en JDBC y en Hibernate (`commit` y `rollback` cuando corresponda).
- Hacer commits atómicos y claros por cada avance o funcionalidad, sin coautoría.