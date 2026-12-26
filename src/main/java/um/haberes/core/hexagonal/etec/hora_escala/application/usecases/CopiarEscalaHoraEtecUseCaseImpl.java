package um.haberes.core.hexagonal.etec.hora_escala.application.usecases;

import java.util.List;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.hora_escala.domain.model.EscalaHoraEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.CopiarEscalaHoraEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.EscalaHoraEtecRepository;

@Component
@RequiredArgsConstructor
public class CopiarEscalaHoraEtecUseCaseImpl implements CopiarEscalaHoraEtecUseCase {

    private final EscalaHoraEtecRepository repository;

    @Transactional
    @Override
    public void copiar(Long controlOrigenId, Long controlDestinoId) {
        if (controlOrigenId == null || controlDestinoId == null) {
            return;
        }
        List<EscalaHoraEtec> tramos = repository.findAllByControlEtecId(controlOrigenId);
        if (tramos.isEmpty()) {
            return;
        }
        repository.saveAll(tramos.stream()
                .map(tramo -> EscalaHoraEtec.builder()
                        .escalaHoraEtecId(null)
                        .controlEtecId(controlDestinoId)
                        .categoriaId(tramo.getCategoriaId())
                        .horasDesde(tramo.getHorasDesde())
                        .horasHasta(tramo.getHorasHasta())
                        .montoFijo(tramo.getMontoFijo())
                        .valorHora(tramo.getValorHora())
                        .build())
                .toList());
    }
}
