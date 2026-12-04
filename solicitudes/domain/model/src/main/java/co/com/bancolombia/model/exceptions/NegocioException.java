package co.com.bancolombia.model.exceptions;

/** Base de los errores de reglas de negocio. La API los traduce a un código HTTP 4xx. */
public abstract class NegocioException extends RuntimeException {

    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
