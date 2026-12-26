package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LegajoInasistencia {
    private Long legajoInasistenciaId;
    private Long legajoId;
    private int anho;
    private int mes;
    private Integer facultadId;
    private Integer geograficaId;
    private int cantidadInasistencias;
    private LocalDateTime created;
    private LocalDateTime updated;
}
