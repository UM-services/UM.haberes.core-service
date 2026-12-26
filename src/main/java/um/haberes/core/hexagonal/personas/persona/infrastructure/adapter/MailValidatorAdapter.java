package um.haberes.core.hexagonal.personas.persona.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ValidateMailUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.out.MailValidator;

@Component
@RequiredArgsConstructor
public class MailValidatorAdapter implements MailValidator {
    private final ValidateMailUseCase validateMailUseCase;

    @Override
    public boolean isValid(String mail) {
        return validateMailUseCase.mailvalidate(mail);
    }
}
