package um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CargoLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleRepository;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.service.ControlService;

@ExtendWith(MockitoExtension.class)
class ItemDetalleServiceTest {

    @Mock
    private ItemDetalleRepository repository;
    @Mock
    private ItemService itemService;
    @Mock
    private CargoLiquidacionService cargoLiquidacionService;
    @Mock
    private ControlService controlService;

    @InjectMocks
    private ItemDetalleService service;

    private Item item(int codigo, String nombre, String importe) {
        return Item.builder()
                .legajoId(1L)
                .anho(2026)
                .mes(11)
                .codigoId(codigo)
                .codigoNombre(nombre)
                .importe(new BigDecimal(importe))
                .build();
    }

    @Test
    void construyeLaTrazaDeBasicoAportesYTotales() {
        ControlEntity control = new ControlEntity();
        control.setJubilaem(new BigDecimal("11"));
        when(itemService.getItemsByLegajo(1L, 2026, 11)).thenReturn(List.of(
                item(1, "Básico", "1000"),
                item(61, "Jubilación", "110"),
                item(96, "Total remunerativo", "1000"),
                item(99, "Neto", "890")));
        when(cargoLiquidacionService.findAllByLegajo(1L, 2026, 11)).thenReturn(List.of(
                CargoLiquidacion.builder().categoriaBasico(new BigDecimal("1000")).build()));
        when(controlService.findByPeriodoOpcional(2026, 11)).thenReturn(Optional.of(control));
        when(repository.replace(eq(1L), eq(2026), eq(11), any()))
                .thenAnswer(invocation -> invocation.getArgument(3));

        List<ItemDetalle> filas = service.generar(1L, 2026, 11);

        assertThat(filas).hasSize(4);
        ItemDetalle basico = filas.stream().filter(f -> f.getCodigoId() == 1).findFirst().orElseThrow();
        assertThat(basico.getUnidad()).isEqualTo("CARGO");
        assertThat(basico.getBaseCalculo()).isEqualByComparingTo("1000");
        assertThat(basico.getCantidad()).isEqualByComparingTo("1");

        ItemDetalle jubilacion = filas.stream().filter(f -> f.getCodigoId() == 61).findFirst().orElseThrow();
        assertThat(jubilacion.getUnidad()).isEqualTo("%");
        assertThat(jubilacion.getBaseCalculo()).isEqualByComparingTo("1000");
        assertThat(jubilacion.getPorcentaje()).isEqualByComparingTo("11");

        ItemDetalle total = filas.stream().filter(f -> f.getCodigoId() == 96).findFirst().orElseThrow();
        assertThat(total.getUnidad()).isEqualTo("TOTAL");
        assertThat(total.getOrigen()).isEqualTo("TOTAL");
    }
}
