package ec.uce.agrovision.identidad.aplicacion;

import java.util.Optional;

import ec.uce.agrovision.identidad.contract.IdentityPublicApi;
import ec.uce.agrovision.identidad.contract.SesionActual;
import ec.uce.agrovision.identidad.dominio.DatosPerfil;
import ec.uce.agrovision.identidad.dominio.EstadoUsuario;
import ec.uce.agrovision.identidad.dominio.Usuario;
import ec.uce.agrovision.identidad.dominio.UsuarioRepository;
import ec.uce.agrovision.shared.constants.Expresiones;

public final class GestionUsuarios implements IdentityPublicApi {
    private final UsuarioRepository usuarios;
    private final SeleccionarPerfil seleccionarPerfil;

    public GestionUsuarios(UsuarioRepository usuarios, SeleccionarPerfil seleccionarPerfil) {
        this.usuarios = usuarios;
        this.seleccionarPerfil = seleccionarPerfil;
    }

    public void sincronizar(String clerkId, String correo, long version) {
        if (correo != null && !correo.matches(Expresiones.CORREO)) {
            throw new IllegalArgumentException("Correo inválido");
        }
        usuarios.modificar(clerkId, usuario -> usuario.sincronizarCorreo(correo, version));
    }

    public SesionActual registrar(String clerkId, DatosPerfil datos) {
        return sesion(usuarios.modificar(clerkId, actual -> {
            var registrado = actual.registrar(datos);
            if (seleccionarPerfil.ejecutar(clerkId, datos.perfil()) == SeleccionarPerfil.Resultado.YA_ASIGNADO) {
                throw new IllegalStateException("El usuario ya tiene otro perfil en Clerk");
            }
            return registrado;
        }));
    }

    public SesionActual actualizarPerfil(String clerkId, DatosPerfil datos) {
        return sesion(usuarios.modificar(clerkId, usuario -> usuario.actualizar(datos)));
    }

    public Optional<DatosPerfil> obtenerPerfilActual(String clerkId) {
        return usuarios.buscar(clerkId).map(Usuario::datos);
    }

    public SesionActual cambiarEstado(String clerkId, EstadoUsuario estado) {
        return sesion(usuarios.modificar(clerkId, usuario -> usuario.cambiarEstado(estado)));
    }

    @Override
    public Optional<SesionActual> resolverSesion(String clerkId) {
        return usuarios.buscar(clerkId).map(GestionUsuarios::sesion);
    }

    private static SesionActual sesion(Usuario usuario) {
        var perfil = usuario.datos() == null ? null : usuario.datos().perfil();
        return new SesionActual(usuario.clerkId(), usuario.correo(), perfil == null ? null : perfil.rol(),
                perfil == null ? null : perfil.name(), usuario.estado().name());
    }
}
