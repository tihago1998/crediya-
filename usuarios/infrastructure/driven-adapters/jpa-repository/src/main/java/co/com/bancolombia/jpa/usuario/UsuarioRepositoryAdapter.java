package co.com.bancolombia.jpa.usuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida que implementa el puerto de dominio {@link UsuarioRepository} usando JPA.
 *
 * <p>Traduce entre dominio y entidad con {@link UsuarioMapper} y delega en
 * {@link UsuarioDataRepository}. También convierte errores técnicos de la base de datos en
 * excepciones de negocio.</p>
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final UsuarioDataRepository repository;

    /**
     * Guarda el usuario y fuerza el {@code flush} para que cualquier violación de restricciones
     * ocurra aquí y no al final de la transacción.
     *
     * <p>Si dos solicitudes con el mismo correo pasan a la vez la validación previa del caso de uso,
     * la restricción UNIQUE {@link UsuarioEntity#UK_CORREO} rechaza la segunda; ese error se
     * convierte en {@link CorreoYaRegistradoException} (409). Cualquier otra violación de
     * integridad se relanza tal cual.</p>
     */
    @Override
    @Transactional
    public Usuario guardar(Usuario usuario) {
        log.debug("Persistiendo usuario en base de datos");
        try {
            UsuarioEntity guardado = repository.saveAndFlush(UsuarioMapper.toEntity(usuario));
            log.debug("Usuario persistido con id {}", guardado.getId());
            return UsuarioMapper.toDomain(guardado);
        } catch (DataIntegrityViolationException e) {
            // Respaldo ante registros concurrentes con el mismo correo (restricción UNIQUE).
            String causa = String.valueOf(e.getMostSpecificCause().getMessage());
            if (causa.toLowerCase().contains(UsuarioEntity.UK_CORREO)) {
                log.warn("Registro concurrente detectado: el correo electrónico ya existe");
                throw new CorreoYaRegistradoException();
            }
            throw e;
        }
    }

    /** Consulta de solo lectura que verifica si el correo ya está registrado. */
    @Override
    @Transactional(readOnly = true)
    public boolean existePorCorreoElectronico(String correoElectronico) {
        return repository.existsByCorreoElectronico(correoElectronico);
    }
}
