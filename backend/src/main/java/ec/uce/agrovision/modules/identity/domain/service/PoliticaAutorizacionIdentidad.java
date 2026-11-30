package ec.uce.agrovision.modules.identity.domain.service;

import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.model.EstadoUsuario;
import ec.uce.agrovision.modules.identity.domain.model.Rol;

/** Política aprobada de cuenta y acceso de negocio; sin dependencias de transporte. */
public final class PoliticaAutorizacionIdentidad {
    private PoliticaAutorizacionIdentidad() {}

    public static Rol rolDeNegocio(Usuario usuario) {
        return usuario != null && usuario.estado() == EstadoUsuario.ACTIVO && usuario.datos() != null
                ? usuario.datos().perfil().rol() : null;
    }

    public static void exigirCuentaNoSuspendida(Usuario usuario) {
        if (usuario != null && usuario.estado() == EstadoUsuario.SUSPENDIDO) {
            throw new CuentaSuspendida();
        }
    }

    public static final class CuentaSuspendida extends RuntimeException {
        public CuentaSuspendida() { super("Cuenta suspendida"); }
    }
}
