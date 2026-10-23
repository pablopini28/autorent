# Autorent · MDAI · Entrega 1
## Estudiante
|       Nombre        | Usuario Git | Partes principales en las que ha trabajado |

|Pablo Pinilla Gamero | pablopini28 | Entidad Vehiculo, controladores (Web y REST), servicio en memoria, vistas Thymeleaf con CSS y documentación |
## Temática
AutoRent es una aplicación diseñada para agilizar la gestión operativa y el alquiler de una flota de vehículos comerciales y de pasajeros. Permite a los administradores y clientes consultar en tiempo real el inventario disponible, filtrar según características operativas y consultar tarifas dinámicas por días o semanas.


Entidad principal: **Vehiculo** 
- **Atributos:** `id` (Long), `marca` (String), `modelo` (String), `matricula` (String), `plazas` (int), `transAutomatica` (boolean), `precioDia` (BigDecimal), `fechaMatriculacion` (LocalDate), `disponible` (boolean).


- **Valor calculado:** `precioSemanal` (calcula el coste de un alquiler de 7 días aplicando automáticamente un descuento porcentual configurable del 15% sobre la tarifa base diaria).
## Vídeo de presentación
<enlace al vídeo narrado>
## Cómo arrancar
Requisitos: JDK 21.
./mvnw spring-boot:run
Página de inicio: http://localhost:8080/
## API REST
| Método |    Ruta      |                            Parámetros                                               |                    Respuesta                  |

| `GET` |`/api/vehiculos`|(String, opcional: `todos`, `disponibles`, `alquilados`, `automaticos`, `economicos`) | Array JSON con la lista de vehículos (200 OK) |

| `GET` | `/api/vehiculos/{id}` | `id` en path (Long, obligatorio)                                             | Objeto JSON con el vehículo (200 OK) o mensaje de error (404 Not Found) |
### Ejemplos (salidas reales)
**curl.exe -s http://localhost:8080/api/vehiculos/1**

{"id":1,"marca":"Toyota","modelo":"Yaris","matricula":"1234-BBB","precioDia":28.0,"plazas":5,"transAutomatica":false,"fechaMatriculacion":"2023-03-15","disponible":true,"precioSemanal":166.6,"vehiculoFamiliar":true}

curl.exe -i http://localhost:8080/api/vehiculos/9999

**$ curl -i localhost:8080/api/<recurso>/9999**

HTTP/1.1 404
Content-Type: application/json
Transfer-Encoding: chunked
Date: Wed, 21 Oct 2026 21:38:46 GMT
## Vistas
| Ruta | Qué muestra |

| `/` | Redirección directa hacia `/vehiculos`. |

| `/vehiculos` | Listado interactivo de la flota en formato de tabla con insignias de estado (disponible/alquilado), precio por día formateado y botones de filtrado (todos, disponibles, alquilados, automáticos, económicos). |

| `/vehiculos/{id}` | Ficha de detalle del vehículo en vista de tarjeta, mostrando todas las especificaciones técnicas (plazas, transmisión, fecha de matriculación), desglose de precio diario y semanal con descuento, y botón para regresar al listado. |

## Configuración
| Propiedad | Valor por defecto | Efecto |

| `autorent.empresa.nombre` | `AutoRent España S.L.` | Nombre comercial que se muestra dinámicamente en el encabezado de las vistas web Thymeleaf. |

| `autorent.descuento.semanal` | `0.15` | Porcentaje de descuento (15%) aplicado para calcular el campo derivado `precioSemanal`. |

| `server.port` | `8080` | Puerto TCP en el que el servidor web embebido (Tomcat) escucha peticiones. |



**Demostración:**

java -jar target/autorent-0.0.1-SNAPSHOT.jar --autorent.empresa.nombre="AutoRent Espana"
## Decisiones de diseño
- **Por qué esta entidad y estos atributos.**

Se ha hecho la entidad `Vehiculo` como eje central de la practica porque representa la unidad operativa y de negocio en un servicio de alquiler. Se seleccionaron atributos descriptivos (`marca`, `modelo`, `matricula`), funcionales (`plazas`, `transAutomatica`) y comerciales (`precioDia`, `disponible`, `fechaMatriculacion`) para cubrir tanto las necesidades de filtrado del cliente como el control de inventario de la empresa. Como valor calculado se implementó `precioSemanal`, el cual aplica dinámicamente un descuento comercial configurable sobre la tarifa base de 7 días.


- **Qué consultas propias habéis elegido y por qué son útiles.**

Se implementaron filtros por disponibilidad (`disponibles`, `alquilados`), por tipo de transmisión (`automaticos`) y por rango de precio (`economicos`). Estas consultas responden a los casos de uso más frecuentes de un usuario: identificar de inmediato unidades listas para contratar sin perder tiempo revisando las reservadas, filtrar por comodidad de conducción o ajustar la búsqueda a presupuestos ajustados sin tener que paginar todo el catálogo completo.

- **Qué cambiaría al pasar a base de datos en la entrega 2.**

La lista estática en memoria (`List<Vehiculo>`) y la asignación manual de identificadores se sustituirán por una base de datos relacional.

Las operaciones de filtrado basadas en Java Streams se trasladarán a un repositorio Spring Data (`VehiculoRepository extends JpaRepository<Vehiculo, Long>`), permitiendo que el motor de la base de datos resuelva las búsquedas con sentencias SQL optimizadas mediante cláusulas `WHERE`. 

Se aplicarán restricciones de unicidad e índices a nivel de base de datos sobre el campo `matricula` (`@Column(unique = true)`).



## Mejora Opcional: alta con formulario

**curl.exe -i -X POST http://localhost:8080/vehiculos/nuevo -d "marca=Seat&modelo=Leon&matricula=5555-XYZ&plazas=5&precioDia=35.00&fechaMatriculacion=2024-02-01&disponible=true"**


HTTP/1.1 302
Set-Cookie: JSESSIONID=81F8DDBB87F19C828729C7DDDED52542; Path=/; HttpOnly
Location: http://localhost:8080/vehiculos;jsessionid=81F8DDBB87F19C828729C7DDDED52542
Content-Language: es-ES
Content-Length: 0


## Vídeo demostrativo
- **Enlace al vídeo narrado (R8):** [Ver vídeo en YouTube](PEGA_AQUÍ_TU_ENLACE_DE_YOUTUBE)