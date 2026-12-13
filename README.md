# Guarda Todo

Sistema de escritorio para administrar bodegas personales y comerciales.

## Requisitos

- JDK 21
- Maven
- MySQL 8

## Configuración

Ejecuta `database/schema.sql` en MySQL.

La conexión usa por defecto usuario `root` y base `guarda_todo`. Puedes cambiarla con variables de entorno:

```bash
export GUARDA_TODO_DB_URL="jdbc:mysql://localhost:3306/guarda_todo?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export GUARDA_TODO_DB_USER="tu_usuario"
export GUARDA_TODO_DB_PASSWORD="tu_contraseña"
```

## Ejecución

```bash
mvn clean test
mvn javafx:run
```

La aplicación permite agregar, buscar, editar y eliminar bodegas.
