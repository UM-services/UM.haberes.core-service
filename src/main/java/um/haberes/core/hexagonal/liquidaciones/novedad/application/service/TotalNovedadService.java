package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.TotalNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.TotalNovedadRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.exception.TotalNovedadException;

@Service
@RequiredArgsConstructor
public class TotalNovedadService {
    private final TotalNovedadRepository repository;

    public List<TotalNovedad> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    public TotalNovedad findByUnique(Integer anho, Integer mes, Integer codigoId) {
        return repository.findByAnhoAndMesAndCodigoId(anho, mes, codigoId)
                .orElseThrow(() -> new TotalNovedadException(anho, mes, codigoId));
    }
}
