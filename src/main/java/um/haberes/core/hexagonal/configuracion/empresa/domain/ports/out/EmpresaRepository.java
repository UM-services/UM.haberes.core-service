package um.haberes.core.hexagonal.configuracion.empresa.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;

public interface EmpresaRepository {

    Optional<Empresa> findActual();

    Optional<Empresa> findById(Long empresaId);

    Optional<Empresa> findByCuit(String cuit);

    Empresa save(Empresa empresa);
}
