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

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.CargoDetalleBasicoView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalleItemView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.CargoDetalleGateway;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleItemGateway;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ItemDetalleRepository;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ControlItemDetalleGateway;

@ExtendWith(MockitoExtension.class)
class ItemDetalleServiceTest {

    @Mock
    private ItemDetalleRepository repository;
    @Mock
    private ItemDetalleItemGateway itemGateway;
    @Mock
    private CargoDetalleGateway cargoGateway;
    @Mock
    private ControlItemDetalleGateway controlGateway;

    @InjectMocks
    private ItemDetalleService service;

    private ItemDetalleItemView item(int codigo, String nombre, String importe) {
        return new ItemDetalleItemView(codigo, nombre, new BigDecimal(importe));
    }

    private CargoDetalleBasicoView cargo(String basico) {
        return new CargoDetalleBasicoView(new BigDecimal(basico));
    }

    @Test
    void construyeLaTrazaDeBasicoAportesYTotales() {
        var control = new ControlItemDetalleGateway.ControlPorcentajes(new BigDecimal("11"), null, null);
        when(itemGateway.porLegajo(1L, 2026, 11)).thenReturn(List.of(
                item(1, "Básico", "1000"),
                item(61, "Jubilación", "110"),
                item(96, "Total remunerativo", "1000"),
                item(99, "Neto", "890")));
        when(cargoGateway.porLegajo(1L, 2026, 11)).thenReturn(List.of(cargo("1000")));
        when(controlGateway.porcentajesPorPeriodo(2026, 11)).thenReturn(Optional.of(control));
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
