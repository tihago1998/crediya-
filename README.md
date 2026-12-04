# CrediYa

Plataforma de solicitudes de préstamo construida con microservicios en Arquitectura Limpia
(scaffold de Bancolombia).

| Microservicio | Carpeta | Historia | Stack | Puerto | PostgreSQL |
|---|---|---|---|---|---|
| Usuarios | [`usuarios/`](usuarios) | HU1 – Registrar usuarios | Spring MVC + JPA | 8090 | 5433 |
| Solicitudes | [`solicitudes/`](solicitudes) | HU2 – Registrar solicitud de préstamo | WebFlux + R2DBC (reactivo) | 8091 | 5434 |

Cada microservicio es un proyecto Gradle independiente, con su propia base de datos.

## Cómo ejecutar uno

```bash
cd usuarios            # o: cd solicitudes
docker compose up -d   # levanta su PostgreSQL
./gradlew bootRun      # en Windows: gradlew.bat bootRun
```

## Endpoints

- `POST http://localhost:8090/api/v1/usuarios`
- `POST http://localhost:8091/api/v1/solicitud`

```json
{ "documento_identidad": "1020304050", "monto": 5000000, "plazo": 24, "id_tipo_prestamo": 1 }
```

## Tests

```bash
./gradlew test -x pitest   # sin -x pitest también corre las pruebas de mutación (más lento)
```
