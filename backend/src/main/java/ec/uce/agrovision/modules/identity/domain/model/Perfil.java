package ec.uce.agrovision.modules.identity.domain.model;

import ec.uce.agrovision.modules.identity.domain.model.Rol;

public enum Perfil {
    AGRICULTOR(Rol.VENDEDOR),
    COMERCIANTE_MAYORISTA(Rol.COMPRADOR),
    TECNICO_AGRICOLA(Rol.VALIDADOR);

    private final Rol rol;

    Perfil(Rol rol) {
        this.rol = rol;
    }

    public Rol rol() {
        return rol;
    }

    public static Perfil desdeClaim(Object codigo) {
        for (var perfil : values()) {
            if (perfil.name().equals(codigo)) return perfil;
        }
        return null;
    }
}
