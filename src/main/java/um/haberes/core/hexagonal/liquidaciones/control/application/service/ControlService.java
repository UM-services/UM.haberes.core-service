package um.haberes.core.hexagonal.liquidaciones.control.application.service;

import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlException;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlOrigenException;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlYaExisteException;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.ControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.ControlView;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.ManageControlUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.out.ControlRepository;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
public class ControlService implements GetControlPeriodoUseCase, GetControlByPeriodoUseCase, ManageControlUseCase {
    private final ControlRepository repository;

    @Cacheable("controles")
    public Control findByPeriodo(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes).orElseThrow(() -> new ControlException(anho, mes));
    }

    public Optional<Control> findByPeriodoOpcional(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes);
    }

    @CacheEvict(value = "controles", allEntries = true)
    public Control add(Control control) {
        return repository.save(control);
    }

    @CacheEvict(value = "controles", allEntries = true)
    public Control update(Control newControl, Long controlId) {
        return repository.findByControlId(controlId).map(control -> {
            BeanUtils.copyProperties(newControl, control, "controlId", "modoLiquidacion", "created", "updated");
            control.setControlId(controlId);
            control.setModoLiquidacion(null);
            return repository.save(control);
        }).orElseThrow(() -> new ControlException(controlId));
    }

    @Transactional
    @CacheEvict(value = "controles", allEntries = true)
    public Control copiarPeriodo(Integer anho, Integer mes) {
        if (repository.findByAnhoAndMes(anho, mes).isPresent()) {
            throw new ControlYaExisteException(anho, mes);
        }
        Periodo anterior = Periodo.prevMonth(anho, mes);
        Control origen = repository.findByAnhoAndMes(anterior.getAnho(), anterior.getMes())
                .orElseThrow(() -> new ControlOrigenException(anterior.getAnho(), anterior.getMes()));
        Control copia = new Control();
        BeanUtils.copyProperties(origen, copia, "controlId", "modoLiquidacion", "created", "updated");
        copia.setAnho(anho);
        copia.setMes(mes);
        return repository.save(copia);
    }

    @Override
    public Optional<ControlView> porPeriodo(Integer anho, Integer mes) {
        try {
            Control control = this.findByPeriodo(anho, mes);
            return Optional.of(new ControlView(control.getControlId(), control.getAnho(), control.getMes(),
                    control.getModoLiquidacionId()));
        } catch (ControlException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ControlSijpView> porPeriodoSijp(Integer anho, Integer mes) {
        return this.findByPeriodoOpcional(anho, mes)
                .map(control -> new ControlSijpView(control.getFechaHasta(), control.getMaximo1sijp(),
                        control.getMaximo4sijp(), control.getMaximo5sijp(), control.getMinimoAporte()));
    }
}
