package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.entity.LegajoBancoEntity;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.repository.JpaLegajoBancoRepository;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.entity.LiquidacionEntity;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.persistence.repository.JpaLiquidacionRepository;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.repository.JpaPersonaRepository;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.entity.AfipSituacionEntity;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.repository.JpaAfipSituacionRepository;

@SpringBootTest
@Transactional
class PrepararAcreditacionesCbuIntegrationTest {

    private static final Long LEGAJO_ID = 990001L;
    private static final String CBU = "0720068788000015448572";

    @Autowired
    private PrepararAcreditacionesUseCaseImpl prepararAcreditacionesUseCase;

    @Autowired
    private JpaPersonaRepository personaRepository;

    @Autowired
    private JpaAfipSituacionRepository afipSituacionRepository;

    @Autowired
    private JpaLiquidacionRepository liquidacionRepository;

    @Autowired
    private JpaLegajoBancoRepository legajoBancoRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void laCopiaDelCbuEnElMismoContextoCompletaPersonaYLiquidacion() {
        afipSituacionRepository.saveAndFlush(new AfipSituacionEntity(0, ""));
        PersonaEntity persona = PersonaEntity.builder()
                .legajoId(LEGAJO_ID)
                .documento(BigDecimal.valueOf(12345678))
                .apellido("APELLIDO")
                .nombre("NOMBRE")
                .cuil("20123456789")
                .build();
        personaRepository.saveAndFlush(persona);

        LiquidacionEntity liquidacion = new LiquidacionEntity();
        liquidacion.setLegajoId(LEGAJO_ID);
        liquidacion.setAnho(2026);
        liquidacion.setMes(12);
        liquidacion.setSalida("T");
        liquidacionRepository.saveAndFlush(liquidacion);
        LiquidacionEntity liquidacionAnterior = new LiquidacionEntity();
        liquidacionAnterior.setLegajoId(LEGAJO_ID);
        liquidacionAnterior.setAnho(2026);
        liquidacionAnterior.setMes(11);
        liquidacionAnterior.setSalida("T");
        liquidacionRepository.saveAndFlush(liquidacionAnterior);

        LegajoBancoEntity anterior = new LegajoBancoEntity();
        anterior.setLegajoId(LEGAJO_ID);
        anterior.setAnho(2026);
        anterior.setMes(11);
        anterior.setCbu(CBU);
        anterior.setFijo(new BigDecimal("100.00"));
        anterior.setPorcentaje(BigDecimal.ZERO);
        anterior.setResto((byte) 1);
        anterior.setAcreditado(BigDecimal.ZERO);
        legajoBancoRepository.saveAndFlush(anterior);
        entityManager.clear();

        List<LegajoBancoView> copia = prepararAcreditacionesUseCase.verificarCbu(LEGAJO_ID, 2026, 12);

        assertThat(copia).hasSize(1);
        LegajoBancoView fila = copia.get(0);
        assertThat(fila.getPersona()).isNotNull();
        assertThat(fila.getPersona().getLegajoId()).isEqualTo(LEGAJO_ID);
        assertThat(fila.getPersona().getApellido()).isEqualTo("APELLIDO");
        assertThat(fila.getLiquidacion()).isNotNull();
        assertThat(fila.getLiquidacion().getLegajoId()).isEqualTo(LEGAJO_ID);
        assertThat(fila.getLiquidacion().getAnho()).isEqualTo(2026);
        assertThat(fila.getLiquidacion().getMes()).isEqualTo(12);
    }
}
