package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.adapter;

import java.util.Optional;

import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.domain.ports.out.EmpresaRepository;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.mapper.EmpresaMapper;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.repository.JpaEmpresaRepository;

@Repository
@RequiredArgsConstructor
public class JpaEmpresaRepositoryAdapter implements EmpresaRepository {

    private final JpaEmpresaRepository repository;
    private final EmpresaMapper mapper;

    @Override
    public Optional<Empresa> findActual() {
        return repository.findFirstByActivoOrderByEmpresaIdAsc((byte) 1)
                .or(() -> repository.findTopByOrderByEmpresaIdAsc())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Empresa> findById(Long empresaId) {
        return repository.findByEmpresaId(empresaId).map(mapper::toDomain);
    }

    @Override
    public Optional<Empresa> findByCuit(String cuit) {
        return repository.findByCuit(cuit).map(mapper::toDomain);
    }

    @Override
    public Empresa save(Empresa empresa) {
        return mapper.toDomain(repository.save(mapper.toEntity(empresa)));
    }
}
