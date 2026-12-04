package co.com.bancolombia.model.exceptions;

/** El tipo de préstamo enviado no está entre los tipos registrados. */
public class TipoPrestamoNoExisteException extends NegocioException {

    public TipoPrestamoNoExisteException() {
        super("El tipo de préstamo seleccionado no existe");
    }
}
