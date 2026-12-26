package um.haberes.core.hexagonal.liquidaciones.contratado.application.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.model.CursoCargoContratadoDto;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.in.CursoCargoContratadoUseCase;
import um.haberes.core.hexagonal.liquidaciones.contratado.domain.ports.out.CursoCargoContratadoGateway;
import um.haberes.core.util.Jsonifier;

@Service
@Slf4j
@RequiredArgsConstructor
public class CursoCargoContratadoService implements CursoCargoContratadoUseCase {
    private final CursoCargoContratadoGateway gateway;

    @Override
    public List<CursoCargoContratadoDto> findAllByCurso(Long cursoId, Integer anho, Integer mes) {
        var cursoCargos = gateway.findAllByCurso(cursoId, anho, mes);
        log.debug("CursoCargoEntity[] -> {}", Jsonifier.builder(cursoCargos).build());
        return cursoCargos;
    }
}
