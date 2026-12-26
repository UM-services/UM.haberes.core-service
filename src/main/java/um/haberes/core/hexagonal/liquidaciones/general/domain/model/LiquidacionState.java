package um.haberes.core.hexagonal.liquidaciones.general.domain.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
public class LiquidacionState {
    private um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control;
    private um.haberes.core.hexagonal.personas.persona.domain.model.Persona persona;
    private List<BigDecimal> indices;
    private Map<Integer, um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo> codigos;
    @Builder.Default
    private Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items = new HashMap<>();
    private Map<Integer, um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad> novedades;
    private List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle> cargoClases;
    private um.haberes.core.hexagonal.etec.control_etec.domain.model.ControlEtec controlEtec;
    @Builder.Default
    private um.haberes.core.hexagonal.etec.liquidacion.domain.model.AcumuladorEtec etecAcumulado =
            new um.haberes.core.hexagonal.etec.liquidacion.domain.model.AcumuladorEtec();
    @Builder.Default
    private BigDecimal porcentajeArraigoEtec = BigDecimal.ZERO;
    @Builder.Default
    private Set<Integer> etecCategoriasSinPresentismo = new HashSet<>();

    public void copiarContexto(LiquidacionState origen) {
        this.control = origen.control;
        this.persona = origen.persona;
        this.indices = origen.indices;
        this.codigos = origen.codigos;
        this.novedades = origen.novedades;
        this.controlEtec = origen.controlEtec;
        this.etecCategoriasSinPresentismo = origen.etecCategoriasSinPresentismo;
    }
}
