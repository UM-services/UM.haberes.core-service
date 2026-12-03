package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import java.util.Locale;

/**
 * Variantes de archivo AFIP que genera el módulo.
 *
 * <p>
 * El legacy las exponía como tres botones separados en {@code frmGenSICORE}: SICORE, Registral
 * Docente y Registral No Docente. El nombre de la variante viaja en la URL.
 * </p>
 */
public enum VarianteAfip {

    SICORE("sicore"),
    REGISTRAL_DOCENTE("registral-docente"),
    REGISTRAL_NO_DOCENTE("registral-no-docente");

    private final String slug;

    VarianteAfip(String slug) {
        this.slug = slug;
    }

    public String getSlug() {
        return slug;
    }

    public static VarianteAfip from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "La variante AFIP es obligatoria (sicore, registral-docente o registral-no-docente)");
        }
        String normalizada = value.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        try {
            return valueOf(normalizada);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Variante AFIP inválida: " + value
                    + " (use sicore, registral-docente o registral-no-docente)");
        }
    }
}
