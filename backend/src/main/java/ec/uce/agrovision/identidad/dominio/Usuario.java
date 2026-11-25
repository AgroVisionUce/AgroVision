package ec.uce.agrovision.identidad.dominio;

import java.util.Objects;

public record Usuario(String clerkId, String correo, long versionClerk, DatosPerfil datos, EstadoUsuario estado) {
    public Usuario {
        if (clerkId == null || clerkId.isBlank()) throw new IllegalArgumentException("Identidad de Clerk requerida");
        Objects.requireNonNull(estado);
    }

    public static Usuario pendiente(String clerkId) {
        return new Usuario(clerkId, null, -1, null, EstadoUsuario.PENDIENTE);
    }

    public Usuario sincronizarCorreo(String correo, long version) {
        return version <= versionClerk ? this : new Usuario(clerkId, correo, version, datos, estado);
    }

    public Usuario registrar(DatosPerfil nuevo) {
        if (datos != null && datos.perfil() != nuevo.perfil()) {
            throw new IllegalStateException("El usuario ya tiene otro perfil");
        }
        return datos == null ? new Usuario(clerkId, correo, versionClerk, nuevo, estado) : this;
    }

    public Usuario actualizar(DatosPerfil nuevo) {
        if (datos == null || datos.perfil() != nuevo.perfil()) {
            throw new IllegalArgumentException("El perfil debe conservar su tipo");
        }
        return new Usuario(clerkId, correo, versionClerk, nuevo, estado);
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
