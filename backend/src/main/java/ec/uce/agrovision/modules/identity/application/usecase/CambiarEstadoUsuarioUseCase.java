package ec.uce.agrovision.modules.identity.application.usecase;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.model.EstadoUsuario;
public final class CambiarEstadoUsuarioUseCase {
    private final UsuarioRepository usuarios;
    public CambiarEstadoUsuarioUseCase(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    public SesionActual cambiarEstado(String clerkId, EstadoUsuario estado) {
        return SesionActualMapper.desde(usuarios.modificar(clerkId, usuario -> usuario.cambiarEstado(estado)));
    }
}
