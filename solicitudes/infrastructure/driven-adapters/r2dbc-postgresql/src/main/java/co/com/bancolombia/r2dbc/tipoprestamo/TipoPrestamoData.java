package co.com.bancolombia.r2dbc.tipoprestamo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** Fila de la tabla {@code tipo_prestamo}. */
@Table("tipo_prestamo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoPrestamoData {
    @Id
    private Long id;
    private String nombre;
}
