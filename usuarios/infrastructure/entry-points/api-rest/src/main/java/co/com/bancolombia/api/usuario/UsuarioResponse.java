package co.com.bancolombia.api.usuario;

import co.com.bancolombia.model.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida que devuelve la API con los datos del usuario registrado.
 *
 * <p>Tiene los mismos campos que {@link UsuarioRequest} más el {@code id} generado, en snake_case.
 * Separarlo del modelo de dominio permite cambiar el contrato de la API sin afectar al dominio.</p>
 */
public record UsuarioResponse(
        @JsonProperty("id") Long id,
        @JsonProperty("nombres") String nombres,
        @JsonProperty("apellidos") String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        @JsonProperty("direccion") String direccion,
        @JsonProperty("telefono") String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase) {

    /** Construye la respuesta a partir del usuario de dominio ya persistido. */
    public static UsuarioResponse fromDomain(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getFechaNacimiento(),
                usuario.getDireccion(),
                usuario.getTelefono(),
                usuario.getCorreoElectronico(),
                usuario.getSalarioBase());
    }
}
