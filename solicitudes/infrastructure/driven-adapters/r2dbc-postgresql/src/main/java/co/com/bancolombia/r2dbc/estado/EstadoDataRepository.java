package co.com.bancolombia.r2dbc.estado;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface EstadoDataRepository extends ReactiveCrudRepository<EstadoData, Long> {

    /** Consulta derivada del nombre del método: {@code SELECT ... WHERE nombre = ?}. */
    Mono<EstadoData> findByNombre(String nombre);
}
