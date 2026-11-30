package ec.uce.agrovision.modules.identity.application.usecase;
import ec.uce.agrovision.modules.identity.contract.SesionActual;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaDeRegistro;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad;
public final class RegistrarUsuarioUseCase {
    private final UsuarioRepository usuarios;
    private final SeleccionarPerfilPublicoUseCase seleccionarPerfil;
    public RegistrarUsuarioUseCase(UsuarioRepository usuarios, SeleccionarPerfilPublicoUseCase seleccionarPerfil) {
        this.usuarios = usuarios;
        this.seleccionarPerfil = seleccionarPerfil;
    }
    public SesionActual registrar(String clerkId, DatosPerfil datos) {
        PoliticaDeRegistro.exigirPerfilPublico(datos.perfil());
        usuarios.buscar(clerkId).ifPresent(actual -> {
            PoliticaAutorizacionIdentidad.exigirCuentaNoSuspendida(actual);
            actual.registrar(datos);
        });
        if (seleccionarPerfil.ejecutar(clerkId, datos.perfil()) == SeleccionarPerfilPublicoUseCase.Resultado.YA_ASIGNADO) {
            throw new IllegalStateException("El usuario ya tiene otro perfil en Clerk o una reserva incompatible");
        }
        // Cambio puro: un fallo SQL no repite HTTP. La misma solicitud puede recuperar la reserva.
        return SesionActualMapper.desde(usuarios.modificar(clerkId, actual -> actual.completarRegistroPublico(datos)));
    }
}
