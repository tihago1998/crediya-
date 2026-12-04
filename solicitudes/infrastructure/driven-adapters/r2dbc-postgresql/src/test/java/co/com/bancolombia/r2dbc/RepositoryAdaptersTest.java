package co.com.bancolombia.r2dbc;

import co.com.bancolombia.model.solicitud.Solicitud;
import co.com.bancolombia.r2dbc.estado.EstadoData;
import co.com.bancolombia.r2dbc.estado.EstadoDataRepository;
import co.com.bancolombia.r2dbc.estado.EstadoRepositoryAdapter;
import co.com.bancolombia.r2dbc.solicitud.SolicitudData;
import co.com.bancolombia.r2dbc.solicitud.SolicitudDataRepository;
import co.com.bancolombia.r2dbc.solicitud.SolicitudRepositoryAdapter;
import co.com.bancolombia.r2dbc.tipoprestamo.TipoPrestamoData;
import co.com.bancolombia.r2dbc.tipoprestamo.TipoPrestamoDataRepository;
import co.com.bancolombia.r2dbc.tipoprestamo.TipoPrestamoRepositoryAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Verifica que los adaptadores conviertan bien entre las filas de la base de datos y el dominio. */
@ExtendWith(MockitoExtension.class)
class RepositoryAdaptersTest {

    @Mock
    private SolicitudDataRepository solicitudDataRepository;
    @Mock
    private TipoPrestamoDataRepository tipoPrestamoDataRepository;
    @Mock
    private EstadoDataRepository estadoDataRepository;

    @Test
    void guardaSolicitudYDevuelveElIdGenerado() {
        when(solicitudDataRepository.save(any())).thenAnswer(inv -> {
            SolicitudData data = inv.getArgument(0);
            data.setId(7L);
            return Mono.just(data);
        });
        Solicitud solicitud = Solicitud.builder().documentoIdentidad("1020304050")
                .monto(new BigDecimal("5000000")).plazo(24).idTipoPrestamo(2L).idEstado(1L).build();

        StepVerifier.create(new SolicitudRepositoryAdapter(solicitudDataRepository).guardar(solicitud))
                .assertNext(guardada -> {
                    assertEquals(7L, guardada.getId());
                    assertEquals("1020304050", guardada.getDocumentoIdentidad());
                    assertEquals(new BigDecimal("5000000"), guardada.getMonto());
                    assertEquals(24, guardada.getPlazo());
                    assertEquals(2L, guardada.getIdTipoPrestamo());
                    assertEquals(1L, guardada.getIdEstado());
                })
                .verifyComplete();
    }

    @Test
    void buscaTipoDePrestamoPorId() {
        when(tipoPrestamoDataRepository.findById(1L)).thenReturn(Mono.just(new TipoPrestamoData(1L, "Vivienda")));

        StepVerifier.create(new TipoPrestamoRepositoryAdapter(tipoPrestamoDataRepository).buscarPorId(1L))
                .assertNext(tipo -> assertEquals("Vivienda", tipo.getNombre()))
                .verifyComplete();
    }

    @Test
    void tipoDePrestamoInexistenteDevuelveVacio() {
        when(tipoPrestamoDataRepository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(new TipoPrestamoRepositoryAdapter(tipoPrestamoDataRepository).buscarPorId(99L))
                .verifyComplete();
    }

    @Test
    void buscaEstadoPorNombre() {
        when(estadoDataRepository.findByNombre("Pendiente de revisión"))
                .thenReturn(Mono.just(new EstadoData(1L, "Pendiente de revisión")));

        StepVerifier.create(new EstadoRepositoryAdapter(estadoDataRepository).buscarPorNombre("Pendiente de revisión"))
                .assertNext(estado -> assertEquals(1L, estado.getId()))
                .verifyComplete();
    }
}
