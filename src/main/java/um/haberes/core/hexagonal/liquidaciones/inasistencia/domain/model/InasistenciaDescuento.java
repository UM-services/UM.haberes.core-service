package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InasistenciaDescuento {
    private Long inasistenciaDescuentoId;
    private Integer facultadId;
    private Integer geograficaId;
    private int desde;
    private int hasta;
    private int porcentaje;
    private LocalDateTime created;
    private LocalDateTime updated;
}
