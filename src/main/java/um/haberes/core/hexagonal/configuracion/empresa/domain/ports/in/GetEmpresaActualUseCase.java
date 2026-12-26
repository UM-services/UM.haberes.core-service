package um.haberes.core.hexagonal.configuracion.empresa.domain.ports.in;

import java.util.Optional;

import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;

public interface GetEmpresaActualUseCase {

    Optional<Empresa> findActual();
}
