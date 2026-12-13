# Guía de preparación para la defensa (15 minutos)

Esta guía es material de estudio, no un texto para leer durante la exposición. Ambos integrantes deben poder explicar los tres aspectos porque el docente los asignará por sorteo.

## Distribución sugerida

| Tiempo | Tema |
|---|---|
| 0:00–1:00 | Caso de negocio, necesidad y recorrido de la aplicación |
| 1:00–5:00 | EA1: clases, encapsulamiento, herencia, interfaz y polimorfismo |
| 5:00–9:00 | EA2: JavaFX, FXML, MVC, validación y CRUD |
| 9:00–13:00 | EA3: MySQL, normalización, JDBC, DAO/Repository y sentencias |
| 13:00–15:00 | Demostración breve y preguntas |

## EA1: modelo orientado a objetos

- `Bodega` es abstracta: concentra estado común y exige definir tipo y detalle.
- `BodegaPersonal` y `BodegaComercial` heredan de `Bodega`, con datos específicos.
- Ambas implementan `Facturable`; `calcularTarifaMensual()` se redefine y produce un recargo distinto (10% y 25%).
- La pantalla recorre una `List<Bodega>` y obtiene el comportamiento de cada subtipo mediante despacho dinámico.
- `Cliente` se asocia a una bodega; los atributos son privados y se acceden mediante métodos.
- `EstadoBodega` limita el estado a valores válidos.

**Preguntas para practicar**

- ¿Por qué `Bodega` es abstracta? Porque no se crean bodegas genéricas; define lo compartido y deja los detalles de tipo a las clases concretas.
- ¿Dónde se evidencia polimorfismo? En el cálculo de tarifa invocado sobre objetos `Bodega`, cuya implementación depende de la clase concreta.
- ¿Qué excepción se valida al convertir números del formulario? `NumberFormatException`; se transforma en un mensaje de validación. Los errores JDBC (`SQLException`) también se capturan en la operación correspondiente.

## EA2: JavaFX y MVC

- `bodega-view.fxml` define la vista declarativa e inyecta sus componentes en `BodegaController`.
- La vista captura datos y presenta una `TableView`; el controlador valida, responde a eventos y llama al Repository.
- El modelo contiene las entidades y reglas de tarifa; no conoce JavaFX.
- La lista observable alimenta una `FilteredList`, por lo que la búsqueda filtra mientras se escribe.
- Seleccionar una fila carga sus datos al formulario; guardar crea o actualiza y eliminar solicita confirmación.
- La vista secundaria de detalle recibe la bodega seleccionada a través de `BodegaDetailController` y se cierra sin alterar el estado de la vista principal.
- El controlador valida campos requeridos y números positivos antes de invocar persistencia.
- La sobrecarga `calcularTarifaMensual(descuentoPorcentual)` aplica un descuento validado sobre la tarifa polimórfica.

**Recorrido de una modificación**

El usuario selecciona una fila y edita el formulario; el controlador valida y construye el subtipo correspondiente; llama a `BodegaRepository`; tras confirmar la operación recarga la colección observable y la tabla refleja el cambio.

## EA3: MySQL e integración

- `database/schema.sql` define `clientes` y `bodegas`, claves primarias, unicidad, validaciones y la clave foránea opcional.
- La separación de clientes evita repetir sus datos de contacto en cada bodega.
- `DatabaseConnection` concentra URL y credenciales, configurables por variables de entorno.
- `BodegaDao` y `ClienteDao` definen contratos; `MySqlBodegaDao` y `MySqlClienteDao` ejecutan JDBC parametrizado.
- `BodegaRepository` centraliza la operación de aplicación. El controlador no accede al DAO ni a JDBC.
- `PreparedStatement` evita concatenar los valores ingresados; `try-with-resources` libera conexión, sentencia y resultados.
- Inserción, actualización y eliminación verifican el número de filas; las consultas mapean resultados a objetos.

**Demostración sugerida**

1. Abrir la aplicación con el servidor MySQL iniciado y mostrar registros existentes.
2. Buscar una bodega por código o cliente.
3. Crear una bodega personal y mostrar su tarifa con recargo.
4. Seleccionarla, cambiar estado o datos y guardar.
5. Eliminarla y comprobar que desaparece tras recargar.

## Trabajo colaborativo

Cada integrante debe explicar su rama y sus propios commits desde su cuenta. Mantengan evidencia auténtica: commits descriptivos a lo largo del desarrollo y una rama de trabajo integrada mediante merge. Un integrante no debe crear commits con la identidad de otro.

## Antes de presentar

- Probar en el equipo de evaluación: MySQL iniciado, script cargado, variables correctas, `mvn clean test` y `mvn javafx:run`.
- Ensayar una reconexión desde cero; no depender de datos temporales de la sesión.
- Confirmar que el docente aprobó el caso y que el repositorio cumple el nivel de visibilidad requerido.
