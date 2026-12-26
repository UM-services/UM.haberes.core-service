package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.LegajoContabilidadAsiento;

public interface LegajoContabilidadAsientoGateway {

    List<LegajoContabilidadAsiento> diferenciasPorPeriodo(Integer anho, Integer mes);

    void eliminar(Long legajoContabilidadId);
}
