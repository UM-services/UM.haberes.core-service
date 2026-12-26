package um.haberes.core.hexagonal.etec.catalogo.domain.ports.out;

import java.util.Set;

public interface EtecCatalogoCodigosGateway {

    Set<Integer> codigoIds();
}
