package co.com.bancolombia.model.usuario.gateways;

import co.com.bancolombia.model.usuario.Usuario;

/**
 * Puerto (gateway) de salida para la persistencia de usuarios.
 *
 * <p>El dominio define este contrato y la infraestructura lo implementa
 * (ver {@code UsuarioRepositoryAdapter} en el módulo jpa-repository). Así el caso de uso no
 * conoce JPA ni la base de datos concreta.</p>
 */
public interface UsuarioRepository {

    /**
     * Persiste un usuario nuevo.
     *
     * @param usuario usuario a guardar (sin id).
     * @return el usuario guardado, con el {@code id} generado.
     * @throws co.com.bancolombia.model.exceptions.CorreoYaRegistradoException si la base de datos
     *         rechaza el registro por correo duplicado (por ejemplo, en registros concurrentes).
     */
    Usuario guardar(Usuario usuario);

    /**
     * Indica si ya existe un usuario con el correo dado.
     *
     * @param correoElectronico correo ya normalizado (sin espacios y en minúsculas).
     * @return {@code true} si el correo ya está registrado.
     */
    boolean existePorCorreoElectronico(String correoElectronico);
}
