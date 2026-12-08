package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ControlContribucionRequest;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ControlContribucionResponse;

@Component
public class ControlContribucionDtoMapper {

    public ControlContribucion toDomain(ControlContribucionRequest request) {
        if (request == null) {
            return null;
        }
        return ControlContribucion.builder()
                .codigo(request.getCodigo())
                .nombre(request.getNombre())
                .baseAfip(request.getBaseAfip())
                .tasa(request.getTasa())
                .importeFijo(request.getImporteFijo())
                .tipo(request.getTipo())
                .rubro(request.getRubro())
                .orden(request.getOrden())
                .activo(request.getActivo())
                .observacion(request.getObservacion())
                .build();
    }

    public List<ControlContribucion> toDomain(List<ControlContribucionRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream().map(this::toDomain).toList();
    }

    public ControlContribucionResponse toResponse(ControlContribucion domain) {
        if (domain == null) {
            return null;
        }
        return ControlContribucionResponse.builder()
                .controlContribucionId(domain.getControlContribucionId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .codigo(domain.getCodigo())
                .nombre(domain.getNombre())
                .baseAfip(domain.getBaseAfip())
                .tasa(domain.getTasa())
                .importeFijo(domain.getImporteFijo())
                .tipo(domain.getTipo())
                .rubro(domain.getRubro())
                .orden(domain.getOrden())
                .activo(domain.getActivo())
                .observacion(domain.getObservacion())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .build();
    }

    public List<ControlContribucionResponse> toResponse(List<ControlContribucion> domains) {
        return domains.stream().map(this::toResponse).toList();
    }
}
