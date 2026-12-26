package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.in.ItemDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemDetalleReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemDetalleReciboGateway;

@Component
@RequiredArgsConstructor
public class ItemDetalleReciboGatewayAdapter implements ItemDetalleReciboGateway {

    private final ItemDetalleUseCase itemDetalleUseCase;

    @Override
    public List<ItemDetalleReciboView> findAll(Long legajoId, Integer anho, Integer mes) {
        return itemDetalleUseCase.findAll(legajoId, anho, mes).stream()
                .map(detalle -> new ItemDetalleReciboView(detalle.getCodigoId(), detalle.getCantidad(),
                        detalle.getUnidad(), detalle.getBaseCalculo(), detalle.getPorcentaje()))
                .toList();
    }

    @Override
    public List<ItemDetalleReciboView> generar(Long legajoId, Integer anho, Integer mes) {
        return itemDetalleUseCase.generar(legajoId, anho, mes).stream()
                .map(detalle -> new ItemDetalleReciboView(detalle.getCodigoId(), detalle.getCantidad(),
                        detalle.getUnidad(), detalle.getBaseCalculo(), detalle.getPorcentaje()))
                .toList();
    }
}
