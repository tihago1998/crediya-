package co.com.bancolombia.api.error;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Cuerpo JSON de todas las respuestas de error (mismo formato que el microservicio de usuarios).
 *
 * @param codigo  código estable para que el cliente lo interprete (p. ej. {@code TIPO_PRESTAMO_INVALIDO}).
 * @param errores detalle por campo; lista vacía si no aplica.
 */
public record RespuestaError(
        OffsetDateTime timestamp,
        int estado,
        String codigo,
        String mensaje,
        List<String> errores,
        String ruta) {
}
