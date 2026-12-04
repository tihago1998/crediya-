package co.com.bancolombia.model.tipoprestamo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/** Tipo de préstamo que ofrece CrediYa (Libre inversión, Vivienda, Vehículo...). */
@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class TipoPrestamo {
    private final Long id;
    private final String nombre;
}
