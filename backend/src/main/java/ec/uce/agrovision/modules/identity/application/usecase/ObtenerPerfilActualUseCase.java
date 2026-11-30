package ec.uce.agrovision.modules.identity.application.usecase;
import java.util.Optional;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
public final class ObtenerPerfilActualUseCase {
    private final UsuarioRepository usuarios;
    public ObtenerPerfilActualUseCase(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    public Optional<DatosPerfil> obtenerPerfilActual(String clerkId) { return usuarios.buscar(clerkId).map(Usuario::datos); }
}
