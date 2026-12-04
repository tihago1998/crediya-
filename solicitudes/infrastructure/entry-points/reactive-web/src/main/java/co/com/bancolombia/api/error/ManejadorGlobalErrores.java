package co.com.bancolombia.api.error;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.exceptions.TipoPrestamoNoExisteException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Atrapa cualquier error de la aplicación y responde siempre con el mismo JSON ({@link RespuestaError}).
 *
 * <table>
 *   <caption>Excepción → respuesta</caption>
 *   <tr><td>{@link DatosInvalidosException}</td><td>400 DATOS_INVALIDOS</td></tr>
 *   <tr><td>{@link TipoPrestamoNoExisteException}</td><td>400 TIPO_PRESTAMO_INVALIDO</td></tr>
 *   <tr><td>JSON mal formado o tipo de dato incorrecto</td><td>400 FORMATO_INVALIDO</td></tr>
 *   <tr><td>Errores de Spring (404, 405, 415...)</td><td>su código, SOLICITUD_INVALIDA</td></tr>
 *   <tr><td>Cualquier otro</td><td>500 ERROR_INTERNO, sin detalles técnicos</td></tr>
 * </table>
 */
@Slf4j
@Component
@Order(-2) // Antes que el manejador por defecto de Spring Boot (orden -1).
@RequiredArgsConstructor
public class ManejadorGlobalErrores implements WebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(error);
        }
        RespuestaError respuesta = construir(error, exchange.getRequest().getPath().value());
        response.setStatusCode(HttpStatusCode.valueOf(respuesta.estado()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] json = objectMapper.writeValueAsBytes(respuesta);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(json)));
    }

    private RespuestaError construir(Throwable error, String ruta) {
        return switch (error) {
            case DatosInvalidosException e -> {
                log.warn("Datos inválidos en {}: {}", ruta, e.getErrores());
                yield respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", e.getMessage(), e.getErrores(), ruta);
            }
            case TipoPrestamoNoExisteException e -> {
                log.warn("Tipo de préstamo inexistente en {}", ruta);
                yield respuesta(HttpStatus.BAD_REQUEST, "TIPO_PRESTAMO_INVALIDO", e.getMessage(), List.of(), ruta);
            }
            case ServerWebInputException e -> {
                log.warn("Cuerpo ilegible en {}: {}", ruta, e.getMostSpecificCause().getMessage());
                yield respuesta(HttpStatus.BAD_REQUEST, "FORMATO_INVALIDO",
                        "El cuerpo de la solicitud no es válido", List.of(), ruta);
            }
            case ResponseStatusException e -> {
                log.warn("Solicitud inválida en {}: {}", ruta, e.getMessage());
                HttpStatus estado = HttpStatus.resolve(e.getStatusCode().value());
                String mensaje = estado != null ? estado.getReasonPhrase() : "Solicitud no válida";
                yield respuesta(e.getStatusCode(), "SOLICITUD_INVALIDA", mensaje, List.of(), ruta);
            }
            default -> {
                log.error("Error inesperado en {}", ruta, error);
                yield respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                        "Ocurrió un error inesperado. Intente nuevamente más tarde", List.of(), ruta);
            }
        };
    }

    private static RespuestaError respuesta(HttpStatusCode estado, String codigo, String mensaje,
                                            List<String> errores, String ruta) {
        return new RespuestaError(OffsetDateTime.now(), estado.value(), codigo, mensaje, errores, ruta);
    }
}
