package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadUpload;

public interface NovedadUploadUseCase {
    List<NovedadUpload> findAllByPendiente(Integer anho, Integer mes, Byte pendiente);
    List<NovedadUpload> saveAll(List<NovedadUpload> novedades);
    void deleteAllByPendiente(Byte pendiente);
    List<NovedadUpload> reemplazarPendientes(List<NovedadUpload> novedades, boolean stepByStep);
    NovedadUpload add(NovedadUpload novedadUpload);
}
