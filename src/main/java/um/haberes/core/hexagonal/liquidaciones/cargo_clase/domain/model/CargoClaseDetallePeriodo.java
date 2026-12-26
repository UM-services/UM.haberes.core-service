package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoClaseDetallePeriodo {
    private Long cargoClaseDetalleId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private Long cargoClaseId;
    private Integer dependenciaId;
    private Integer facultadId;
    private Integer geograficaId;
    private Integer horas;
    private BigDecimal valorHora;
    private Long cargoClasePeriodoId;
    private Byte liquidado;
    private Long periodo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
