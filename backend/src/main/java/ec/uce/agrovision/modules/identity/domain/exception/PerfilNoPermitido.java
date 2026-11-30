package ec.uce.agrovision.modules.identity.domain.exception;
public final class PerfilNoPermitido extends RuntimeException {
    public PerfilNoPermitido() { super("El perfil solicitado no admite registro público"); }
}
