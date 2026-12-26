package um.haberes.core.hexagonal.configuracion.conversionlog.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.model.ConversionLog;

public interface ConversionLogUseCase {
    List<ConversionLog> findAll();
    ConversionLog add(ConversionLog conversionLog);
}
