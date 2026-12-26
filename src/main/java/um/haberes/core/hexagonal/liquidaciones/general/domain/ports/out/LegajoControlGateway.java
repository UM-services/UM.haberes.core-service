package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LegajoControlView;

public interface LegajoControlGateway {

    List<LegajoControlView> porPeriodo(Integer anho, Integer mes);

    void desmarcarPeriodo(Integer anho, Integer mes);
}
