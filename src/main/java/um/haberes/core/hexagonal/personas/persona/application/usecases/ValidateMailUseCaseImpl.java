package um.haberes.core.hexagonal.personas.persona.application.usecases;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.ValidateMailUseCase;

@Component
public class ValidateMailUseCaseImpl implements ValidateMailUseCase {
    @Override
    public boolean mailvalidate(String mail) {
        try {
            InternetAddress address = new InternetAddress(mail);
            address.validate();
        } catch (AddressException e) {
            return false;
        }
        return true;
    }
}
