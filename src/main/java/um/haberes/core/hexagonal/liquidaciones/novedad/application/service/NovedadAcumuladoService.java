package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesAcumuladasUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadAcumuladoRepository;

@Service
@RequiredArgsConstructor
public class NovedadAcumuladoService implements GetNovedadesAcumuladasUseCase {
    private final NovedadAcumuladoRepository repository;

    @Override
    public List<NovedadAcumulado> findAllByCodigo(Integer codigoId, Integer anho, Integer mes) {
        return repository.findAllByCodigoIdAndAnhoAndMes(codigoId, anho, mes);
    }
}
