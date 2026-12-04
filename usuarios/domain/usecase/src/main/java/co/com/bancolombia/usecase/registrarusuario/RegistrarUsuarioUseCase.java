package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Caso de uso HU1: registrar un usuario en CrediYa.
 *
 * <p>Valida los datos, verifica que el correo no esté registrado y guarda el usuario.</p>
 */
@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final Pattern FORMATO_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UsuarioRepository usuarioRepository;

    /**
     * @throws DatosInvalidosException     si algún campo no cumple las reglas.
     * @throws CorreoYaRegistradoException si el correo ya existe.
     */
    public Usuario registrar(Usuario usuario) {
        // El correo se guarda en minúsculas para que "Ana@x.com" y "ana@x.com" cuenten como el mismo.
        String correo = usuario.getCorreoElectronico() == null ? null
                : usuario.getCorreoElectronico().trim().toLowerCase(Locale.ROOT);
        Usuario nuevo = usuario.toBuilder().correoElectronico(correo).build();

        validar(nuevo);

        if (usuarioRepository.existePorCorreoElectronico(correo)) {
            throw new CorreoYaRegistradoException();
        }
        return usuarioRepository.guardar(nuevo);
    }

    /** Acumula todos los errores para devolverlos juntos al cliente. */
    private void validar(Usuario usuario) {
        List<String> errores = new ArrayList<>();

        if (estaVacio(usuario.getNombres())) {
            errores.add("El campo nombres es obligatorio");
        }
        if (estaVacio(usuario.getApellidos())) {
            errores.add("El campo apellidos es obligatorio");
        }
        if (estaVacio(usuario.getCorreoElectronico())) {
            errores.add("El campo correo_electronico es obligatorio");
        } else if (!FORMATO_CORREO.matcher(usuario.getCorreoElectronico()).matches()) {
            errores.add("El campo correo_electronico no tiene un formato válido");
        }
        BigDecimal salario = usuario.getSalarioBase();
        if (salario == null) {
            errores.add("El campo salario_base es obligatorio");
        } else if (salario.signum() < 0 || salario.compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("El campo salario_base debe estar entre 0 y 15000000");
        }

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
