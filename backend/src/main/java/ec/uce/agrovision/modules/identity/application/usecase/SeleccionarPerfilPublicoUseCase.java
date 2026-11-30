package ec.uce.agrovision.modules.identity.application.usecase;

import java.util.Arrays;

import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.application.port.out.CoordinacionPerfilPort;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaDeRegistro;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad;

public final class SeleccionarPerfilPublicoUseCase {
    public enum Resultado {
        GUARDADO, YA_ASIGNADO
    }

    private final ProveedorIdentidadPort perfiles;
    private final CoordinacionPerfilPort coordinacion;
    private final UsuarioRepository usuarios;
    private final Object[] bloqueos = new Object[64];

    public SeleccionarPerfilPublicoUseCase(ProveedorIdentidadPort perfiles, CoordinacionPerfilPort coordinacion,
            UsuarioRepository usuarios) {
        this.perfiles = perfiles;
        this.coordinacion = coordinacion;
        this.usuarios = usuarios;
        Arrays.setAll(bloqueos, indice -> new Object());
    }

    public Resultado ejecutar(String usuario, Perfil perfil) {
        PoliticaDeRegistro.exigirPerfilPublico(perfil);
        usuarios.buscar(usuario).ifPresent(PoliticaAutorizacionIdentidad::exigirCuentaNoSuspendida);
        Object bloqueo = bloqueos[Math.floorMod(usuario.hashCode(), bloqueos.length)];
        synchronized (bloqueo) {
            boolean confirmado = coordinacion.ejecutar(usuario, perfil, () -> {
            var actual = perfiles.buscar(usuario);
            if (actual.isEmpty()) {
                perfiles.guardar(usuario, perfil);
                return true;
            }
            return actual.get() == perfil;
            });
            return confirmado ? Resultado.GUARDADO : Resultado.YA_ASIGNADO;
        }
    }
}
