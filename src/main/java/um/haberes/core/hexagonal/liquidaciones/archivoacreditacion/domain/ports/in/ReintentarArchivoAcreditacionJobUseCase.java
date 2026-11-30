package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;

public interface ReintentarArchivoAcreditacionJobUseCase {

    ArchivoAcreditacionJob reintentar(String jobId);

    void cancelar(String jobId);
}
