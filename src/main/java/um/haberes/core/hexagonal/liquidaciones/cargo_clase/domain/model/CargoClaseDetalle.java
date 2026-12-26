package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoClaseDetalle {
    private Long cargoClaseDetalleId;
    private Long legajoId;
    @Builder.Default
    private Integer anho = 0;
    @Builder.Default
    private Integer mes = 0;
    private Long cargoClaseId;
    private Integer dependenciaId;
    private Integer facultadId;
    private Integer geograficaId;
    @Builder.Default
    private int horas = 0;
    @Builder.Default
    private BigDecimal valorHora = BigDecimal.ZERO;
    @Builder.Default
    private Byte aplicaAdicional = 0;
    private Long cargoClasePeriodoId;
    @Builder.Default
    private Byte liquidado = 0;
    private PersonaCargoClase persona;
    private CargoClase cargoClase;
    private DependenciaCargoClase dependencia;
    private FacultadCargoClase facultad;
    private GeograficaCargoClase geografica;
    private CargoClasePeriodo cargoClasePeriodo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
