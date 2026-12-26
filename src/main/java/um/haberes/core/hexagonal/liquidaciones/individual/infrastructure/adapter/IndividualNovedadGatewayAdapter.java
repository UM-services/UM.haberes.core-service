package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GestionarNovedadViewsUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;

@Component
@RequiredArgsConstructor
public class IndividualNovedadGatewayAdapter implements NovedadGateway {

    private final GetNovedadViewsUseCase getNovedadViewsUseCase;
    private final GestionarNovedadViewsUseCase gestionarNovedadViewsUseCase;

    @Override
    public List<NovedadView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getNovedadViewsUseCase.porLegajo(legajoId, anho, mes).stream()
                .map(v -> new NovedadView(v.novedadId(), v.codigoId(), v.codigoNombre(), v.importe(),
                        v.value(), v.observaciones(), v.dependenciaId()))
                .toList();
    }

    @Override
    public Optional<NovedadView> porClaveSinDependencia(Long legajoId, Integer anho, Integer mes,
                                                        Integer codigoId) {
        return getNovedadViewsUseCase.porClaveSinDependencia(legajoId, anho, mes, codigoId)
                .map(v -> new NovedadView(v.novedadId(), v.codigoId(), v.codigoNombre(), v.importe(),
                        v.value(), v.observaciones(), v.dependenciaId()));
    }

    @Override
    public NovedadView crear(Long legajoId, Integer anho, Integer mes, Integer codigoId, BigDecimal importe,
                             String value, String observaciones) {
        var v = gestionarNovedadViewsUseCase.crear(legajoId, anho, mes, codigoId, importe, value,
                observaciones);
        return v == null ? null : new NovedadView(v.novedadId(), v.codigoId(), v.codigoNombre(),
                v.importe(), v.value(), v.observaciones(), v.dependenciaId());
    }

    @Override
    public NovedadView actualizar(Long novedadId, BigDecimal importe, String value, String observaciones) {
        var v = gestionarNovedadViewsUseCase.actualizar(novedadId, importe, value, observaciones);
        return v == null ? null : new NovedadView(v.novedadId(), v.codigoId(), v.codigoNombre(),
                v.importe(), v.value(), v.observaciones(), v.dependenciaId());
    }

    @Override
    public void eliminar(Long novedadId) {
        gestionarNovedadViewsUseCase.eliminar(novedadId);
    }
}
