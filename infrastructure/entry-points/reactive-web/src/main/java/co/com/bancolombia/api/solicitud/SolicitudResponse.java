package co.com.bancolombia.api.solicitud;

import co.com.bancolombia.model.solicitud.Solicitud;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/** JSON de salida con la solicitud registrada. */
public record SolicitudResponse(
        Long id,
        @JsonProperty("documento_identidad") String documentoIdentidad,
        BigDecimal monto,
        Integer plazo,
        @JsonProperty("id_tipo_prestamo") Long idTipoPrestamo,
        @JsonProperty("id_estado") Long idEstado) {

    public static SolicitudResponse fromDomain(Solicitud s) {
        return new SolicitudResponse(s.getId(), s.getDocumentoIdentidad(), s.getMonto(), s.getPlazo(),
                s.getIdTipoPrestamo(), s.getIdEstado());
    }
}
