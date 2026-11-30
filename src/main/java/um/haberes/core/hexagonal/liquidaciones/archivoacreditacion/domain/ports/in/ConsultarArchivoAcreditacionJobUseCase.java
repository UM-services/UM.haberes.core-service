package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.RechazoAcreditacion;

public interface ConsultarArchivoAcreditacionJobUseCase {

    Optional<ArchivoAcreditacionJob> findById(String jobId);

    List<ArchivoAcreditacionJob> findAllByPeriodo(Integer anho, Integer mes, BancoArchivoAcreditacion banco);

    ContenidoArchivoAcreditacion contenido(String jobId);

    boolean contenidoDisponible(String jobId);

    List<RechazoAcreditacion> rechazos(String jobId);

    boolean existeActivo(Integer anho, Integer mes);
}
