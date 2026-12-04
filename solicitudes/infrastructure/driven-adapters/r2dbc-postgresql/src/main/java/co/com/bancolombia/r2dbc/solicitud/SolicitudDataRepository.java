package co.com.bancolombia.r2dbc.solicitud;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface SolicitudDataRepository extends ReactiveCrudRepository<SolicitudData, Long> {
}
