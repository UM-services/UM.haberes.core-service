package um.haberes.core.hexagonal.liquidaciones.adicional.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.application.exception.AdicionalCursoRangoException;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetAdicionalCursoRangoUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.ManageAdicionalCursoRangoUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.AdicionalCursoRangoRepository;

@Service
@RequiredArgsConstructor
public class AdicionalCursoRangoService implements GetAdicionalCursoRangoUseCase, ManageAdicionalCursoRangoUseCase {
    private final AdicionalCursoRangoRepository repository;
    @Override public List<AdicionalCursoRango> findAllByAdicionalCursoTabla(Long adicionalCursoTablaId) {
        return repository.findAllByAdicionalCursoTablaIdOrderByHorasDesde(adicionalCursoTablaId);
    }
    @Override public AdicionalCursoRango findByAdicionalCursoRangoId(Long adicionalCursoRangoId) {
        return repository.findByAdicionalCursoRangoId(adicionalCursoRangoId)
                .orElseThrow(() -> new AdicionalCursoRangoException(adicionalCursoRangoId));
    }
    @Override public AdicionalCursoRango add(AdicionalCursoRango adicionalCursoRango) {
        return repository.save(adicionalCursoRango);
    }
    @Override @Transactional public void deleteByAdicionalCursoRangoId(Long adicionalCursoRangoId) {
        repository.deleteByAdicionalCursoRangoId(adicionalCursoRangoId);
    }
}
