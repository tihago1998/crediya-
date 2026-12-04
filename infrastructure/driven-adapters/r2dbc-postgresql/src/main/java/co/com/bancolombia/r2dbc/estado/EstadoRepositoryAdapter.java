package co.com.bancolombia.r2dbc.estado;

import co.com.bancolombia.model.estado.Estado;
import co.com.bancolombia.model.estado.gateways.EstadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/** Implementa el puerto {@link EstadoRepository} con R2DBC. */
@Repository
@RequiredArgsConstructor
public class EstadoRepositoryAdapter implements EstadoRepository {

    private final EstadoDataRepository repository;

    @Override
    public Mono<Estado> buscarPorNombre(String nombre) {
        return repository.findByNombre(nombre)
                .map(data -> new Estado(data.getId(), data.getNombre()));
    }
}
