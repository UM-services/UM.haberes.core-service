package um.haberes.core.hexagonal.etec.presentismo.domain.ports.out;

public interface EtecPeriodoAcreditacionGateway {

    boolean estaAcreditado(Integer anho, Integer mes);
}
