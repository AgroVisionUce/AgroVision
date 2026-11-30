package ec.uce.agrovision.modules.identity.application.usecase;
import java.util.Optional;
import ec.uce.agrovision.modules.identity.contract.IdentityPublicApi;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
public final class ResolverSesionUseCase implements IdentityPublicApi {
    private final UsuarioRepository usuarios;
    public ResolverSesionUseCase(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    @Override public Optional<SesionActual> resolverSesion(String clerkId) {
        return usuarios.buscar(clerkId).map(SesionActualMapper::desde);
    }
}
