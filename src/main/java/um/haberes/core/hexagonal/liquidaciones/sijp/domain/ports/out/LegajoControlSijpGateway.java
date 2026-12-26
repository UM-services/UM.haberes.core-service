package um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.LegajoControlSijpView;

public interface LegajoControlSijpGateway {

    List<LegajoControlSijpView> liquidadosSijp(Integer anho, Integer mes);
}
