package ec.uce.agrovision.modules.identity.application.usecase;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
final class SesionActualMapper {
    private SesionActualMapper() {}
    static SesionActual desde(Usuario usuario) {
        var perfil = usuario.datos() == null ? null : usuario.datos().perfil();
        return new SesionActual(usuario.clerkId().valor(), usuario.correo() == null ? null : usuario.correo().valor(),
                perfil == null ? null : perfil.rol().name(), perfil == null ? null : perfil.name(), usuario.estado().name());
    }
}
