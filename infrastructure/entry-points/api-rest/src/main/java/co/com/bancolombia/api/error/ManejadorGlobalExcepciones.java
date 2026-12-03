package co.com.bancolombia.api.error;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.DatabindException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Manejador centralizado de excepciones de la API REST.
 *
 * <p>Convierte cualquier error en una respuesta JSON con formato uniforme ({@link RespuestaError}),
 * de modo que el cliente siempre recibe la misma estructura:</p>
 *
 * <table>
 *   <caption>Mapeo de excepciones a respuestas HTTP</caption>
 *   <tr><th>Excepción</th><th>HTTP</th><th>Código</th></tr>
 *   <tr><td>{@link DatosInvalidosException}</td><td>400</td><td>DATOS_INVALIDOS</td></tr>
 *   <tr><td>{@link HttpMessageNotReadableException} (JSON mal formado o tipo incorrecto)</td>
 *       <td>400</td><td>FORMATO_INVALIDO</td></tr>
 *   <tr><td>{@link CorreoYaRegistradoException}</td><td>409</td><td>CORREO_YA_REGISTRADO</td></tr>
 *   <tr><td>Errores propios de Spring MVC (404, 405, 415...)</td><td>el original</td>
 *       <td>SOLICITUD_INVALIDA</td></tr>
 *   <tr><td>Cualquier otra excepción</td><td>500</td><td>ERROR_INTERNO</td></tr>
 * </table>
 *
 * <p>En el caso 500 no se expone el detalle técnico al cliente; solo se registra en el log.</p>
 */
@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    /** Validaciones de negocio fallidas: 400 con la lista de errores por campo. */
    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<RespuestaError> datosInvalidos(DatosInvalidosException e, HttpServletRequest request) {
        log.warn("Datos inválidos en {}: {}", request.getRequestURI(), e.getErrores());
        return construir(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", e.getMessage(), e.getErrores(), request);
    }

    /** Correo duplicado: 409 Conflict. */
    @ExceptionHandler(CorreoYaRegistradoException.class)
    public ResponseEntity<RespuestaError> correoYaRegistrado(CorreoYaRegistradoException e,
                                                             HttpServletRequest request) {
        log.warn("Conflicto en {}: {}", request.getRequestURI(), e.getMessage());
        return construir(HttpStatus.CONFLICT, "CORREO_YA_REGISTRADO", e.getMessage(), List.of(), request);
    }

    /**
     * Cuerpo JSON que no se puede leer (sintaxis inválida o tipo de dato incorrecto, por ejemplo
     * {@code "salario_base": "abc"} o una fecha mal formada): 400.
     *
     * <p>Cuando Jackson indica qué campo falló, se incluye su nombre en la lista de errores.</p>
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaError> cuerpoIlegible(HttpMessageNotReadableException e,
                                                         HttpServletRequest request) {
        List<String> errores = List.of();
        if (e.getCause() instanceof DatabindException databind && !databind.getPath().isEmpty()) {
            String campo = databind.getPath().stream()
                    .map(DatabindException.Reference::getPropertyName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            errores = List.of("El campo " + campo + " tiene un formato o tipo de dato inválido");
        }
        log.warn("Cuerpo de solicitud ilegible en {}: {}", request.getRequestURI(),
                e.getMostSpecificCause().getMessage());
        return construir(HttpStatus.BAD_REQUEST, "FORMATO_INVALIDO",
                "El cuerpo de la solicitud no es válido", errores, request);
    }

    /**
     * Captura todo lo demás.
     *
     * <ul>
     *   <li>Si es una excepción de Spring MVC con código HTTP propio (ruta inexistente, método no
     *       permitido, content-type no soportado...), se respeta ese código.</li>
     *   <li>Si no, se responde 500 con un mensaje genérico y se registra la traza completa.</li>
     * </ul>
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> errorInesperado(Exception e, HttpServletRequest request) {
        if (e instanceof ErrorResponse errorDeSpring) {
            // Excepciones propias de Spring MVC (404, 405, 415, etc.): se respeta su código HTTP
            // pero se responde con el mismo formato de error.
            HttpStatusCode estado = errorDeSpring.getStatusCode();
            log.warn("Error de solicitud en {}: {} {}", request.getRequestURI(), estado.value(), e.getMessage());
            HttpStatus conocido = HttpStatus.resolve(estado.value());
            String mensaje = conocido != null ? conocido.getReasonPhrase() : "Solicitud no válida";
            return construir(estado, "SOLICITUD_INVALIDA", mensaje, List.of(), request);
        }
        log.error("Error inesperado en {}", request.getRequestURI(), e);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Ocurrió un error inesperado. Intente nuevamente más tarde", List.of(), request);
    }

    /** Arma la respuesta HTTP con el cuerpo {@link RespuestaError}. */
    private static ResponseEntity<RespuestaError> construir(HttpStatusCode estado, String codigo, String mensaje,
                                                            List<String> errores, HttpServletRequest request) {
        return ResponseEntity.status(estado).body(new RespuestaError(
                OffsetDateTime.now(), estado.value(), codigo, mensaje, errores, request.getRequestURI()));
    }
}
