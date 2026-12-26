package um.haberes.core.hexagonal.liquidaciones.item.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.TotalItem;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.out.TotalItemRepository;
import um.haberes.core.hexagonal.liquidaciones.item.application.exception.TotalItemException;

@Service
@RequiredArgsConstructor
public class TotalItemService {
    private final TotalItemRepository repository;

    public List<TotalItem> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    public TotalItem findByUnique(Integer anho, Integer mes, Integer codigoId) {
        return repository.findByAnhoAndMesAndCodigoId(anho, mes, codigoId)
                .orElseThrow(() -> new TotalItemException(anho, mes, codigoId));
    }
}
