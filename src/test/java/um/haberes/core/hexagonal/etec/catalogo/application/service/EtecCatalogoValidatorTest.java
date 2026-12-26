package um.haberes.core.hexagonal.etec.catalogo.application.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.haberes.core.hexagonal.etec.catalogo.domain.ports.out.EtecCatalogoCodigosGateway;

@ExtendWith(MockitoExtension.class)
class EtecCatalogoValidatorTest {

    @Mock
    private EtecCatalogoCodigosGateway codigosGateway;

    @Test
    void noFallaConCatalogoCompleto() {
        when(codigosGateway.codigoIds()).thenReturn(codigos(984, 985, 986, 987, 988, 989, 990));

        assertThatCode(() -> new EtecCatalogoValidator(codigosGateway, true).run(null))
                .doesNotThrowAnyException();
    }

    @Test
    void enModoEstrictoFallaSiFaltanCodigos() {
        when(codigosGateway.codigoIds()).thenReturn(codigos(984, 985));

        assertThatThrownBy(() -> new EtecCatalogoValidator(codigosGateway, true).run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("986")
                .hasMessageContaining("989")
                .hasMessageContaining("990");
    }

    @Test
    void enModoNoEstrictoSoloRegistraElError() {
        when(codigosGateway.codigoIds()).thenReturn(codigos(984, 985));

        assertThatCode(() -> new EtecCatalogoValidator(codigosGateway, false).run(null))
                .doesNotThrowAnyException();
    }

    private Set<Integer> codigos(Integer... ids) {
        return Arrays.stream(ids).collect(Collectors.toSet());
    }
}
