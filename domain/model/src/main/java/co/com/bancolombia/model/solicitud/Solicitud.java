package co.com.bancolombia.model.solicitud;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * Solicitud de préstamo que un cliente envía a CrediYa. Es inmutable: para cambiar un campo se usa
 * {@code toBuilder()}.
 */
@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Solicitud {
    /** Lo asigna la base de datos; es {@code null} antes de guardar. */
    private final Long id;
    private final String documentoIdentidad;
    private final BigDecimal monto;
    /** Plazo en meses. */
    private final Integer plazo;
    private final Long idTipoPrestamo;
    /** Lo asigna el caso de uso ("Pendiente de revisión"); el cliente no lo elige. */
    private final Long idEstado;
}
