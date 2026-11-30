package ec.uce.agrovision.modules.identity.application.usecase;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.Correo;
public final class SincronizarUsuarioClerkUseCase {
    private final UsuarioRepository usuarios;
    public SincronizarUsuarioClerkUseCase(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    public void sincronizar(String clerkId, String correo, long version) {
        if (correo != null) new Correo(correo);
        usuarios.modificar(clerkId, usuario -> usuario.sincronizarCorreo(correo, version));
    }
}
