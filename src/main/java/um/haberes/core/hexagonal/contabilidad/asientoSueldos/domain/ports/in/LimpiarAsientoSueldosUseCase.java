package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

/** Limpieza del asiento y de las imputaciones del período (dos acciones separadas). */
public interface LimpiarAsientoSueldosUseCase {

    /** Borra sólo el asiento de sueldos del período; las imputaciones quedan intactas. */
    void borrarAsiento(Integer anho, Integer mes);

    /** Borra las imputaciones del período y las diferencias. Devuelve las diferencias eliminadas. */
    int borrarImputaciones(Integer anho, Integer mes);
}
