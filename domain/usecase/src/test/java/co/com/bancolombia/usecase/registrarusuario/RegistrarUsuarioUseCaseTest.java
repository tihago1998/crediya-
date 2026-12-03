package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de {@link RegistrarUsuarioUseCase}.
 *
 * <p>El repositorio se simula con Mockito, así que solo se prueba la lógica de negocio
 * (normalización, validaciones y verificación de correo duplicado), sin base de datos.</p>
 */
@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private RegistrarUsuarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarUsuarioUseCase(usuarioRepository);
    }

    /** Usuario que cumple todas las reglas; cada prueba modifica solo el campo que le interesa. */
    private static Usuario.UsuarioBuilder usuarioValido() {
        return Usuario.builder()
                .nombres("Ana")
                .apellidos("Gómez")
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .direccion("Calle 1 # 2-3")
                .telefono("3001234567")
                .correoElectronico("ana@correo.com")
                .salarioBase(new BigDecimal("2500000"));
    }

    /** Caso feliz: guarda el usuario con el correo en minúsculas y sin espacios. */
    @Test
    void registraUsuarioValidoYNormalizaCorreo() {
        when(usuarioRepository.existePorCorreoElectronico("ana@correo.com")).thenReturn(false);
        when(usuarioRepository.guardar(any())).thenAnswer(inv ->
                inv.<Usuario>getArgument(0).toBuilder().id(1L).build());

        Usuario resultado = useCase.registrar(usuarioValido()
                .correoElectronico("  ANA@Correo.com ")
                .build());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(captor.capture());
        assertEquals("ana@correo.com", captor.getValue().getCorreoElectronico());
        assertEquals(1L, resultado.getId());
    }

    /** Los límites del rango de salario (0 y 15.000.000) son válidos: el rango es inclusivo. */
    @Test
    void aceptaSalarioEnLosLimites() {
        when(usuarioRepository.existePorCorreoElectronico(any())).thenReturn(false);
        when(usuarioRepository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.registrar(usuarioValido().salarioBase(BigDecimal.ZERO).build());
        useCase.registrar(usuarioValido().salarioBase(new BigDecimal("15000000")).build());

        verify(usuarioRepository, org.mockito.Mockito.times(2)).guardar(any());
    }

    /** Si el correo ya existe se lanza {@link CorreoYaRegistradoException} y no se intenta guardar. */
    @Test
    void rechazaCorreoYaRegistrado() {
        when(usuarioRepository.existePorCorreoElectronico("ana@correo.com")).thenReturn(true);

        Usuario usuario = usuarioValido().build();
        assertThrows(CorreoYaRegistradoException.class, () -> useCase.registrar(usuario));
        verify(usuarioRepository, never()).guardar(any());
    }

    /**
     * Con los obligatorios en {@code null}, vacíos o solo espacios, se reportan los 4 errores
     * a la vez (no se detiene en el primero).
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaCamposObligatoriosVacios(String valor) {
        Usuario usuario = usuarioValido()
                .nombres(valor).apellidos(valor).correoElectronico(valor).salarioBase(null)
                .build();

        DatosInvalidosException e = assertThrows(DatosInvalidosException.class, () -> useCase.registrar(usuario));

        assertEquals(4, e.getErrores().size());
        assertTrue(e.getErrores().contains("El campo nombres es obligatorio"));
        assertTrue(e.getErrores().contains("El campo apellidos es obligatorio"));
        assertTrue(e.getErrores().contains("El campo correo_electronico es obligatorio"));
        assertTrue(e.getErrores().contains("El campo salario_base es obligatorio"));
        verify(usuarioRepository, never()).guardar(any());
    }

    /** Correos sin @, sin dominio, sin usuario o con espacios se rechazan por formato. */
    @ParameterizedTest
    @ValueSource(strings = {"ana","ana@", "ana@correo", "@correo.com", "ana correo@x.com"})
    void rechazaCorreoConFormatoInvalido(String correo) {
        Usuario usuario = usuarioValido().correoElectronico(correo).build();

        DatosInvalidosException e = assertThrows(DatosInvalidosException.class, () -> useCase.registrar(usuario));

        assertEquals(java.util.List.of("El campo correo_electronico no tiene un formato válido"), e.getErrores());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "15000000.01", "99999999"})
    void rechazaSalarioFueraDeRango(String salario) {
        Usuario usuario = usuarioValido().salarioBase(new BigDecimal(salario)).build();

        DatosInvalidosException e = assertThrows(DatosInvalidosException.class, () -> useCase.registrar(usuario));

        assertEquals(java.util.List.of("El campo salario_base debe estar entre 0 y 15000000"), e.getErrores());
    }
}
