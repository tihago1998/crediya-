package co.com.bancolombia.jpa.usuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de {@link UsuarioRepositoryAdapter}, con el repositorio Spring Data simulado.
 *
 * <p>Comprueban el mapeo dominio ↔ entidad y la traducción de errores de la base de datos.</p>
 */
@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryAdapterTest {

    @Mock
    private UsuarioDataRepository repository;

    private UsuarioRepositoryAdapter adapter;

    private final Usuario usuario = Usuario.builder()
            .nombres("Ana")
            .apellidos("Gómez")
            .fechaNacimiento(LocalDate.of(1990, 5, 20))
            .direccion("Calle 1")
            .telefono("3001234567")
            .correoElectronico("ana@correo.com")
            .salarioBase(new BigDecimal("2500000"))
            .build();

    @BeforeEach
    void setUp() {
        adapter = new UsuarioRepositoryAdapter(repository);
    }

    /** Al guardar se devuelve el id generado y ningún campo se pierde en el mapeo de ida y vuelta. */
    @Test
    void guardaYMapeaTodosLosCampos() {
        when(repository.saveAndFlush(any())).thenAnswer(inv -> {
            UsuarioEntity entity = inv.getArgument(0);
            entity.setId(10L);
            return entity;
        });

        Usuario guardado = adapter.guardar(usuario);

        assertEquals(10L, guardado.getId());
        assertEquals("Ana", guardado.getNombres());
        assertEquals("Gómez", guardado.getApellidos());
        assertEquals(LocalDate.of(1990, 5, 20), guardado.getFechaNacimiento());
        assertEquals("Calle 1", guardado.getDireccion());
        assertEquals("3001234567", guardado.getTelefono());
        assertEquals("ana@correo.com", guardado.getCorreoElectronico());
        assertEquals(new BigDecimal("2500000"), guardado.getSalarioBase());
    }

    /**
     * Simula un registro concurrente: la restricción UNIQUE del correo falla y el adaptador
     * la convierte en {@link CorreoYaRegistradoException}.
     */
    @Test
    void traduceViolacionDeCorreoUnicoAExcepcionDeNegocio() {
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("dup",
                new SQLException("duplicate key value violates unique constraint \"uk_usuarios_correo_electronico\"")));

        assertThrows(CorreoYaRegistradoException.class, () -> adapter.guardar(usuario));
    }

    /** Otras violaciones de integridad (no del correo) se relanzan sin modificar. */
    @Test
    void propagaOtrasViolacionesDeIntegridad() {
        DataIntegrityViolationException otra = new DataIntegrityViolationException("otra",
                new SQLException("null value in column \"nombres\""));
        when(repository.saveAndFlush(any())).thenThrow(otra);

        assertSame(otra, assertThrows(DataIntegrityViolationException.class, () -> adapter.guardar(usuario)));
    }

    /** La consulta de existencia por correo se delega al repositorio Spring Data. */
    @Test
    void consultaExistenciaPorCorreo() {
        when(repository.existsByCorreoElectronico("ana@correo.com")).thenReturn(true);

        assertTrue(adapter.existePorCorreoElectronico("ana@correo.com"));
    }
}
