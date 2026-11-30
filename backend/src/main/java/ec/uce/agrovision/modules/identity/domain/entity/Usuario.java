package ec.uce.agrovision.modules.identity.domain.entity;

import java.util.Objects;
import ec.uce.agrovision.modules.identity.domain.valueobject.ClerkUserId;
import ec.uce.agrovision.modules.identity.domain.valueobject.Correo;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.domain.model.EstadoUsuario;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaAutorizacionIdentidad;
import ec.uce.agrovision.modules.identity.domain.service.PoliticaDeRegistro;

public record Usuario(ClerkUserId clerkId, Correo correo, long versionClerk, DatosPerfil datos, EstadoUsuario estado) {
    public Usuario {
        if (clerkId == null) throw new IllegalArgumentException("Identidad de Clerk requerida");
        Objects.requireNonNull(estado);
    }

    public static Usuario pendiente(String clerkId) {
        return new Usuario(new ClerkUserId(clerkId), null, -1, null, EstadoUsuario.PENDIENTE);
    }

    public Usuario sincronizarCorreo(String correo, long version) {
        return version <= versionClerk ? this : new Usuario(clerkId, correo == null ? null : new Correo(correo), version, datos, estado);
    }

    public Usuario registrar(DatosPerfil nuevo) {
        if (datos != null && datos.perfil() != nuevo.perfil()) {
            throw new IllegalStateException("El usuario ya tiene otro perfil");
        }
        return datos == null ? new Usuario(clerkId, correo, versionClerk, nuevo, estado) : this;
    }

    public Usuario actualizar(DatosPerfil nuevo) {
        PoliticaAutorizacionIdentidad.exigirCuentaNoSuspendida(this);
        if (datos == null || datos.perfil() != nuevo.perfil()) {
            throw new IllegalArgumentException("El perfil debe conservar su tipo");
        }
        return new Usuario(clerkId, correo, versionClerk, nuevo, estado);
    }

    /** Solo el registro público completo puede finalizar un PENDIENTE público. */
    public Usuario completarRegistroPublico(DatosPerfil nuevo) {
        PoliticaDeRegistro.exigirPerfilPublico(nuevo.perfil());
        PoliticaAutorizacionIdentidad.exigirCuentaNoSuspendida(this);
        var registrado = registrar(nuevo);
        return registrado.estado == EstadoUsuario.PENDIENTE
                ? registrado.cambiarEstado(EstadoUsuario.ACTIVO) : registrado;
    }

    public Usuario cambiarEstado(EstadoUsuario nuevo) {
        if (estado == nuevo) return this;
        if ((estado == EstadoUsuario.PENDIENTE && nuevo == EstadoUsuario.ACTIVO && datos != null)
                || (estado == EstadoUsuario.ACTIVO && nuevo == EstadoUsuario.SUSPENDIDO)) {
            return new Usuario(clerkId, correo, versionClerk, datos, nuevo);
        }
        throw new IllegalStateException("Transición de estado inválida");
    }
}
