package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.EmpresaReciboView;

public interface EmpresaReciboGateway {

    Optional<EmpresaReciboView> findActual();
}
