package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.NovedadException;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadFiscalView;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GestionarNovedadViewsUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadExisteRepository;

@Service
@RequiredArgsConstructor
public class NovedadViewsService implements GetNovedadViewsUseCase, GestionarNovedadViewsUseCase {
    private final NovedadService novedadService;
    private final NovedadExisteRepository novedadExisteRepository;

    @Override
    public List<NovedadView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return novedadService.findAllByLegajo(legajoId, anho, mes).stream().map(this::toView).toList();
    }

    @Override
    public Set<Long> legajosConNovedades(Integer anho, Integer mes) {
        return novedadExisteRepository.findAllByPeriodo(anho, mes).stream()
                .map(novedadExiste -> novedadExiste.getLegajoId()).collect(Collectors.toSet());
    }

    @Override
    public Optional<NovedadView> porClaveSinDependencia(Long legajoId, Integer anho, Integer mes, Integer codigoId) {
        try {
            return Optional.of(toView(novedadService.findByUniqueWithoutDependencia(legajoId, anho, mes, codigoId)));
        } catch (NovedadException e) {
            return Optional.empty();
        }
    }

    @Override
    public NovedadView crear(Long legajoId, Integer anho, Integer mes, Integer codigoId, BigDecimal importe,
                             String value, String observaciones) {
        Novedad novedad = Novedad.builder().legajoId(legajoId).anho(anho).mes(mes).codigoId(codigoId)
                .importe(importe).value(value).observaciones(observaciones).importado((byte) 0).build();
        return toView(recargar(novedadService.add(novedad)));
    }

    @Override
    public NovedadView actualizar(Long novedadId, BigDecimal importe, String value, String observaciones) {
        Novedad existing = novedadService.findByNovedadId(novedadId);
        Novedad novedad = Novedad.builder().novedadId(novedadId).legajoId(existing.getLegajoId())
                .anho(existing.getAnho()).mes(existing.getMes()).codigoId(existing.getCodigoId())
                .dependenciaId(existing.getDependenciaId()).importe(importe).value(value)
                .observaciones(observaciones).importado(existing.getImportado())
                .novedadUploadId(existing.getNovedadUploadId()).build();
        return toView(recargar(novedadService.update(novedad, novedadId)));
    }

    @Override
    public void eliminar(Long novedadId) {
        novedadService.deleteByNovedadId(novedadId);
    }

    @Override
    public List<NovedadFiscalView> porCodigo(Integer codigoId, Integer anho, Integer mes) {
        return novedadService.findAllByCodigo(codigoId, anho, mes).stream()
                .map(novedad -> new NovedadFiscalView(novedad.getLegajoId(), novedad.getDependenciaId(),
                        novedad.getImporte()))
                .toList();
    }

    private Novedad recargar(Novedad saved) {
        if (saved == null || saved.getNovedadId() == null) return saved;
        try {
            return novedadService.findByNovedadId(saved.getNovedadId());
        } catch (NovedadException e) {
            return saved;
        }
    }

    private NovedadView toView(Novedad novedad) {
        if (novedad == null) return null;
        String codigoNombre = novedad.getCodigo() == null ? null : novedad.getCodigo().getNombre();
        return new NovedadView(novedad.getNovedadId(), novedad.getCodigoId(), codigoNombre, novedad.getImporte(),
                novedad.getValue(), novedad.getObservaciones(), novedad.getDependenciaId());
    }
}
