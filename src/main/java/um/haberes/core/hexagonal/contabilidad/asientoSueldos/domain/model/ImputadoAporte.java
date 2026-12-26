package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ImputadoAporte {
    private String uniqueId = null;
    private Integer anho = null;
    private Integer mes = null;
    private BigDecimal cuentaAportes = null;
    private BigDecimal porcentajeImputado = null;
    private BigDecimal totalImputado = null;
}
