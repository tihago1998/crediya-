package co.com.bancolombia.api;

import co.com.bancolombia.api.error.ManejadorGlobalErrores;
import co.com.bancolombia.api.solicitud.SolicitudHandler;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.exceptions.TipoPrestamoNoExisteException;
import co.com.bancolombia.model.solicitud.Solicitud;
import co.com.bancolombia.usecase.registrarsolicitud.RegistrarSolicitudUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Prueba el endpoint {@code POST /api/v1/solicitud} de punta a punta en la capa web: rutas, handler,
 * conversión JSON y manejo de errores. El caso de uso es un mock.
 */
@ContextConfiguration(classes = {RouterRest.class, SolicitudHandler.class, ManejadorGlobalErrores.class})
@WebFluxTest
class RouterRestTest {

    private static final String URL = "/api/v1/solicitud";
    private static final String CUERPO_VALIDO = """
            { "documento_identidad": "1020304050", "monto": 5000000, "plazo": 24, "id_tipo_prestamo": 1 }
            """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private RegistrarSolicitudUseCase registrarSolicitudUseCase;

    private WebTestClient.ResponseSpec enviar(String cuerpo) {
        return webTestClient.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cuerpo)
                .exchange();
    }

    @Test
    void registraSolicitudYResponde201() {
        when(registrarSolicitudUseCase.registrar(any())).thenAnswer(inv ->
                Mono.just(inv.<Solicitud>getArgument(0).toBuilder().id(10L).idEstado(1L).build()));

        enviar(CUERPO_VALIDO)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(10)
                .jsonPath("$.documento_identidad").isEqualTo("1020304050")
                .jsonPath("$.monto").isEqualTo(5000000)
                .jsonPath("$.plazo").isEqualTo(24)
                .jsonPath("$.id_tipo_prestamo").isEqualTo(1)
                .jsonPath("$.id_estado").isEqualTo(1);
    }

    @Test
    void datosInvalidosResponde400ConLaListaDeErrores() {
        when(registrarSolicitudUseCase.registrar(any()))
                .thenReturn(Mono.error(new DatosInvalidosException(List.of("El campo monto es obligatorio"))));

        enviar(CUERPO_VALIDO)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.errores[0]").isEqualTo("El campo monto es obligatorio")
                .jsonPath("$.ruta").isEqualTo(URL);
    }

    @Test
    void tipoDePrestamoInexistenteResponde400() {
        when(registrarSolicitudUseCase.registrar(any())).thenReturn(Mono.error(new TipoPrestamoNoExisteException()));

        enviar(CUERPO_VALIDO)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("TIPO_PRESTAMO_INVALIDO")
                .jsonPath("$.mensaje").isEqualTo("El tipo de préstamo seleccionado no existe");
    }

    @Test
    void jsonMalFormadoResponde400SinLlamarAlCasoDeUso() {
        enviar("{ \"monto\": \"abc\" }")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("FORMATO_INVALIDO");

        verifyNoInteractions(registrarSolicitudUseCase);
    }

    @Test
    void cuerpoVacioResponde400() {
        webTestClient.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errores[0]").isEqualTo("El cuerpo de la solicitud es obligatorio");
    }

    @Test
    void contenidoQueNoEsJsonResponde415() {
        webTestClient.post().uri(URL)
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("hola")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");
    }

    /** Un error técnico no debe filtrar detalles internos al cliente. */
    @Test
    void errorInesperadoResponde500ConMensajeGenerico() {
        when(registrarSolicitudUseCase.registrar(any()))
                .thenReturn(Mono.error(new IllegalStateException("conexión a la base de datos rechazada")));

        enviar(CUERPO_VALIDO)
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ERROR_INTERNO")
                .jsonPath("$.mensaje").isEqualTo("Ocurrió un error inesperado. Intente nuevamente más tarde");
    }

    @Test
    void rutaInexistenteResponde404ConElMismoFormato() {
        webTestClient.get().uri("/api/v1/no-existe")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");
    }

    @Test
    void montoConDecimalesSeConservaExacto() {
        when(registrarSolicitudUseCase.registrar(any())).thenAnswer(inv -> Mono.just(inv.<Solicitud>getArgument(0)));

        enviar("{ \"documento_identidad\": \"12345\", \"monto\": 1500000.75, \"plazo\": 12, \"id_tipo_prestamo\": 2 }")
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.monto").isEqualTo(new BigDecimal("1500000.75").doubleValue());
    }
}
