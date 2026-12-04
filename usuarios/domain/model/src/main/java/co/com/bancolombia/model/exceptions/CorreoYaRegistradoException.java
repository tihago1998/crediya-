package co.com.bancolombia.model.exceptions;

/**
 * Se lanza cuando se intenta registrar un usuario con un correo electrónico que ya existe.
 *
 * <p>La API la traduce a un <b>409 Conflict</b> con código {@code CORREO_YA_REGISTRADO}.</p>
 */
public class CorreoYaRegistradoException extends NegocioException {

    public CorreoYaRegistradoException() {
        super("El correo electrónico ya se encuentra registrado");
    }
}
