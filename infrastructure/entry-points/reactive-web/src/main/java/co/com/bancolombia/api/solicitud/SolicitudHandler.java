package co.com.bancolombia.api.solicitud;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.usecase.registrarsolicitud.RegistrarSolicitudUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Atiende {@code POST /api/v1/solicitud}: convierte el JSON en {@code Solicitud}, llama al caso de
 * uso y responde 201. Los errores los traduce {@code ManejadorGlobalErrores}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SolicitudHandler {

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;

    public Mono<ServerResponse> registrar(ServerRequest request) {
        return request.bodyToMono(SolicitudRequest.class)
                .switchIfEmpty(Mono.error(() ->
                        new DatosInvalidosException(List.of("El cuerpo de la solicitud es obligatorio"))))
                .doOnNext(body -> log.info("POST /api/v1/solicitud - solicitud recibida"))
                .map(SolicitudRequest::toDomain)
                .flatMap(registrarSolicitudUseCase::registrar)
                .doOnNext(solicitud -> log.info("POST /api/v1/solicitud - solicitud registrada con id {}", solicitud.getId()))
                .flatMap(solicitud -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(SolicitudResponse.fromDomain(solicitud)));
    }
}
