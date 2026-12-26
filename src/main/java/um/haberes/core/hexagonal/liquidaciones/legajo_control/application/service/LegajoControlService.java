package um.haberes.core.hexagonal.liquidaciones.legajo_control.application.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.application.exception.LegajoControlException;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControlView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.PersonaFiscalLegajoView;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.ManageLegajoControlUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.out.LegajoControlRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class LegajoControlService implements LegajoControlUseCase, LegajoControlQueryUseCase, ManageLegajoControlUseCase {
    private static final byte LIQUIDADO = 0;
    private final LegajoControlRepository repository;

    @Override
    public List<LegajoControl> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByPeriodo(anho, mes);
    }

    @Override
    public List<LegajoControl> findAllLiquidadoByPeriodo(Integer anho, Integer mes) {
        return repository.findAllLiquidadoByPeriodo(anho, mes);
    }

    @Override
    public List<LegajoControl> findAllDependenciaByPeriodo(Integer anho, Integer mes, Integer dependenciaId, String filtro) {
        return repository.findAllByPeriodo(anho, mes).stream()
                .filter(legajo -> legajo.getPersona() != null
                        && Objects.equals(legajo.getPersona().getDependenciaId(), dependenciaId)
                        && Objects.equals(legajo.getPersona().getSalida(), filtro))
                .sorted(Comparator.comparing((LegajoControl l) -> l.getPersona().getApellido())
                        .thenComparing(l -> l.getPersona().getNombre()))
                .toList();
    }

    @Override
    public LegajoControl findByUnique(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes)
                .orElseThrow(() -> new LegajoControlException(legajoId, anho, mes));
    }

    @Override
    public Optional<LegajoControl> findOptionalByUnique(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }

    @Override
    public List<LegajoControl> findByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdsAndPeriodo(legajoIds, anho, mes);
    }

    @Override
    public LegajoControl add(LegajoControl legajoControl) {
        return repository.save(legajoControl);
    }

    @Override
    public LegajoControl update(LegajoControl newLegajoControl, Long legajoControlId) {
        return repository.findByLegajoControlId(legajoControlId).map(legajoControl -> {
            BeanUtils.copyProperties(newLegajoControl, legajoControl, "legajoControlId", "persona", "created", "updated");
            legajoControl.setLegajoControlId(legajoControlId);
            legajoControl.setPersona(newLegajoControl.getPersona());
            return repository.save(legajoControl);
        }).orElseThrow(() -> new LegajoControlException(legajoControlId));
    }

    @Override
    public LegajoControl save(LegajoControl control) {
        return repository.save(control);
    }

    @Override
    public List<LegajoControl> saveAll(List<LegajoControl> legajos) {
        return repository.saveAll(legajos);
    }

    @Override
    public List<LegajoControlView> porPeriodo(Integer anho, Integer mes) {
        return findAllByPeriodo(anho, mes).stream().map(this::toView).toList();
    }

    @Override
    public void desmarcarPeriodo(Integer anho, Integer mes) {
        List<LegajoControl> legajos = findAllByPeriodo(anho, mes);
        legajos.forEach(legajo -> legajo.setLiquidado(LIQUIDADO));
        saveAll(legajos);
    }

    @Override
    public List<LegajoControlSijpView> liquidadosSijp(Integer anho, Integer mes) {
        return findAllLiquidadoByPeriodo(anho, mes).stream()
                .map(legajo -> new LegajoControlSijpView(legajo.getLegajoId(), personaFiscal(legajo))).toList();
    }

    private PersonaFiscalLegajoView personaFiscal(LegajoControl legajo) {
        var persona = legajo.getPersona();
        if (persona == null) return null;
        return new PersonaFiscalLegajoView(persona.getLegajoId(), persona.getCuil(), persona.getApellido(),
                persona.getNombre(), persona.getEstado(), persona.getEstadoAfip(), persona.getSituacionAfip(),
                persona.getActividadAfip(), persona.getLocalidadAfip(), persona.getModeloContratacionAfip(),
                persona.getObraSocial());
    }

    private LegajoControlView toView(LegajoControl legajoControl) {
        return new LegajoControlView(legajoControl.getLegajoControlId(), legajoControl.getLegajoId(),
                legajoControl.getAnho(), legajoControl.getMes(), legajoControl.getLiquidado(),
                legajoControl.getFusionado(), legajoControl.getBonoEnviado());
    }
}
