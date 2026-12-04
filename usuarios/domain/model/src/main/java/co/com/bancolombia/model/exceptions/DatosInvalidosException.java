package co.com.bancolombia.model.exceptions;

import java.util.List;

/**
 * Se lanza cuando los datos de un usuario no cumplen las validaciones de negocio
 * (campos obligatorios vacíos, correo con formato inválido, salario fuera de rango, etc.).
 *
 * <p>Acumula <b>todos</b> los errores encontrados, no solo el primero, para que el cliente pueda
 * corregirlos de una vez. La API la traduce a un <b>400 Bad Request</b> con código
 * {@code DATOS_INVALIDOS}.</p>
 */
public class DatosInvalidosException extends NegocioException {

    private final List<String> errores;

    /**
     * @param errores lista de mensajes de validación; se guarda una copia inmutable.
     */
    public DatosInvalidosException(List<String> errores) {
        super("Los datos del usuario no son válidos");
        this.errores = List.copyOf(errores);
    }

    /**
     * @return lista inmutable con el detalle de cada validación que falló.
     */
    public List<String> getErrores() {
        return errores;
    }
}
