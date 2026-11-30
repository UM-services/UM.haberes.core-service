package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

/** Banco del archivo de acreditación. */
public enum BancoArchivoAcreditacion {

    SANTANDER("santander"),
    OTROS_BANCOS("otrosbancos");

    private final String codigo;

    BancoArchivoAcreditacion(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public static BancoArchivoAcreditacion fromCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el banco");
        }
        for (BancoArchivoAcreditacion banco : values()) {
            if (banco.codigo.equalsIgnoreCase(codigo.trim())) {
                return banco;
            }
        }
        throw new IllegalArgumentException("Banco inválido: " + codigo);
    }
}
