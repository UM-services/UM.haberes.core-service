package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro del archivo Registral (docente o no docente).
 *
 * <p>
 * Replica los campos variables de {@code bonos.vb6/clsTXTRegistral.cls}; el resto del layout son
 * espacios fijos y se renderiza en
 * {@link um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout.RegistralLayout}.
 * </p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRegistral {

    @Builder.Default
    private int tipoRegistro = 1;

    @Builder.Default
    private String codigoMovimiento = "MR";

    @Builder.Default
    private String cuil = "";

    @Builder.Default
    private int codigoSituacionRevista = 1;

    @Builder.Default
    private int rectificacion = 0;

    /** Docente: 5555/55. No docente: 0326/00. */
    @Builder.Default
    private String codigoConvenioColectivoTrabajo = "";

    /** Docente: 0 (se renderiza en espacios). No docente: 26519. */
    @Builder.Default
    private long categoriaProfesional = 0L;
}
