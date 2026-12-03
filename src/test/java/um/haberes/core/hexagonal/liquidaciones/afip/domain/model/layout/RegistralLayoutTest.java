package um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRegistral;

class RegistralLayoutTest {

    @Test
    void renderizaUnRegistroDocenteConElLayoutDelLegacy() {
        RegistroRegistral registro = RegistroRegistral.builder()
                .cuil("20123456789")
                .codigoConvenioColectivoTrabajo("5555/55")
                .categoriaProfesional(0L)
                .build();

        String linea = RegistralLayout.render(registro);

        assertThat(linea).hasSize(RegistralLayout.LONGITUD_LINEA);
        assertThat(linea.substring(0, 2)).isEqualTo("01");
        assertThat(linea.substring(2, 4)).isEqualTo("MR");
        assertThat(linea.substring(4, 15)).isEqualTo("20123456789");
        assertThat(linea.substring(15, 16)).isEqualTo(" ");
        assertThat(linea.substring(16, 19)).isEqualTo("   ");
        assertThat(linea.substring(19, 29)).isEqualTo("          ");
        assertThat(linea.substring(29, 39)).isEqualTo("          ");
        assertThat(linea.substring(39, 45)).isEqualTo("      ");
        assertThat(linea.substring(45, 47)).isEqualTo("01");
        assertThat(linea.substring(47, 57)).isEqualTo("          ");
        assertThat(linea.substring(57, 72)).isEqualTo("               ");
        assertThat(linea.substring(72, 73)).isEqualTo(" ");
        assertThat(linea.substring(73, 78)).isEqualTo("     ");
        assertThat(linea.substring(78, 84)).isEqualTo("      ");
        assertThat(linea.substring(84, 88)).isEqualTo("    ");
        assertThat(linea.substring(88, 90)).isEqualTo("00");
        assertThat(linea.substring(90, 100)).isEqualTo("   5555/55");
        assertThat(linea.substring(100, 106)).isEqualTo("      ");
        assertThat(linea.substring(106, 109)).isEqualTo("   ");
        assertThat(linea.substring(109, 119)).isEqualTo("          ");
        assertThat(linea.substring(119, 129)).isEqualTo("          ");
    }

    @Test
    void renderizaLaCategoriaDelNoDocente() {
        RegistroRegistral registro = RegistroRegistral.builder()
                .cuil("20123456789")
                .codigoConvenioColectivoTrabajo("0326/00")
                .categoriaProfesional(26519L)
                .build();

        String linea = RegistralLayout.render(registro);

        assertThat(linea.substring(90, 100)).isEqualTo("   0326/00");
        assertThat(linea.substring(100, 106)).isEqualTo("026519");
    }
}
