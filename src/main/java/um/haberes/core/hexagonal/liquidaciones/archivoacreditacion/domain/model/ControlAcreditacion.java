package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Resultado de solo lectura del control de cobertura de los archivos de acreditación. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlAcreditacion {

    private Integer anho;

    private Integer mes;

    private Filtros filtros;

    private Resumen totalGeneral;

    private Resumen totalExcluidos;

    private Cobertura cobertura;

    @Builder.Default
    private List<Banco> bancos = new ArrayList<>();

    @Builder.Default
    private List<Faltante> faltantes = new ArrayList<>();

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Filtros {

        private String salida;

        private Integer dependenciaId;

        private Integer codigoId;

        private boolean cci;

        private LocalDate fechaPago;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Resumen {

        private int legajos;

        private BigDecimal importe;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cobertura {

        private boolean completa;

        private int diferenciaLegajos;

        private BigDecimal diferenciaImporte;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Banco {

        private String banco;

        private Resumen esperado;

        private Job generado;

        private Resumen diferencia;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Job {

        private String jobId;

        private String estado;

        private boolean completo;

        private Integer cantidad;

        private BigDecimal total;

        private LocalDate fechaPago;

        private LocalDateTime finalizado;

        private String nombreArchivo;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Faltante {

        private Long legajoId;

        private String apellidoNombre;

        private String documento;

        private Integer dependenciaId;

        private String salida;

        private BigDecimal importeNeto;

        private String motivo;

        private String detalle;

        private String bancoSugerido;
    }
}
