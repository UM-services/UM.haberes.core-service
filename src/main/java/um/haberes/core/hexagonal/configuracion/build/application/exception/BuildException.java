package um.haberes.core.hexagonal.configuracion.build.application.exception;

public class BuildException extends RuntimeException {
    private static final long serialVersionUID = 7816888198436311667L;
    public BuildException() { super("Cannot find BuildEntity"); }
}
