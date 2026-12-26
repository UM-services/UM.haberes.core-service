package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LegajoContabilidadAsiento;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.LegajoContabilidadAsientoGateway;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.DeleteLegajoContabilidadUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.FindLegajoContabilidadesDiferenciaByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class LegajoContabilidadAsientoGatewayAdapter implements LegajoContabilidadAsientoGateway {

    private final FindLegajoContabilidadesDiferenciaByPeriodoUseCase findLegajoContabilidadesDiferenciaByPeriodoUseCase;
    private final DeleteLegajoContabilidadUseCase deleteLegajoContabilidadUseCase;

    @Override
    public List<LegajoContabilidadAsiento> diferenciasPorPeriodo(Integer anho, Integer mes) {
        return findLegajoContabilidadesDiferenciaByPeriodoUseCase
                .findLegajoContabilidadesDiferenciaByPeriodo(anho, mes).stream()
                .map(legajo -> new LegajoContabilidadAsiento(legajo.getLegajoContabilidadId(),
                        legajo.getLegajoId(), legajo.getAnho(), legajo.getMes(), legajo.getDiferencia(),
                        legajo.getRemunerativo(), legajo.getNoRemunerativo()))
                .toList();
    }

    @Override
    public void eliminar(Long legajoContabilidadId) {
        deleteLegajoContabilidadUseCase.deleteLegajoContabilidad(legajoContabilidadId);
    }
}
