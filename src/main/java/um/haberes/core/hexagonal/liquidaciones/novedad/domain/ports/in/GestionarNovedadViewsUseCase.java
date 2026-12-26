package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in;

import java.math.BigDecimal;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadView;

public interface GestionarNovedadViewsUseCase {
    NovedadView crear(Long legajoId, Integer anho, Integer mes, Integer codigoId, BigDecimal importe,
                      String value, String observaciones);

    NovedadView actualizar(Long novedadId, BigDecimal importe, String value, String observaciones);

    void eliminar(Long novedadId);
}
