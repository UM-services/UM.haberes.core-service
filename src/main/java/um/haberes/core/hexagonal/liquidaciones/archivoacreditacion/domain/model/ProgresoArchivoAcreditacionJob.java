package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/**
 * Punto de reporte de avance del job. Las implementaciones reales actualizan la fila del job en
 * una transacción aparte; el flujo individual usa {@link #ninguno()}.
 */
public interface ProgresoArchivoAcreditacionJob {

    void iniciar(int totalLegajos);

    void avanzar(int procesados, int totalLegajos);

    void etapa(EtapaArchivoAcreditacionJob etapa);

    void heartbeat();

    static ProgresoArchivoAcreditacionJob ninguno() {
        return new ProgresoArchivoAcreditacionJob() {
            @Override
            public void iniciar(int totalLegajos) {
            }

            @Override
            public void avanzar(int procesados, int totalLegajos) {
            }

            @Override
            public void etapa(EtapaArchivoAcreditacionJob etapa) {
            }

            @Override
            public void heartbeat() {
            }
        };
    }
}
