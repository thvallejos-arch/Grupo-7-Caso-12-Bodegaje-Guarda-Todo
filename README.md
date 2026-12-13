# Guarda Todo

Aplicación de escritorio para administrar bodegas personales y comerciales. El proyecto aplica JavaFX con FXML/MVC, herencia y polimorfismo en el modelo, patrón DAO/Repository y persistencia relacional MySQL.

## Requisitos

- JDK 21 o superior
- Maven 3.9 o superior
- MySQL 8.0 o superior

## Preparar MySQL

Ejecuta `database/schema.sql` en MySQL. El script crea la base `guarda_todo`, las tablas normalizadas y algunos datos de ejemplo. La aplicación se conecta por defecto a `jdbc:mysql://localhost:3306/guarda_todo` con usuario `root` y contraseña vacía.

Para otro usuario, contraseña o URL, configura estas variables antes de ejecutar:

```bash
export GUARDA_TODO_DB_URL="jdbc:mysql://localhost:3306/guarda_todo?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export GUARDA_TODO_DB_USER="tu_usuario"
export GUARDA_TODO_DB_PASSWORD="tu_contraseña"
```

No se deben guardar credenciales reales en el repositorio.

## Compilar y ejecutar

```bash
mvn clean test
mvn javafx:run
```

La pantalla permite crear, listar, buscar en tiempo real, seleccionar/editar y eliminar bodegas. El tipo personal aplica un recargo del 10% y el comercial un 25% sobre la tarifa base.

## Estructura

- `model`: entidades, enumeración, clase abstracta e interfaz.
- `view`: vista FXML y estilos.
- `controller`: validación y eventos JavaFX.
- `dao`: contratos y acceso MySQL con consultas parametrizadas.
- `repository`: punto de acceso usado por el controlador.
- `db`: configuración centralizada de conexión.
- `database`: script SQL y MER normalizado.
- `docs/guia-defensa.md`: preparación para la defensa grupal.

El controlador depende del `BodegaRepository`; el Repository depende de los contratos DAO y las implementaciones MySQL gestionan los recursos con `try-with-resources`. Las escrituras verifican filas afectadas y los errores de SQL se muestran al usuario.

## Flujo colaborativo

Trabaja cada integrante desde su propia cuenta, en una rama de funcionalidad, con commits pequeños y descriptivos; integra mediante pull request a `main`. No compartan cuentas ni atribuyan commits de otra persona.
