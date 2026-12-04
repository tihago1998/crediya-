package co.com.bancolombia.model.estado.gateways;

import co.com.bancolombia.model.estado.Estado;
import reactor.core.publisher.Mono;

public interface EstadoRepository {

    /** Devuelve el estado con ese nombre, o un {@code Mono} vacío si no existe. */
    Mono<Estado> buscarPorNombre(String nombre);
}
