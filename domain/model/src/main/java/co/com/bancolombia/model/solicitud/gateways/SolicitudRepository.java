package co.com.bancolombia.model.solicitud.gateways;

import co.com.bancolombia.model.solicitud.Solicitud;
import reactor.core.publisher.Mono;

public interface SolicitudRepository {

    /** Guarda la solicitud y la devuelve con el {@code id} generado. */
    Mono<Solicitud> guardar(Solicitud solicitud);
}
