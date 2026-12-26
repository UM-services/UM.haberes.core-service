package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ActividadPeriodoView;

public interface ActividadGateway {

    List<ActividadPeriodoView> porPeriodo(Integer anho, Integer mes);
}
