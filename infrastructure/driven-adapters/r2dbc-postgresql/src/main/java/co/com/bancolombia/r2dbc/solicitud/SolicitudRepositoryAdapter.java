package co.com.bancolombia.r2dbc.solicitud;

import co.com.bancolombia.model.solicitud.Solicitud;
import co.com.bancolombia.model.solicitud.gateways.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/** Implementa el puerto {@link SolicitudRepository} con R2DBC. */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SolicitudRepositoryAdapter implements SolicitudRepository {

    private final SolicitudDataRepository repository;

    @Override
    public Mono<Solicitud> guardar(Solicitud solicitud) {
        return repository.save(toData(solicitud))
                .doOnNext(guardada -> log.debug("Solicitud persistida con id {}", guardada.getId()))
                .map(SolicitudRepositoryAdapter::toDomain);
    }

    private static SolicitudData toData(Solicitud s) {
        return new SolicitudData(s.getId(), s.getDocumentoIdentidad(), s.getMonto(), s.getPlazo(),
                s.getIdTipoPrestamo(), s.getIdEstado());
    }

    private static Solicitud toDomain(SolicitudData d) {
        return new Solicitud(d.getId(), d.getDocumentoIdentidad(), d.getMonto(), d.getPlazo(),
                d.getIdTipoPrestamo(), d.getIdEstado());
    }
}
