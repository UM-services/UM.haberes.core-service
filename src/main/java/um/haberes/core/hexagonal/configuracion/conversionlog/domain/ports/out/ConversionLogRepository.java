package um.haberes.core.hexagonal.configuracion.conversionlog.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.model.ConversionLog;

public interface ConversionLogRepository {
    List<ConversionLog> findAll();
    ConversionLog save(ConversionLog conversionLog);
}
