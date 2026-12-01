package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

/** Progreso que el runner reporta al job, en una transacción aparte. */
public interface ProgresoAsientoSueldosJob {

    void iniciar(int totalLegajos);

    void avanzar(int procesados, int totalLegajos);

    void etapa(EtapaAsientoSueldosJob etapa);

    void heartbeat();
}
