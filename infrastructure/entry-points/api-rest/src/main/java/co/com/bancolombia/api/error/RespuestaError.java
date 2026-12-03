package co.com.bancolombia.api.error;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Cuerpo JSON estándar para todas las respuestas de error de la API.
 *
 * <p>Ejemplo:</p>
 * <pre>{@code
 * {
 *   "timestamp": "2026-11-11T10:15:30-05:00",
 *   "estado": 400,
 *   "codigo": "DATOS_INVALIDOS",
 *   "mensaje": "Los datos del usuario no son válidos",
 *   "errores": ["El campo nombres es obligatorio"],
 *   "ruta": "/api/v1/usuarios"
 * }
 * }</pre>
 *
 * @param timestamp momento en que ocurrió el error.
 * @param estado    código de estado HTTP (400, 409, 500...).
 * @param codigo    código de error estable y legible por máquina (p. ej. {@code CORREO_YA_REGISTRADO}).
 * @param mensaje   descripción general del error.
 * @param errores   detalle por campo; lista vacía si no aplica.
 * @param ruta      URI de la solicitud que falló.
 */
public record RespuestaError(
        OffsetDateTime timestamp,
        int estado,
        String codigo,
        String mensaje,
        List<String> errores,
        String ruta) {
}
