# Sistema de gestión de pedidos

Backend REST con Java 21, Spring Boot, Maven y PostgreSQL. La persistencia usa exactamente dos entidades/tablas: `productos` y `pedidos`. La lista de productos de cada pedido se guarda como JSONB dentro de `pedidos`; no hay relaciones ni tabla intermedia.

## Base de datos

Instale PostgreSQL y cree una base de datos vacía:

```sql
CREATE DATABASE gestion_pedidos;
```

Configure estas variables de entorno antes de iniciar la aplicación. Los valores después de `:` en `application.yaml` son valores configurables de desarrollo; no contienen credenciales reales.

| Variable | Valor de desarrollo |
| --- | --- |
| `DB_PORT` | `5432` |
| `DB_NAME` | `gestion_pedidos` |
| `DB_USER` | Usuario de PostgreSQL configurado localmente |
| `DB_PASSWORD` | Contraseña local configurada en PostgreSQL |

Hibernate usa `ddl-auto: update` durante el desarrollo para crear/actualizar las tablas.

## Ejecutar

Desde la raíz del proyecto:

```powershell
$env:DB_PORT = "5432"
$env:DB_NAME = "gestion_pedidos"
$env:DB_USER = "su usuario local"
$env:DB_PASSWORD = "su contraseña local"
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Postman

Importe `postman/gestion-pedidos.postman_collection.json` en Postman y ejecute las solicitudes en el orden indicado. La colección crea productos, guarda sus IDs, crea un pedido con varios productos y conserva el código de verificación de la respuesta para las solicitudes de recepción. También incluye los casos de rechazo de cliente pendiente, stock insuficiente, producto inexistente, recepción prematura y código incorrecto.

El endpoint de creación responde con el pedido y el código de verificación; las consultas posteriores devuelven el pedido sin exponer ese código.

## Rutas implementadas

- `POST /api/productos`, `GET /api/productos`, `GET /api/productos/{id}`
- `POST /api/pedidos`, `GET /api/pedidos`, `GET /api/pedidos/{id}`
- `PUT /api/pedidos/{id}/enviar`, `PUT /api/pedidos/{id}/recibir`
