package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.dto.ItemDetalleResponse;

@Component
public class ItemDetalleDtoMapper {

    public ItemDetalleResponse toResponse(ItemDetalle domain) {
        if (domain == null) {
            return null;
        }
        return ItemDetalleResponse.builder()
                .itemDetalleId(domain.getItemDetalleId())
                .legajoId(domain.getLegajoId())
                .anho(domain.getAnho())
                .mes(domain.getMes())
                .codigoId(domain.getCodigoId())
                .cantidad(domain.getCantidad())
                .unidad(domain.getUnidad())
                .baseCalculo(domain.getBaseCalculo())
                .porcentaje(domain.getPorcentaje())
                .origen(domain.getOrigen())
                .orden(domain.getOrden())
                .observacion(domain.getObservacion())
                .build();
    }

    public List<ItemDetalleResponse> toResponse(List<ItemDetalle> domains) {
        return domains.stream().map(this::toResponse).toList();
    }
}
