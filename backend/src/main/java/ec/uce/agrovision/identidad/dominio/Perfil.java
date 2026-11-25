package ec.uce.agrovision.identidad.dominio;

import ec.uce.agrovision.shared.domain.Rol;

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
