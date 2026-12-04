package co.com.bancolombia.model.usuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo de dominio que representa a un usuario (solicitante) de CrediYa.
 *
 * <p>Es inmutable: todos sus campos son {@code final}. Para obtener una variante modificada se usa
 * {@code toBuilder()}. No depende de ningún framework de persistencia ni web.</p>
 */
@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Usuario {
    /** Identificador asignado por la base de datos; es {@code null} antes de persistir. */
    private final Long id;
    /** Nombres del usuario (obligatorio). */
    private final String nombres;
    /** Apellidos del usuario (obligatorio). */
    private final String apellidos;
    /** Fecha de nacimiento (opcional). */
    private final LocalDate fechaNacimiento;
    /** Dirección de residencia (opcional). */
    private final String direccion;
    /** Teléfono de contacto (opcional). */
    private final String telefono;
    /** Correo electrónico (obligatorio, único, se guarda en minúsculas). */
    private final String correoElectronico;
    /** Salario base (obligatorio, entre 0 y 15.000.000). */
    private final BigDecimal salarioBase;
}
