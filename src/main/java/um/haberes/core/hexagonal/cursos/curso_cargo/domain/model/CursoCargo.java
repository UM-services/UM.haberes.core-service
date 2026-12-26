package um.haberes.core.hexagonal.cursos.curso_cargo.domain.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoCargo {

    private Long cursoCargoId;

    private Long cursoId;

    private int anho;

    private int mes;

    private Integer cargoTipoId;

    private Long legajoId;

    @Builder.Default
    private BigDecimal horasSemanales = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal horasTotales = BigDecimal.ZERO;

    private Integer designacionTipoId;

    private Integer categoriaId;

    @Builder.Default
    private Byte desarraigo = 0;

    private Long cursoCargoNovedadId;

    private CursoResumen curso;

    private CargoTipoResumen cargoTipo;

    private PersonaResumen persona;

    private DesignacionTipoResumen designacionTipo;

    private CategoriaResumen categoria;
}
