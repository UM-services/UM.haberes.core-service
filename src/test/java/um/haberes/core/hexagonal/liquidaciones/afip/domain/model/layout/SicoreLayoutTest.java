package um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRetencion;

class SicoreLayoutTest {

    @Test
    void renderizaUnRegistroConElLayoutDelLegacy() {
        RegistroRetencion registro = RegistroRetencion.builder()
                .comprobante(7)
                .fechaEmisionComp(LocalDate.of(2026, 9, 30))
                .baseCalculo(BigDecimal.ZERO)
                .fechaEmisionRet(LocalDate.of(2026, 9, 30))
                .importeRetencion(new BigDecimal("1234.56"))
                .numeroDocumento("20123456789")
                .build();

        String linea = SicoreLayout.render(registro, 101);

        assertThat(linea).hasSize(SicoreLayout.LONGITUD_LINEA);
        assertThat(linea.substring(0, 2)).isEqualTo("07");
        assertThat(linea.substring(2, 12)).isEqualTo("30/09/2026");
        assertThat(linea.substring(12, 27)).isEqualTo("000000000000   ");
        assertThat(linea.substring(27, 44)).isEqualTo("             0,00");
        assertThat(linea.substring(44, 47)).isEqualTo("787");
        assertThat(linea.substring(47, 50)).isEqualTo("160");
        assertThat(linea.substring(50, 51)).isEqualTo("1");
        assertThat(linea.substring(51, 65)).isEqualTo("          0,00");
        assertThat(linea.substring(65, 75)).isEqualTo("30/09/2026");
        assertThat(linea.substring(75, 77)).isEqualTo("01");
        assertThat(linea.substring(77, 78)).isEqualTo("0");
        assertThat(linea.substring(78, 92)).isEqualTo("       1234,56");
        assertThat(linea.substring(92, 98)).isEqualTo("  0,00");
        assertThat(linea.substring(98, 108)).isEqualTo("          ");
        assertThat(linea.substring(108, 110)).isEqualTo("86");
        assertThat(linea.substring(110, 121)).isEqualTo("20123456789");
        assertThat(linea.substring(121, 130)).isEqualTo("         ");
        assertThat(linea.substring(130, 144)).isEqualTo("00000000000000");
        assertThat(linea.substring(201, 205)).isEqualTo("2026");
        assertThat(linea.substring(205, 211)).isEqualTo("000101");
    }
}
