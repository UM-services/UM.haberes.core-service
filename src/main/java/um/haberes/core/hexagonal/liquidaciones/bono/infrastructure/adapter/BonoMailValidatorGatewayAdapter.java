package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.MailValidator;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ValidateMailUseCase;

@Component
@RequiredArgsConstructor
public class BonoMailValidatorGatewayAdapter implements MailValidator {
    private final ValidateMailUseCase validateMailUseCase;

    @Override
    public boolean isValid(String mail) {
        return validateMailUseCase.mailvalidate(mail);
    }
}
