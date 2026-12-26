package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.CodigoGrupoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ControlPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;

@ExtendWith(MockitoExtension.class)
class ReciboMaestrosGatewayAdapterTest {

    @Mock
    private GetControlByPeriodoUseCase controlService;

    @Mock
    private GetCodigoGrupoUseCase codigoGrupoService;

    @InjectMocks
    private ReciboMaestrosGatewayAdapter adapter;

    @Test
    void controlPeriodoMapeaLasCuatroFechas() {
        OffsetDateTime desde = OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime hasta = OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime pago = OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime deposito = OffsetDateTime.of(2026, 11, 12, 0, 0, 0, 0, ZoneOffset.UTC);
        Control entity = new Control();
        entity.setFechaDesde(desde);
        entity.setFechaHasta(hasta);
        entity.setFechaPago(pago);
        entity.setFechaDeposito(deposito);
        when(controlService.findByPeriodo(2026, 11)).thenReturn(entity);

        ControlPeriodoView view = adapter.controlPeriodo(2026, 11);

        assertThat(view).isEqualTo(new ControlPeriodoView(desde, hasta, pago, deposito));
    }

    @Test
    void gruposCodigoMapeaLaClasificacionDelItem() {
        CodigoGrupo grupo = new CodigoGrupo();
        grupo.setCodigoId(61);
        grupo.setRemunerativo((byte) 0);
        grupo.setNoRemunerativo((byte) 0);
        grupo.setDeduccion((byte) 1);
        when(codigoGrupoService.findAll()).thenReturn(List.of(grupo));

        List<CodigoGrupoView> result = adapter.gruposCodigo();

        assertThat(result).containsExactly(new CodigoGrupoView(61, (byte) 0, (byte) 0, (byte) 1));
    }
}
