package co.com.bancolombia.usecase.registrarsolicitud;

import co.com.bancolombia.model.estado.gateways.EstadoRepository;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.exceptions.TipoPrestamoNoExisteException;
import co.com.bancolombia.model.solicitud.Solicitud;
import co.com.bancolombia.model.solicitud.gateways.SolicitudRepository;
import co.com.bancolombia.model.tipoprestamo.gateways.TipoPrestamoRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Caso de uso HU2: registrar una solicitud de préstamo.
 *
 * <p>Valida los datos, comprueba que el tipo de préstamo exista, asigna el estado inicial
 * "Pendiente de revisión" y guarda la solicitud.</p>
 */
@RequiredArgsConstructor
public class RegistrarSolicitudUseCase {

    static final String ESTADO_INICIAL = "Pendiente de revisión";
    /** Solo dígitos, entre 5 y 15 (cédula, tarjeta de identidad, NIT sin dígito de verificación). */
    private static final Pattern FORMATO_DOCUMENTO = Pattern.compile("^\\d{5,15}$");

    private final SolicitudRepository solicitudRepository;
    private final TipoPrestamoRepository tipoPrestamoRepository;
    private final EstadoRepository estadoRepository;

    /**
     * @return la solicitud guardada, con su {@code id} y el estado inicial.
     *         Termina en error con {@link DatosInvalidosException} o {@link TipoPrestamoNoExisteException}.
     */
    public Mono<Solicitud> registrar(Solicitud solicitud) {
        return validar(solicitud)
                .flatMap(s -> tipoPrestamoRepository.buscarPorId(s.getIdTipoPrestamo()))
                .switchIfEmpty(Mono.error(TipoPrestamoNoExisteException::new))
                .flatMap(tipo -> estadoRepository.buscarPorNombre(ESTADO_INICIAL))
                // Si falta el estado en la base de datos es un error de configuración, no del cliente (500).
                .switchIfEmpty(Mono.error(() -> new IllegalStateException("No existe el estado " + ESTADO_INICIAL)))
                .map(estado -> solicitud.toBuilder().idEstado(estado.getId()).build())
                .flatMap(solicitudRepository::guardar);
    }

    /** Acumula todos los errores para devolverlos juntos al cliente. */
    private Mono<Solicitud> validar(Solicitud solicitud) {
        List<String> errores = new ArrayList<>();

        if (solicitud.getDocumentoIdentidad() == null || solicitud.getDocumentoIdentidad().isBlank()) {
            errores.add("El campo documento_identidad es obligatorio");
        } else if (!FORMATO_DOCUMENTO.matcher(solicitud.getDocumentoIdentidad()).matches()) {
            errores.add("El campo documento_identidad debe tener solo números (entre 5 y 15 dígitos)");
        }
        if (solicitud.getMonto() == null) {
            errores.add("El campo monto es obligatorio");
        } else if (solicitud.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            errores.add("El campo monto debe ser mayor que 0");
        }
        if (solicitud.getPlazo() == null) {
            errores.add("El campo plazo es obligatorio");
        } else if (solicitud.getPlazo() <= 0) {
            errores.add("El campo plazo debe ser mayor que 0");
        }
        if (solicitud.getIdTipoPrestamo() == null) {
            errores.add("El campo id_tipo_prestamo es obligatorio");
        }

        return errores.isEmpty() ? Mono.just(solicitud) : Mono.error(new DatosInvalidosException(errores));
    }
}
