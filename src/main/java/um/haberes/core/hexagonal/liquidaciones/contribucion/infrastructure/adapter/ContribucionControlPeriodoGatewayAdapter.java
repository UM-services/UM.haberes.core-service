package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in.GetSeguridadSocialUseCase;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in.CalcularContextoAfipContribucionUseCase;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ContribucionCalculoGateway;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;

@Repository
@RequiredArgsConstructor
public class ContribucionControlPeriodoGatewayAdapter implements ControlPeriodoPort, ContribucionCalculoGateway {

    private final GetControlByPeriodoUseCase controlService;
    private final CalcularContextoAfipContribucionUseCase calcularContextoUseCase;
    private final GetSeguridadSocialUseCase seguridadSocialService;

    @Override
    public Optional<ControlPeriodoSnapshot> find(Integer anho, Integer mes) {
        return controlService.findByPeriodoOpcional(anho, mes)
                .map(control -> new ControlPeriodoSnapshot(
                        zero(control.getJubilpat()),
                        zero(control.getInssjpat()),
                        zero(control.getOsocipat()),
                        zero(control.getAnsalpat()),
                        zero(control.getSalfapat())));
    }

    @Override
    public boolean existeControl(Integer anho, Integer mes) {
        return controlService.findByPeriodoOpcional(anho, mes).isPresent();
    }

    @Override
    public List<AfipContexto> contextos(Integer anho, Integer mes, List<LiquidacionContribucion> liquidaciones) {
        if (controlService.findByPeriodoOpcional(anho, mes).isEmpty()) {
            return List.of();
        }
        return liquidaciones.stream()
                .map(datos -> {
                    var contexto = calcularContextoUseCase.calcular(anho, mes, datos);
                    return new AfipContexto(contexto.cuil(), contexto.baseImponible1(),
                            contexto.baseImponible4(), contexto.baseImponible5(),
                            contexto.baseImponible8(), contexto.baseImponible9(),
                            contexto.baseImponible10());
                })
                .toList();
    }

    @Override
    public BigDecimal totalF931(Integer anho, Integer mes) {
        return seguridadSocialService.findByUniqueOpcional(anho, mes)
                .map(seguridadSocial -> zero(seguridadSocial.getCc351())
                        .add(zero(seguridadSocial.getCc301()))
                        .add(zero(seguridadSocial.getCc352()))
                        .add(zero(seguridadSocial.getCc302()))
                        .add(zero(seguridadSocial.getCc312()))
                        .add(zero(seguridadSocial.getCc028())))
                .orElse(null);
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
