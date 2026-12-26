package um.haberes.core.hexagonal.etec.hora_escala.domain.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos de un curso/cargo necesarios para agrupar horas ETEC por legajo y sede.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoHorasEtec {

    private Long legajoId;

    private Integer facultadId;

    private Integer geograficaId;

    private Long cursoId;

    private BigDecimal horasSemanales;
}
