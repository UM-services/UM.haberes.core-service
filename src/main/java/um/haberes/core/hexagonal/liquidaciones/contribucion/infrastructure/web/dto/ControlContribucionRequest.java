package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ControlContribucionRequest {

    @NotBlank
    @Size(max = 10)
    private String codigo;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    /** 1, 4, 5, 8, 9 o 10. NULL/0 = importe fijo. */
    @Min(0)
    @Max(10)
    private Integer baseAfip;

    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal tasa;

    @DecimalMin("0.0")
    private BigDecimal importeFijo;

    @NotNull
    private TipoContribucion tipo;

    @NotNull
    private RubroContribucion rubro;

    @Min(0)
    private Integer orden;

    @Min(0)
    @Max(1)
    private Byte activo;

    @Size(max = 200)
    private String observacion;
}
