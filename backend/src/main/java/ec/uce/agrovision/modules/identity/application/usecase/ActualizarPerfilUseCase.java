package ec.uce.agrovision.modules.identity.application.usecase;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
public final class ActualizarPerfilUseCase {
    private final UsuarioRepository usuarios;
    public ActualizarPerfilUseCase(UsuarioRepository usuarios) { this.usuarios = usuarios; }
    public SesionActual actualizarPerfil(String clerkId, DatosPerfil datos) {
        return SesionActualMapper.desde(usuarios.modificar(clerkId, usuario -> usuario.actualizar(datos)));
    }
}
