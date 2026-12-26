package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionArchivoView;

public interface AcreditacionArchivoGateway {

    Optional<AcreditacionArchivoView> porPeriodo(Integer anho, Integer mes);

    void actualizar(AcreditacionArchivoView acreditacion);

    void crear(AcreditacionArchivoView acreditacion);
}
