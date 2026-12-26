package um.haberes.core.hexagonal.liquidaciones.legajo_banco.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoConsultaGateway;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out.LegajoBancoRepository;

@ExtendWith(MockitoExtension.class)
class LegajoBancoServiceTest {

    @Mock
    private LegajoBancoRepository repository;

    @Mock
    private LegajoBancoConsultaGateway consultaGateway;

    @InjectMocks
    private LegajoBancoService service;

    @Test
    void updateUsaElIdDeLaRutaAunqueElCuerpoNoLoTraine() {
        LegajoBanco existente = new LegajoBanco();
        existente.setLegajoBancoId(3L);
        when(repository.findByLegajoBancoId(3L)).thenReturn(Optional.of(existente));
        when(repository.save(any(LegajoBanco.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LegajoBanco cambios = new LegajoBanco();
        cambios.setLegajoId(123L);
        cambios.setAnho(2026);
        cambios.setMes(11);
        cambios.setCbu("0720000000000000000001");
        cambios.setFijo(BigDecimal.ZERO);
        cambios.setPorcentaje(BigDecimal.ZERO);
        cambios.setResto((byte) 1);
        cambios.setAcreditado(new BigDecimal("1234.56"));

        LegajoBanco actualizado = service.update(cambios, 3L);

        assertThat(actualizado.getLegajoBancoId()).isEqualTo(3L);
        assertThat(actualizado.getAcreditado()).isEqualByComparingTo("1234.56");
    }

    @Test
    void updateConservaElAcreditadoExistenteSiElCuerpoNoLoTrae() {
        LegajoBanco existente = new LegajoBanco();
        existente.setLegajoBancoId(3L);
        existente.setAcreditado(new BigDecimal("1000.00"));
        when(repository.findByLegajoBancoId(3L)).thenReturn(Optional.of(existente));
        when(repository.save(any(LegajoBanco.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LegajoBanco cambios = new LegajoBanco();
        cambios.setLegajoId(123L);
        cambios.setAnho(2026);
        cambios.setMes(11);
        cambios.setCbu("0720000000000000000001");
        cambios.setResto((byte) 1);

        LegajoBanco actualizado = service.update(cambios, 3L);

        assertThat(actualizado.getAcreditado()).isEqualByComparingTo("1000.00");
    }

    @Test
    void addCompletaElAcreditadoEnCeroCuandoNoSeInforma() {
        when(repository.save(any(LegajoBanco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LegajoBanco nuevo = new LegajoBanco();
        nuevo.setLegajoId(123L);
        nuevo.setAnho(2026);
        nuevo.setMes(11);
        nuevo.setCbu("0720000000000000000001");

        LegajoBanco guardado = service.add(nuevo);

        assertThat(guardado.getAcreditado()).isEqualByComparingTo("0.00");
    }
}
