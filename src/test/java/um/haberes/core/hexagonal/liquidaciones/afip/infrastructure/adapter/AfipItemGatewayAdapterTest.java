package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByCodigoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.PersonaItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;

@ExtendWith(MockitoExtension.class)
class AfipItemGatewayAdapterTest {

    @Mock
    private GetItemsByCodigoUseCase getItemsByCodigoUseCase;

    @InjectMocks
    private AfipItemGatewayAdapter adapter;

    @Test
    void porCodigosRespetaElOrdenYMapeaLaPersonaFiscal() {
        PersonaItem persona = PersonaItem.builder().legajoId(10L).cuil("20123456789").apellido("Pérez")
                .nombre("Ana").estado(0).estadoAfip(1).situacionAfip(2).actividadAfip(3)
                .localidadAfip(4).modeloContratacionAfip(5).obraSocial(6L).build();
        when(getItemsByCodigoUseCase.getItemsByCodigo(81, 2026, 9)).thenReturn(List.of(
                Item.builder().legajoId(10L).anho(2026).mes(9).codigoId(81)
                        .importe(new BigDecimal("100.50")).persona(persona).build()));
        when(getItemsByCodigoUseCase.getItemsByCodigo(88, 2026, 9)).thenReturn(List.of());

        var result = adapter.porCodigos(List.of(81, 88), 2026, 9);

        assertThat(result).singleElement().satisfies(view -> {
            assertThat(view.legajoId()).isEqualTo(10L);
            assertThat(view.codigoId()).isEqualTo(81);
            assertThat(view.importe()).isEqualByComparingTo("100.50");
            assertThat(view.persona().cuil()).isEqualTo("20123456789");
            assertThat(view.persona().apellidoNombre()).isEqualTo("Pérez, Ana");
            assertThat(view.persona().obraSocial()).isEqualTo(6L);
        });
    }

    @Test
    void porCodigosVacioNoConsultaElPuerto() {
        assertThat(adapter.porCodigos(List.of(), 2026, 9)).isEmpty();
        verifyNoInteractions(getItemsByCodigoUseCase);
    }
}
