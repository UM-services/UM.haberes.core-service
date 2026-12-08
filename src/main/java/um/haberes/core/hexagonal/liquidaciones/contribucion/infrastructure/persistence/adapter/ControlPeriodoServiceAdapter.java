package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.adapter;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.service.ControlService;

@Repository
@RequiredArgsConstructor
public class ControlPeriodoServiceAdapter implements ControlPeriodoPort {

    private final ControlService controlService;

    @Override
    public Optional<ControlPeriodoSnapshot> find(Integer anho, Integer mes) {
        return controlService.findByPeriodoOpcional(anho, mes)
                .map(this::snapshot);
    }

    private ControlPeriodoSnapshot snapshot(ControlEntity control) {
        return new ControlPeriodoSnapshot(
                zero(control.getJubilpat()),
                zero(control.getInssjpat()),
                zero(control.getOsocipat()),
                zero(control.getAnsalpat()),
                zero(control.getSalfapat()));
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
