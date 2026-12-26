package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.ports.in.GenerarOrdenPagoBancarioUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.in.ExcluidoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in.LegajoBancoUseCase;

@Component
@RequiredArgsConstructor
public class AcreditacionBancariaGatewayAdapter implements AcreditacionBancariaGateway {
    private final LegajoBancoUseCase legajoBancoUseCase;
    private final ExcluidoUseCase excluidoUseCase;
    private final GenerarOrdenPagoBancarioUseCase generarOrdenPagoUseCase;

    @Override
    public List<LegajoBancoView> legajosSantander(String salida, Integer anho, Integer mes, Integer dependenciaId) {
        return view(legajoBancoUseCase.findAllSantander(salida, anho, mes, dependenciaId));
    }

    @Override
    public List<LegajoBancoView> legajosSantanderConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId) {
        return view(legajoBancoUseCase.findAllSantanderConCodigo(salida, anho, mes, dependenciaId, codigoId));
    }

    @Override
    public List<LegajoBancoView> legajosOtrosBancos(String salida, Integer anho, Integer mes, Integer dependenciaId) {
        return view(legajoBancoUseCase.findAllOtrosBancos(salida, anho, mes, dependenciaId));
    }

    @Override
    public List<LegajoBancoView> legajosOtrosBancosConCodigo(String salida, Integer anho, Integer mes, Integer dependenciaId, Integer codigoId) {
        return view(legajoBancoUseCase.findAllOtrosBancosConCodigo(salida, anho, mes, dependenciaId, codigoId));
    }

    @Override
    public LegajoBancoView buscarLegajoPorUnique(Long legajoId, Integer anho, Integer mes, String cbu) {
        try { return view(legajoBancoUseCase.findByUnique(legajoId, anho, mes, cbu)); }
        catch (RuntimeException e) { return null; }
    }

    @Override
    public LegajoBancoView buscarUltimoLegajo(Long legajoId) {
        try { return view(legajoBancoUseCase.findLastByLegajoId(legajoId)); }
        catch (RuntimeException e) { return null; }
    }

    @Override
    public List<LegajoBancoView> legajosPorPeriodo(Long legajoId, Integer anho, Integer mes) {
        return view(legajoBancoUseCase.findAllByLegajoPeriodo(legajoId, anho, mes));
    }

    @Override
    public List<LegajoBancoView> legajosPorLegajoIdsYPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        return view(legajoBancoUseCase.findAllByLegajoIdsAndPeriodo(legajoIds, anho, mes));
    }

    @Override
    public List<LegajoBancoView> historialBasicoPorLegajos(List<Long> legajoIds) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return legajoBancoUseCase.findHistorialBasicoByLegajoIds(legajoIds).stream()
                .map(e -> new LegajoBancoView(e.getLegajoBancoId(), e.getLegajoId(), e.getAnho(), e.getMes(),
                        e.getCbu(), e.getFijo(), e.getPorcentaje(), e.getResto(), e.getAcreditado(), null, null))
                .toList();
    }

    @Override
    public void agregarLegajo(LegajoBancoView fila) {
        legajoBancoUseCase.add(entity(fila));
    }

    @Override
    public void actualizarLegajo(LegajoBancoView fila) {
        legajoBancoUseCase.update(entity(fila), fila.getLegajoBancoId());
    }

    @Override
    public List<ExcluidoView> excluidosPorPeriodo(Integer anho, Integer mes) {
        return excluidoUseCase.findAllByPeriodo(anho, mes).stream()
                .map(excluido -> new ExcluidoView(excluido.getLegajoId())).toList();
    }

    @Override
    public void eliminarExcluido(Long legajoId, Integer anho, Integer mes) {
        excluidoUseCase.deleteByUnique(legajoId, anho, mes);
    }

    @Override
    public void generarOrdenPago(Integer anho, Integer mes, OffsetDateTime fechaPago, BigDecimal totalSantander,
                                 BigDecimal totalOtrosBancos, boolean individual, Integer prefijo) {
        generarOrdenPagoUseCase.generarOrdenPago(anho, mes, fechaPago, totalSantander, totalOtrosBancos,
                individual, prefijo);
    }

    private static List<LegajoBancoView> view(List<?> entities) {
        return entities == null ? List.of() : entities.stream().map(AcreditacionBancariaGatewayAdapter::view).toList();
    }

    private static LegajoBancoView view(Object obj) {
        var e = (um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco) obj;
        return new LegajoBancoView(e.getLegajoBancoId(), e.getLegajoId(), e.getAnho(), e.getMes(), e.getCbu(),
                e.getFijo(), e.getPorcentaje(), e.getResto(), e.getAcreditado(), persona(e.getPersona()),
                liquidacion(e.getLiquidacion()));
    }

    private static PersonaAcreditacion persona(Object obj) {
        if (obj == null) return null;
        var p = (um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.PersonaLegajoBanco) obj;
        return new PersonaAcreditacion(p.getLegajoId(), p.getDocumento(), p.getApellido(), p.getNombre(),
                p.getCuil(), p.getDependenciaId(), p.getSalida());
    }

    private static LiquidacionAcreditacion liquidacion(Object obj) {
        if (obj == null) return null;
        var l = (um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LiquidacionLegajoBanco) obj;
        return LiquidacionAcreditacion.builder().liquidacionId(l.getLiquidacionId()).legajoId(l.getLegajoId())
                .anho(l.getAnho()).mes(l.getMes()).fechaLiquidacion(l.getFechaLiquidacion())
                .fechaAcreditacion(l.getFechaAcreditacion()).dependenciaId(l.getDependenciaId())
                .salida(l.getSalida()).totalRemunerativo(l.getTotalRemunerativo())
                .totalNoRemunerativo(l.getTotalNoRemunerativo()).totalDeduccion(l.getTotalDeduccion())
                .totalNeto(l.getTotalNeto()).bloqueado(l.getBloqueado()).estado(l.getEstado())
                .liquida(l.getLiquida()).build();
    }

    private static um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco entity(LegajoBancoView view) {
        return um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco.builder()
                .legajoBancoId(view.getLegajoBancoId()).legajoId(view.getLegajoId())
                .anho(view.getAnho()).mes(view.getMes()).cbu(view.getCbu()).fijo(view.getFijo())
                .porcentaje(view.getPorcentaje()).resto(view.getResto()).acreditado(view.getAcreditado()).build();
    }
}
