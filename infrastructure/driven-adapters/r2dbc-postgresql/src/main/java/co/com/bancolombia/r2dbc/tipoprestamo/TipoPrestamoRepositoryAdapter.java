package co.com.bancolombia.r2dbc.tipoprestamo;

import co.com.bancolombia.model.tipoprestamo.TipoPrestamo;
import co.com.bancolombia.model.tipoprestamo.gateways.TipoPrestamoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/** Implementa el puerto {@link TipoPrestamoRepository} con R2DBC. */
@Repository
@RequiredArgsConstructor
public class TipoPrestamoRepositoryAdapter implements TipoPrestamoRepository {

    private final TipoPrestamoDataRepository repository;

    @Override
    public Mono<TipoPrestamo> buscarPorId(Long id) {
        return repository.findById(id)
                .map(data -> new TipoPrestamo(data.getId(), data.getNombre()));
    }
}
