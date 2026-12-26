package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlView;

public interface LegajoControlUseCase {

    List<LegajoControlView> porPeriodo(Integer anho, Integer mes);

    void desmarcarPeriodo(Integer anho, Integer mes);

    List<LegajoControlSijpView> liquidadosSijp(Integer anho, Integer mes);
}
