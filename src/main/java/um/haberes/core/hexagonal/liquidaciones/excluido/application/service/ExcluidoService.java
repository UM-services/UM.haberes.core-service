package um.haberes.core.hexagonal.liquidaciones.excluido.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.excluido.application.exception.ExcluidoException;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.model.Excluido;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.in.ExcluidoUseCase;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.out.ExcluidoRepository;

@Service
@RequiredArgsConstructor
public class ExcluidoService implements ExcluidoUseCase {
    private final ExcluidoRepository repository;

    @Override
    public List<Excluido> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    @Override
    public Excluido findByUnique(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes)
                .orElseThrow(() -> new ExcluidoException(legajoId, anho, mes));
    }

    @Override
    public Excluido add(Excluido excluido) {
        return repository.save(excluido);
    }

    @Override
    public Excluido update(Excluido newExcluido, Long excluidoId) {
        return repository.findByExcluidoId(excluidoId).map(excluido -> {
            excluido.setLegajoId(newExcluido.getLegajoId());
            excluido.setAnho(newExcluido.getAnho());
            excluido.setMes(newExcluido.getMes());
            excluido.setFecha(newExcluido.getFecha());
            excluido.setObservaciones(newExcluido.getObservaciones());
            return repository.save(excluido);
        }).orElseThrow(() -> new ExcluidoException(excluidoId));
    }

    @Override
    @Transactional
    public void deleteByUnique(Long legajoId, Integer anho, Integer mes) {
        repository.deleteByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
}
