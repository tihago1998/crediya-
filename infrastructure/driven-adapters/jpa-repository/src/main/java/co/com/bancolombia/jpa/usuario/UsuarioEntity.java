package co.com.bancolombia.jpa.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad JPA que mapea la tabla {@code usuarios} en PostgreSQL.
 *
 * <p>Es la representación de persistencia del {@link co.com.bancolombia.model.usuario.Usuario}
 * de dominio; la conversión entre ambos la hace {@link UsuarioMapper}. La restricción única
 * {@link #UK_CORREO} garantiza a nivel de base de datos que no haya correos repetidos, incluso
 * si dos registros llegan al mismo tiempo.</p>
 */
@Entity
@Table(name = "usuarios",
        uniqueConstraints = @UniqueConstraint(name = UsuarioEntity.UK_CORREO, columnNames = "correo_electronico"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioEntity {

    /**
     * Nombre de la restricción UNIQUE sobre {@code correo_electronico}. Se usa en
     * {@link UsuarioRepositoryAdapter} para reconocer la violación y convertirla en
     * {@code CorreoYaRegistradoException}.
     */
    public static final String UK_CORREO = "uk_usuarios_correo_electronico";

    /** Clave primaria autoincremental (IDENTITY). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "correo_electronico", nullable = false, length = 150)
    private String correoElectronico;

    /** Valor monetario con 12 dígitos en total y 2 decimales. */
    @Column(name = "salario_base", nullable = false, precision = 12, scale = 2)
    private BigDecimal salarioBase;
}
