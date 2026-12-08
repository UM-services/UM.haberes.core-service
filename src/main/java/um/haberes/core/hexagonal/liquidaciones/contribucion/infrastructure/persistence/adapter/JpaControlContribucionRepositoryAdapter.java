package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlContribucionRepository;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.entity.ControlContribucionEntity;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.mapper.ControlContribucionMapper;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.repository.JpaControlContribucionRepository;

@Repository
@RequiredArgsConstructor
public class JpaControlContribucionRepositoryAdapter implements ControlContribucionRepository {

    private final JpaControlContribucionRepository repository;
    private final ControlContribucionMapper mapper;

    @Override
    public List<ControlContribucion> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesOrderByOrdenAscCodigoAsc(anho, mes).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ControlContribucion> replace(Integer anho, Integer mes,
            List<ControlContribucion> filas) {
        repository.deleteAllByAnhoAndMes(anho, mes);
        repository.flush();
        List<ControlContribucionEntity> entities = filas.stream()
                .map(mapper::toEntity)
                .peek(entity -> {
                    entity.setControlContribucionId(null);
                    entity.setAnho(anho);
                    entity.setMes(mes);
                })
                .toList();
        return repository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteByPeriodo(Integer anho, Integer mes) {
        repository.deleteAllByAnhoAndMes(anho, mes);
        repository.flush();
    }
}
