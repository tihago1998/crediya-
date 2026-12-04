package co.com.bancolombia.model.exceptions;

import java.util.List;

/** Uno o más campos no cumplen las validaciones. Lleva todos los errores juntos. */
public class DatosInvalidosException extends NegocioException {

    private final List<String> errores;

    public DatosInvalidosException(List<String> errores) {
        super("Los datos de la solicitud no son válidos");
        this.errores = List.copyOf(errores);
    }

    public List<String> getErrores() {
        return errores;
    }
}
