package um.haberes.core.hexagonal.etec.hora_escala.application.usecases;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.hora_escala.domain.model.EscalaHoraEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.GetEscalaHoraEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.EscalaHoraEtecRepository;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.EtecControlEscalaGateway;

@Component
@RequiredArgsConstructor
public class GetEscalaHoraEtecUseCaseImpl implements GetEscalaHoraEtecUseCase {

    private final EtecControlEscalaGateway controlEscalaGateway;

    private final EscalaHoraEtecRepository repository;

    @Override
    public List<EscalaHoraEtec> findByPeriodo(Integer anho, Integer mes) {
        return controlEscalaGateway.controlEtecIdPorPeriodo(anho, mes)
                .map(repository::findAllByControlEtecId)
                .orElseGet(List::of);
    }
}
