package co.com.bancolombia.jpa.usuario;

import co.com.bancolombia.model.usuario.Usuario;

/**
 * Convierte entre el modelo de dominio {@link Usuario} y la entidad JPA {@link UsuarioEntity}.
 *
 * <p>Mantiene al dominio libre de anotaciones de persistencia. Es de uso interno del paquete.</p>
 */
final class UsuarioMapper {

    private UsuarioMapper() {
    }

    /** Dominio → entidad, para persistir. */
    static UsuarioEntity toEntity(Usuario usuario) {
        return UsuarioEntity.builder()
                .id(usuario.getId())
                .nombres(usuario.getNombres())
                .apellidos(usuario.getApellidos())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .direccion(usuario.getDireccion())
                .telefono(usuario.getTelefono())
                .correoElectronico(usuario.getCorreoElectronico())
                .salarioBase(usuario.getSalarioBase())
                .build();
    }

    /** Entidad → dominio, para devolver lo guardado al caso de uso. */
    static Usuario toDomain(UsuarioEntity entity) {
        return Usuario.builder()
                .id(entity.getId())
                .nombres(entity.getNombres())
                .apellidos(entity.getApellidos())
                .fechaNacimiento(entity.getFechaNacimiento())
                .direccion(entity.getDireccion())
                .telefono(entity.getTelefono())
                .correoElectronico(entity.getCorreoElectronico())
                .salarioBase(entity.getSalarioBase())
                .build();
    }
}
