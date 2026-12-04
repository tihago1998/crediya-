package co.com.bancolombia.model.tipoprestamo.gateways;

import co.com.bancolombia.model.tipoprestamo.TipoPrestamo;
import reactor.core.publisher.Mono;

public interface TipoPrestamoRepository {

    /** Devuelve el tipo de préstamo, o un {@code Mono} vacío si no existe. */
    Mono<TipoPrestamo> buscarPorId(Long id);
}
