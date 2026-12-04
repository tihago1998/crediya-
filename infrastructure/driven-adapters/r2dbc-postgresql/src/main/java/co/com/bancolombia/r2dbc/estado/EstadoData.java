package co.com.bancolombia.r2dbc.estado;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** Fila de la tabla {@code estados}. */
@Table("estados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoData {
    @Id
    private Long id;
    private String nombre;
}
