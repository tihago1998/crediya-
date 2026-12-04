package co.com.bancolombia.model.estado;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/** Estado de una solicitud (Pendiente de revisión, Aprobada, Rechazada...). */
@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Estado {
    private final Long id;
    private final String nombre;
}
