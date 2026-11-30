package ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.mapper;

import ec.uce.agrovision.modules.identity.domain.entity.Usuario;
import ec.uce.agrovision.modules.identity.domain.model.*;
import ec.uce.agrovision.modules.identity.domain.valueobject.*;
import ec.uce.agrovision.modules.identity.infrastructure.persistence.postgres.entity.UsuarioJpaEntity;

public final class UsuarioPersistenceMapper {
    private UsuarioPersistenceMapper() {}
    public static Usuario desde(UsuarioJpaEntity e) {
        DatosPerfil datos = e.perfil == null ? null : switch (Perfil.valueOf(e.perfil)) {
            case AGRICULTOR -> new DatosPerfil.PerfilAgricultor(e.nombre, e.telefono,
                    Canton.valueOf(e.canton), TipoAgricultor.valueOf(e.tipoAgricultor));
            case COMERCIANTE_MAYORISTA -> new DatosPerfil.PerfilComerciante(e.nombre, e.telefono,
                    Canton.valueOf(e.canton), e.ruc);
            case TECNICO_AGRICOLA -> new DatosPerfil.PerfilTecnico(e.nombre, e.telefono, Canton.valueOf(e.canton));
        };
        return new Usuario(new ClerkUserId(e.clerkId), e.correo == null ? null : new Correo(e.correo),
                e.versionClerk, datos, EstadoUsuario.valueOf(e.estado));
    }
    public static UsuarioJpaEntity copiar(Usuario u, UsuarioJpaEntity e) {
        e.clerkId = u.clerkId().valor();
        e.correo = u.correo() == null ? null : u.correo().valor();
        e.versionClerk = u.versionClerk();
        e.estado = u.estado().name();
        var d = u.datos();
        e.perfil = d == null ? null : d.perfil().name();
        e.nombre = d == null ? null : d.nombre().valor();
        e.telefono = d == null ? null : d.telefono().valor();
        e.canton = d == null ? null : d.canton().name();
        e.tipoAgricultor = d instanceof DatosPerfil.PerfilAgricultor a ? a.tipo().name() : null;
        e.ruc = d instanceof DatosPerfil.PerfilComerciante c ? c.ruc().valor() : null;
        return e;
    }
}
