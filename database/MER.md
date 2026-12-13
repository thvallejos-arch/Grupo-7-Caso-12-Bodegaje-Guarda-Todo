# Modelo Entidad-Relación normalizado

```mermaid
erDiagram
    CLIENTES ||--o{ BODEGAS : arrienda
    CLIENTES {
        INT id PK
        VARCHAR nombre
        VARCHAR rut UK
        VARCHAR telefono
        VARCHAR correo UK
    }
    BODEGAS {
        INT id PK
        VARCHAR codigo UK
        VARCHAR descripcion
        DECIMAL superficie_m2
        DECIMAL tarifa_base
        ENUM estado
        ENUM tipo
        VARCHAR detalle_tipo
        INT cliente_id FK
    }
```

`CLIENTES` y `BODEGAS` están separadas para no repetir datos de contacto por cada unidad. Cada bodega puede estar sin cliente o asociada a un cliente; un cliente puede tener varias bodegas. La columna `tipo` discrimina las especializaciones `BodegaPersonal` y `BodegaComercial`; `detalle_tipo` contiene el dato específico de cada subtipo. Identificadores y atributos de contacto/código tienen restricciones de unicidad y la relación se garantiza mediante clave foránea.

El esquema mantiene una fila de `BODEGAS` por unidad y los atributos compartidos se guardan una sola vez. Los campos específicos del subtipo se almacenan en `detalle_tipo`, interpretado según `tipo`; no se duplican tablas de atributos comunes.
