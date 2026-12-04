package co.com.bancolombia.r2dbc.solicitud;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

/** Fila de la tabla {@code solicitud}. */
@Table("solicitud")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudData {
    @Id
    private Long id;
    @Column("documento_identidad")
    private String documentoIdentidad;
    private BigDecimal monto;
    private Integer plazo;
    @Column("id_tipo_prestamo")
    private Long idTipoPrestamo;
    @Column("id_estado")
    private Long idEstado;
}
