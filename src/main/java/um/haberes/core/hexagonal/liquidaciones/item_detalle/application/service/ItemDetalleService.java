package um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CargoLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleRepository;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.service.ControlService;

@Service
@RequiredArgsConstructor
public class ItemDetalleService {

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
    private final ItemService itemService;
    private final CargoLiquidacionService cargoLiquidacionService;
    private final ControlService controlService;

    public List<ItemDetalle> findAll(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajo(legajoId, anho, mes);
    }

    @Transactional
    public List<ItemDetalle> generar(Long legajoId, Integer anho, Integer mes) {
        List<Item> items = itemService.getItemsByLegajo(legajoId, anho, mes);
        List<CargoLiquidacion> cargos = cargoLiquidacionService.findAllByLegajo(legajoId, anho, mes);
        ControlEntity control = controlService.findByPeriodoOpcional(anho, mes).orElse(null);
        BigDecimal totalRemunerativo = importe(items, CODIGO_TOTAL_REMUNERATIVO);
        BigDecimal baseBasico = cargos.stream()
                .map(CargoLiquidacion::getCategoriaBasico)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ItemDetalle> filas = new ArrayList<>();
        for (Item item : items) {
            filas.add(construir(item, cargos.size(), baseBasico, totalRemunerativo, control));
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

    private ItemDetalle construir(Item item, int cantidadCargos, BigDecimal baseBasico,
            BigDecimal totalRemunerativo, ControlEntity control) {
        Integer codigo = item.getCodigoId();
        ItemDetalle.ItemDetalleBuilder builder = ItemDetalle.builder()
                .legajoId(item.getLegajoId())
                .anho(item.getAnho())
                .mes(item.getMes())
                .codigoId(codigo)
                .cantidad(BigDecimal.ONE)
                .unidad("U")
                .baseCalculo(importe(item))
                .origen("ITEM")
                .orden(codigo == null ? 0 : codigo)
                .observacion(item.getCodigoNombre() == null ? "" : item.getCodigoNombre());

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
                    .porcentaje(control == null ? null : control.getJubilaem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_INSSJP) {
            return builder.unidad("%").baseCalculo(totalRemunerativo)
                    .porcentaje(control == null ? null : control.getInssjpem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_OBRA_SOCIAL) {
            return builder.unidad("%").baseCalculo(totalRemunerativo)
                    .porcentaje(control == null ? null : control.getOsociaem())
                    .origen("APORTE").build();
        }
        if (codigo == CODIGO_TOTAL_REMUNERATIVO || codigo == CODIGO_TOTAL_NO_REMUNERATIVO
                || codigo == CODIGO_TOTAL_DEDUCCIONES || codigo == CODIGO_NETO) {
            return builder.unidad("TOTAL").origen("TOTAL").build();
        }
        return builder.build();
    }

    private BigDecimal importe(List<Item> items, int codigoId) {
        return items.stream()
                .filter(item -> item.getCodigoId() != null && item.getCodigoId() == codigoId)
                .map(this::importe)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal importe(Item item) {
        return item.getImporte() == null ? BigDecimal.ZERO : item.getImporte();
    }
}
