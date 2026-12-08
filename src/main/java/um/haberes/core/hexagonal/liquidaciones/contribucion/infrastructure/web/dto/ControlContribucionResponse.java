package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlContribucionResponse {

    private Long controlContribucionId;
    private Integer anho;
    private Integer mes;
    private String codigo;
    private String nombre;
    private Integer baseAfip;
    private BigDecimal tasa;
    private BigDecimal importeFijo;
    private TipoContribucion tipo;
    private RubroContribucion rubro;
    private Integer orden;
    private Byte activo;
    private String observacion;
    private LocalDateTime created;
    private LocalDateTime updated;
}
