package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadUpload;

public interface NovedadUploadRepository {
    List<NovedadUpload> findAllByAnhoAndMesAndPendiente(Integer anho, Integer mes, Byte pendiente);
    NovedadUpload save(NovedadUpload novedadUpload);
    List<NovedadUpload> saveAll(List<NovedadUpload> novedades);
    void deleteAllByPendiente(Byte pendiente);
}
