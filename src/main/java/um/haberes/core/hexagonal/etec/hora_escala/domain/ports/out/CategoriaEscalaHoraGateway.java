package um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.etec.hora_escala.domain.model.CategoriaEscalaHoraEtec;

public interface CategoriaEscalaHoraGateway {

    Optional<CategoriaEscalaHoraEtec> porId(Integer categoriaId);
}
