package co.com.bancolombia.usecase.registrarsolicitud;

import co.com.bancolombia.model.estado.Estado;
import co.com.bancolombia.model.estado.gateways.EstadoRepository;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.exceptions.TipoPrestamoNoExisteException;
import co.com.bancolombia.model.solicitud.Solicitud;
import co.com.bancolombia.model.solicitud.gateways.SolicitudRepository;
import co.com.bancolombia.model.tipoprestamo.TipoPrestamo;
import co.com.bancolombia.model.tipoprestamo.gateways.TipoPrestamoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas de {@link RegistrarSolicitudUseCase}. Los repositorios son mocks y los {@code Mono} se
 * verifican con {@link StepVerifier}.
 */
@ExtendWith(MockitoExtension.class)
class RegistrarSolicitudUseCaseTest {

    @Mock
    private SolicitudRepository solicitudRepository;
    @Mock
    private TipoPrestamoRepository tipoPrestamoRepository;
    @Mock
    private EstadoRepository estadoRepository;

    private RegistrarSolicitudUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarSolicitudUseCase(solicitudRepository, tipoPrestamoRepository, estadoRepository);
    }

    /** Solicitud que cumple todas las reglas; cada prueba cambia solo el campo que le interesa. */
    private static Solicitud.SolicitudBuilder solicitudValida() {
        return Solicitud.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("5000000"))
                .plazo(24)
                .idTipoPrestamo(1L);
    }

    @Test
    void registraSolicitudConEstadoPendienteDeRevision() {
        when(tipoPrestamoRepository.buscarPorId(1L)).thenReturn(Mono.just(new TipoPrestamo(1L, "Libre inversión")));
        when(estadoRepository.buscarPorNombre("Pendiente de revisión")).thenReturn(Mono.just(new Estado(1L, "Pendiente de revisión")));
        when(solicitudRepository.guardar(any())).thenAnswer(inv ->
                Mono.just(inv.<Solicitud>getArgument(0).toBuilder().id(10L).build()));

        StepVerifier.create(useCase.registrar(solicitudValida().build()))
                .assertNext(guardada -> {
                    assertEquals(10L, guardada.getId());
                    assertEquals(1L, guardada.getIdEstado());
                })
                .verifyComplete();

        ArgumentCaptor<Solicitud> captor = ArgumentCaptor.forClass(Solicitud.class);
        verify(solicitudRepository).guardar(captor.capture());
        assertEquals(1L, captor.getValue().getIdEstado());
    }

    @Test
    void rechazaTipoDePrestamoQueNoExiste() {
        when(tipoPrestamoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.registrar(solicitudValida().idTipoPrestamo(99L).build()))
                .expectError(TipoPrestamoNoExisteException.class)
                .verify();

        verify(solicitudRepository, never()).guardar(any());
    }

    @Test
    void fallaSiNoExisteElEstadoInicial() {
        when(tipoPrestamoRepository.buscarPorId(1L)).thenReturn(Mono.just(new TipoPrestamo(1L, "Libre inversión")));
        when(estadoRepository.buscarPorNombre(any())).thenReturn(Mono.empty());

        StepVerifier.create(useCase.registrar(solicitudValida().build()))
                .expectError(IllegalStateException.class)
                .verify();

        verify(solicitudRepository, never()).guardar(any());
    }

    /** Con todos los campos vacíos se reportan los 4 errores a la vez y no se consulta la base de datos. */
    @Test
    void rechazaCamposObligatoriosVacios() {
        Solicitud vacia = Solicitud.builder().documentoIdentidad("  ").build();

        StepVerifier.create(useCase.registrar(vacia))
                .expectErrorSatisfies(e -> assertEquals(List.of(
                        "El campo documento_identidad es obligatorio",
                        "El campo monto es obligatorio",
                        "El campo plazo es obligatorio",
                        "El campo id_tipo_prestamo es obligatorio"),
                        ((DatosInvalidosException) e).getErrores()))
                .verify();

        verifyNoInteractions(tipoPrestamoRepository, estadoRepository, solicitudRepository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234", "1234567890123456", "12a45678", "10 203 040"})
    void rechazaDocumentoConFormatoInvalido(String documento) {
        StepVerifier.create(useCase.registrar(solicitudValida().documentoIdentidad(documento).build()))
                .expectErrorSatisfies(e -> assertEquals(
                        List.of("El campo documento_identidad debe tener solo números (entre 5 y 15 dígitos)"),
                        ((DatosInvalidosException) e).getErrores()))
                .verify();
    }

    @Test
    void rechazaMontoYPlazoEnCeroONegativos() {
        Solicitud solicitud = solicitudValida().monto(BigDecimal.ZERO).plazo(-1).build();

        StepVerifier.create(useCase.registrar(solicitud))
                .expectErrorSatisfies(e -> assertEquals(List.of(
                        "El campo monto debe ser mayor que 0",
                        "El campo plazo debe ser mayor que 0"),
                        ((DatosInvalidosException) e).getErrores()))
                .verify();
    }

    /** Los límites del documento (5 y 15 dígitos) y un monto/plazo mínimos son válidos. */
    @Test
    void aceptaValoresEnLosLimites() {
        when(tipoPrestamoRepository.buscarPorId(1L)).thenReturn(Mono.just(new TipoPrestamo(1L, "Libre inversión")));
        when(estadoRepository.buscarPorNombre(any())).thenReturn(Mono.just(new Estado(1L, "Pendiente de revisión")));
        when(solicitudRepository.guardar(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(useCase.registrar(solicitudValida()
                        .documentoIdentidad("12345").monto(new BigDecimal("0.01")).plazo(1).build()))
                .expectNextCount(1)
                .verifyComplete();
        StepVerifier.create(useCase.registrar(solicitudValida().documentoIdentidad("123456789012345").build()))
                .expectNextCount(1)
                .verifyComplete();
    }
}
