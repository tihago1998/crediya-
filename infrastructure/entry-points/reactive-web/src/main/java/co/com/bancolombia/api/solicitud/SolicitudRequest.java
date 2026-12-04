package co.com.bancolombia.api.solicitud;

import co.com.bancolombia.model.solicitud.Solicitud;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * JSON de entrada. Ejemplo:
 * <pre>{@code
 * { "documento_identidad": "1020304050", "monto": 5000000, "plazo": 24, "id_tipo_prestamo": 1 }
 * }</pre>
 * No tiene {@code id} ni estado: los asignan la base de datos y el caso de uso.
 */
public record SolicitudRequest(
        @JsonProperty("documento_identidad") String documentoIdentidad,
        BigDecimal monto,
        Integer plazo,
        @JsonProperty("id_tipo_prestamo") Long idTipoPrestamo) {

    public Solicitud toDomain() {
        return Solicitud.builder()
                .documentoIdentidad(documentoIdentidad)
                .monto(monto)
                .plazo(plazo)
                .idTipoPrestamo(idTipoPrestamo)
                .build();
    }
}
