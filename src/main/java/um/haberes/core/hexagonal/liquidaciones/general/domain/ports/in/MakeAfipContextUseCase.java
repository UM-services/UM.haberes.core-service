package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.general.domain.model.AfipContext;

public interface MakeAfipContextUseCase {
    AfipContext makeByLegajo(
            um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion,
            um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control);

    java.util.Map<Long, AfipContext> makeByLegajos(
            java.util.List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidaciones,
            um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control);
}
