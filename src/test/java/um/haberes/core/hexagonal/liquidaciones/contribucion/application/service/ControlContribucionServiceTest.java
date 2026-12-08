package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ControlContribucionException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlContribucionRepository;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort.ControlPeriodoSnapshot;

@ExtendWith(MockitoExtension.class)
class ControlContribucionServiceTest {

    @Mock
    private ControlContribucionRepository repository;

    @Mock
    private ControlPeriodoPort controlPeriodoPort;

    @InjectMocks
    private ControlContribucionService service;

    private ControlContribucion fila(String codigo, Integer base, String tasa) {
        return ControlContribucion.builder()
                .codigo(codigo)
                .nombre("Concepto " + codigo)
                .baseAfip(base)
                .tasa(new BigDecimal(tasa))
                .tipo(TipoContribucion.LEGAL)
                .rubro(RubroContribucion.SEGURIDAD_SOCIAL)
                .orden(10)
                .activo((byte) 1)
                .build();
    }

    @Test
    void reemplazaElPeriodoConCodigosNormalizados() {
        when(repository.replace(eq(2026), eq(11), any())).thenAnswer(invocation -> invocation.getArgument(2));

        List<ControlContribucion> resultado = service.replace(2026, 11,
                List.of(fila(" jubpat ", 1, "16.5")));

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCodigo()).isEqualTo("JUBPAT");
        assertThat(resultado.get(0).getAnho()).isEqualTo(2026);
        assertThat(resultado.get(0).getMes()).isEqualTo(11);
    }

    @Test
    void rechazaUnaTasaSinBase() {
        assertThatThrownBy(() -> service.replace(2026, 11, List.of(fila("JUBPAT", null, "10"))))
                .isInstanceOf(ControlContribucionException.class)
                .hasMessageContaining("base AFIP");
    }

    @Test
    void rechazaCodigosDuplicados() {
        assertThatThrownBy(() -> service.replace(2026, 11,
                List.of(fila("JUBPAT", 1, "10"), fila("JUBPAT", 1, "10"))))
                .isInstanceOf(ControlContribucionException.class)
                .hasMessageContaining("repetido");
    }

    @Test
    void siembraDesdeControlSinTocarLaTablaExistente() {
        when(repository.findAllByPeriodo(2026, 11)).thenReturn(List.of());
        when(controlPeriodoPort.find(2026, 11)).thenReturn(Optional.of(new ControlPeriodoSnapshot(
                new BigDecimal("16.5"), new BigDecimal("2"), new BigDecimal("6"),
                new BigDecimal("1.5"), new BigDecimal("4.7"))));
        when(repository.replace(eq(2026), eq(11), any())).thenAnswer(invocation -> invocation.getArgument(2));

        List<ControlContribucion> resultado = service.seed(2026, 11, false);

        assertThat(resultado).hasSize(9);
        assertThat(resultado).extracting(ControlContribucion::getCodigo)
                .contains("JUBPAT", "INSSJP", "OSOCPAT", "ANSAL", "FSR", "ART", "SCVO",
                        "SIND", "CAMARA");
        assertThat(resultado).filteredOn(fila -> "JUBPAT".equals(fila.getCodigo()))
                .singleElement()
                .extracting(ControlContribucion::getTasa)
                .isEqualTo(new BigDecimal("16.5"));
    }

    @Test
    void noSiembraSiElPeriodoYaTieneFilasSinConfirmacion() {
        when(repository.findAllByPeriodo(2026, 11)).thenReturn(List.of(fila("JUBPAT", 1, "16.5")));

        assertThatThrownBy(() -> service.seed(2026, 11, false))
                .isInstanceOf(ControlContribucionException.class)
                .hasMessageContaining("ya tiene contribuciones");
        verify(repository, never()).replace(any(), any(), any());
    }

    @Test
    void copiaElPeriodoAnteriorEnElPeriodoNuevo() {
        when(repository.findAllByPeriodo(2026, 11)).thenReturn(List.of());
        when(repository.findAllByPeriodo(2026, 10)).thenReturn(List.of(fila("JUBPAT", 1, "16.5")));
        when(repository.replace(eq(2026), eq(11), any())).thenAnswer(invocation -> invocation.getArgument(2));

        List<ControlContribucion> resultado = service.copiar(2026, 11, false);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAnho()).isEqualTo(2026);
        assertThat(resultado.get(0).getMes()).isEqualTo(11);
        assertThat(resultado.get(0).getControlContribucionId()).isNull();
    }
}
