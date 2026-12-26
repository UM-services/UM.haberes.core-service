package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoClasePeriodo {
    private Long cargoClasePeriodoId;
    private Long legajoId;
    private Long cargoClaseId;
    private Integer dependenciaId;
    private Integer facultadId;
    private Integer geograficaId;
    private Long periodoDesde;
    private Long periodoHasta;
    @Builder.Default
    private int horas = 0;
    @Builder.Default
    private BigDecimal valorHora = BigDecimal.ZERO;
    @Builder.Default
    private Byte aplicaAdicional = 0;
    private String descripcion;
    private PersonaCargoClase persona;
    private CargoClase cargoClase;
    private DependenciaCargoClase dependencia;
    private FacultadCargoClase facultad;
    private GeograficaCargoClase geografica;
    private LocalDateTime created;
    private LocalDateTime updated;
}
