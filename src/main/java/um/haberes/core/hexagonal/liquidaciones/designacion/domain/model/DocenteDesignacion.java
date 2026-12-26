package um.haberes.core.hexagonal.liquidaciones.designacion.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DocenteDesignacion {
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer facultadId = null;
    private Integer geograficaId = null;
    private String espacio = null;
    private BigDecimal horasSemanales = null;
    private String cargo = null;
    private String designacion = null;
    private BigDecimal horasDesignacion = null;
    private Byte anual = null;
    private Byte semestre1 = null;
    private Byte semestre2 = null;
}
