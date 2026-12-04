package co.com.bancolombia.jpa.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la tabla {@code usuarios}.
 *
 * <p>Spring genera la implementación en tiempo de ejecución. Solo lo usa
 * {@link UsuarioRepositoryAdapter}; el dominio nunca lo ve directamente.</p>
 */
public interface UsuarioDataRepository extends JpaRepository<UsuarioEntity, Long> {

    /**
     * Consulta derivada del nombre del método: {@code SELECT ... WHERE correo_electronico = ?}.
     *
     * @return {@code true} si existe al menos un usuario con ese correo.
     */
    boolean existsByCorreoElectronico(String correoElectronico);
}
