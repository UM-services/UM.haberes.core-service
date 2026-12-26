package um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.CargoDetalleBasicoView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalleItemView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.in.ItemDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.CargoDetalleGateway;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ControlItemDetalleGateway;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleItemGateway;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleRepository;

@Service
@RequiredArgsConstructor
public class ItemDetalleService implements ItemDetalleUseCase {

    private static final int CODIGO_BASICO = 1;
    private static final int CODIGO_ANTIGUEDAD = 2;
    private static final int CODIGO_JUBILACION = 61;
    private static final int CODIGO_INSSJP = 62;
    private static final int CODIGO_OBRA_SOCIAL = 63;
    private static final int CODIGO_TOTAL_REMUNERATIVO = 96;
    private static final int CODIGO_TOTAL_NO_REMUNERATIVO = 97;
    private static final int CODIGO_TOTAL_DEDUCCIONES = 98;
    private static final int CODIGO_NETO = 99;

    private final ItemDetalleRepository repository;
    private final ItemDetalleItemGateway itemGateway;
    private final CargoDetalleGateway cargoGateway;
    private final ControlItemDetalleGateway controlGateway;

    @Override
    public List<ItemDetalle> findAll(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajo(legajoId, anho, mes);
    }

    @Override
    @Transactional
    public List<ItemDetalle> generar(Long legajoId, Integer anho, Integer mes) {
        List<ItemDetalleItemView> items = itemGateway.porLegajo(legajoId, anho, mes);
        List<CargoDetalleBasicoView> cargos = cargoGateway.porLegajo(legajoId, anho, mes);
        ControlItemDetalleGateway.ControlPorcentajes control = controlGateway.porcentajesPorPeriodo(anho, mes).orElse(null);
        BigDecimal totalRemunerativo = importe(items, CODIGO_TOTAL_REMUNERATIVO);
        BigDecimal baseBasico = cargos.stream()
                .map(CargoDetalleBasicoView::categoriaBasico)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ItemDetalle> filas = new ArrayList<>();
        for (ItemDetalleItemView item : items) {
            filas.add(construir(item, legajoId, anho, mes, cargos.size(), baseBasico, totalRemunerativo, control));
        }
        return repository.replace(legajoId, anho, mes, filas);
    }

    @Transactional
    public List<ItemDetalle> generar(List<Long> legajoIds, Integer anho, Integer mes) {
        List<ItemDetalle> resultado = new ArrayList<>();
        for (Long legajoId : legajoIds) {
            resultado.addAll(generar(legajoId, anho, mes));
        }
        return resultado;
    }

    private ItemDetalle construir(ItemDetalleItemView item, Long legajoId, Integer anho, Integer mes,
            int cantidadCargos, BigDecimal baseBasico, BigDecimal totalRemunerativo,
            ControlItemDetalleGateway.ControlPorcentajes control) {
        Integer codigo = item.codigoId();
        ItemDetalle.ItemDetalleBuilder builder = ItemDetalle.builder()
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .codigoId(codigo)
                .cantidad(BigDecimal.ONE)
                .unidad("U")
                .baseCalculo(importe(item))
                .origen("ITEM")
                .orden(codigo == null ? 0 : codigo)
                .observacion(item.codigoNombre() == null ? "" : item.codigoNombre());

        if (codigo == null) {
            return builder.build();
        }
        if (codigo == CODIGO_BASICO) {
            return builder.cantidad(BigDecimal.valueOf(Math.max(cantidadCargos, 1)))
                    .unidad("CARGO")
                    .baseCalculo(baseBasico.compareTo(BigDecimal.ZERO) == 0
                            ? importe(item) : baseBasico)
                    .origen("CARGO")
                    .build();
        }
        if (codigo == CODIGO_ANTIGUEDAD) {
            return builder.unidad("U").origen("ANTIGUEDAD").build();
        }
        if (codigo == CODIGO_JUBILACION) {
            return builder.unidad("%").baseCalculo(totalRemunerativo)
                    .porcentaje(control == null ? null : control.jubilaem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_INSSJP) {
            return builder.unidad("%").baseCalculo(totalRemunerativo)
                    .porcentaje(control == null ? null : control.inssjpem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_OBRA_SOCIAL) {
            return builder.unidad("%").baseCalculo(totalRemunerativo)
                    .porcentaje(control == null ? null : control.osociaem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_TOTAL_REMUNERATIVO || codigo == CODIGO_TOTAL_NO_REMUNERATIVO
                || codigo == CODIGO_TOTAL_DEDUCCIONES || codigo == CODIGO_NETO) {
            return builder.unidad("TOTAL").origen("TOTAL").build();
        }
        return builder.build();
    }

    private BigDecimal importe(List<ItemDetalleItemView> items, int codigoId) {
        return items.stream()
                .filter(item -> item.codigoId() != null && item.codigoId() == codigoId)
                .map(this::importe)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal importe(ItemDetalleItemView item) {
        return item.importe() == null ? BigDecimal.ZERO : item.importe();
    }
}
