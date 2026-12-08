package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ConciliacionContribuciones;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLinea;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ConciliacionResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ContribucionLegajoResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ContribucionLineaResponse;

@Component
public class ContribucionCalculoDtoMapper {

    public List<ContribucionLegajoResponse> toLegajoResponse(List<ContribucionLegajo> legajos) {
        return legajos.stream().map(this::toLegajoResponse).toList();
    }

    public ContribucionLegajoResponse toLegajoResponse(ContribucionLegajo legajo) {
        return new ContribucionLegajoResponse(legajo.legajoId(), legajo.cuil(),
                legajo.apellidoNombre(), legajo.base1(), legajo.base5(), legajo.base8(),
                legajo.base9(), toLineaResponse(legajo.lineas()), legajo.total());
    }

    public List<ContribucionLineaResponse> toLineaResponse(List<ContribucionLinea> lineas) {
        return lineas.stream().map(this::toLineaResponse).toList();
    }

    public ContribucionLineaResponse toLineaResponse(ContribucionLinea linea) {
        return new ContribucionLineaResponse(linea.codigo(), linea.nombre(),
                linea.rubro() == null ? null : linea.rubro().name(),
                linea.tipo() == null ? null : linea.tipo().name(),
                linea.base(), linea.tasa(), linea.importeFijo(), linea.importe());
    }

    public ConciliacionResponse toResponse(ConciliacionContribuciones conciliacion) {
        return new ConciliacionResponse(conciliacion.anho(), conciliacion.mes(),
                conciliacion.totalCalculado(), conciliacion.totalF931(),
                conciliacion.diferencia(), conciliacion.tolerancia(),
                conciliacion.estado(), toLegajoResponse(conciliacion.legajos()));
    }
}
