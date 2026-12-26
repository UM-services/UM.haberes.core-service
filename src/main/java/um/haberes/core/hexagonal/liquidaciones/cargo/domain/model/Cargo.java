package um.haberes.core.hexagonal.liquidaciones.cargo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.haberes.core.util.Jsonifyable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cargo implements Jsonifyable {

    private Long cargoId;

    private Long legajoId;

    private OffsetDateTime fechaAlta;

    private OffsetDateTime fechaBaja;

    private Integer dependenciaId;

    private Integer categoriaId;

    @Builder.Default
    private int jornada = 0;

    @Builder.Default
    private int presentismo = 0;

    @Builder.Default
    private BigDecimal horasJornada = BigDecimal.ZERO;

    private PersonaResumen persona;

    private DependenciaResumen dependencia;

    private CategoriaResumen categoria;

}
