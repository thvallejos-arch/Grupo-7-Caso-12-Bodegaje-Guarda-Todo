# Auditoría de la pauta

## Estado al recibir el repositorio

El repositorio contenía únicamente un README, sin código fuente, esquema SQL, pruebas ni documentación técnica. Solo había un commit en `main`, sin ramas de desarrollo, y la visibilidad configurada era privada.

## Cobertura incorporada

| Área | Evidencia actual |
|---|---|
| EA1 / modelo OOP | Entidades encapsuladas; `Bodega` abstracta; subtipos personal/comercial; interfaz `Facturable`; cálculo polimórfico y sobrecarga; colecciones tipadas y excepciones específicas. |
| EA2 / JavaFX y MVC | Maven y módulos JavaFX; vistas FXML; controlador; tabla observable con filtro instantáneo; formulario validado; CRUD y ventana secundaria que recibe la bodega seleccionada. |
| DAO/Repository | Contratos DAO, implementaciones JDBC MySQL y Repository; el controlador solo depende del Repository. |
| EA3 / MySQL | Dependencia JDBC; conexión centralizada y configurable; esquema relacional normalizado con PK/FK/constraints; CRUD parametrizado; mapeo de resultados y liberación de recursos. |
| Validación técnica | Prueba del modelo y prueba de integración CRUD contra MySQL 8.4; arranque de JavaFX con FXML y MySQL disponibles. |
| Entrega | Script SQL, MER en `database/MER.md`, instrucciones de ejecución, guía de defensa y `.gitignore`. |

## Pendientes que requieren acción del equipo

- La pauta pide repositorio público, pero el repositorio sigue privado. Cambiar visibilidad expone públicamente el código y requiere autorización explícita del propietario.
- Ambos integrantes deben aportar commits reales desde sus propias cuentas, distribuidos durante el desarrollo. No se deben simular commits ni usar la identidad de la otra persona.
- La rama `feature/javafx-mysql-app` debe integrarse a `main` mediante el flujo acordado por el equipo.
- El equipo debe confirmar con el docente que el caso fue aprobado.
- La pauta combina una exigencia de serialización a archivo en EA2 con la instrucción específica de que toda persistencia final sea relacional y no use archivos. Esta implementación prioriza la instrucción específica y persiste en MySQL; consulten al docente si espera evidencia adicional de una etapa previa con archivos.
- Antes de entregar, ejecutar la aplicación en el equipo de evaluación con MySQL instalado, script cargado y credenciales configuradas. El acceso a AVA y el cambio de visibilidad del repositorio no se pueden completar desde el código fuente.
