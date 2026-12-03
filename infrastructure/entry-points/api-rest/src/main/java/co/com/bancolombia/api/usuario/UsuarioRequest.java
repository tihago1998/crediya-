package co.com.bancolombia.api.usuario;

import co.com.bancolombia.model.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para {@code POST /api/v1/usuarios}.
 *
 * <p>Los nombres JSON van en snake_case. Ejemplo:</p>
 * <pre>{@code
 * {
 *   "nombres": "Ana",
 *   "apellidos": "Pérez",
 *   "fecha_nacimiento": "1990-05-20",
 *   "direccion": "Calle 10 # 20-30",
 *   "telefono": "3001234567",
 *   "correo_electronico": "ana@correo.com",
 *   "salario_base": 3500000
 * }
 * }</pre>
 *
 * <p>No incluye {@code id}: lo asigna la base de datos.</p>
 */
public record UsuarioRequest(
        @JsonProperty("nombres") String nombres,
        @JsonProperty("apellidos") String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        @JsonProperty("direccion") String direccion,
        @JsonProperty("telefono") String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase) {

    /** Convierte la solicitud en el modelo de dominio que recibe el caso de uso. */
    public Usuario toDomain() {
        return Usuario.builder()
                .nombres(nombres)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNacimiento)
                .direccion(direccion)
                .telefono(telefono)
                .correoElectronico(correoElectronico)
                .salarioBase(salarioBase)
                .build();
    }
}
