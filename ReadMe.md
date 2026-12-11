# Proyecto Integrador: Ficheros, JDBC e Hibernate (2º DAM)

Proyecto Maven para la asignatura de **Acceso a Datos** que reúne:
- Lectura y escritura de **ficheros**.
- Acceso directo a base de datos mediante **JDBC**.
- Mapeo objeto-relacional, consultas y transacciones con **Hibernate**.
- Reducción de código repetitivo con **Lombok**.

## Estructura del proyecto

```text
├── pom.xml
├── AGENTS.md
├── README.md
└── src/main
    ├── resources/
    │   └── hibernate.cfg.xml
    └── java/org/example
        ├── Main.java
        ├── models/
        │   ├── Cliente.java
        │   └── Cita.java
        └── services/
            ├── FicheroService.java
            ├── JdbcService.java
            └── HibernateService.java