package co.com.bancolombia.model.exceptions;

/**
 * Excepción base para todas las violaciones de reglas de negocio del dominio.
 *
 * <p>Es una excepción no verificada ({@link RuntimeException}) para que los casos de uso puedan
 * lanzarla sin obligar a declararla. La capa de entrada (API REST) captura sus subclases y las
 * traduce al código HTTP correspondiente.</p>
 */
public abstract class NegocioException extends RuntimeException {

    /**
     * @param mensaje descripción legible del error, que se devuelve al cliente.
     */
    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
