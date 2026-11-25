package ec.uce.agrovision.identidad.dominio;

import ec.uce.agrovision.shared.constants.Expresiones;

public sealed interface DatosPerfil {
    Perfil perfil();
    String nombre();
    String telefono();

    enum Canton { TULCAN, MONTUFAR, BOLIVAR, ESPEJO, MIRA, SAN_PEDRO_DE_HUACA }
    enum TipoAgricultor { INDIVIDUAL, COOPERATIVA }

    record PerfilAgricultor(String nombre, String telefono, Canton canton, TipoAgricultor tipo)
            implements DatosPerfil {
        public PerfilAgricultor {
            validarContacto(nombre, telefono, canton);
            if (tipo == null) throw new IllegalArgumentException("Tipo de agricultor requerido");
        }

        @Override public Perfil perfil() { return Perfil.AGRICULTOR; }
    }

    record PerfilComerciante(String nombre, String telefono, Canton canton, String ruc)
            implements DatosPerfil {
        public PerfilComerciante {
            validarContacto(nombre, telefono, canton);
            if (ruc == null || !ruc.matches(Expresiones.RUC)) throw new IllegalArgumentException("RUC inválido");
        }

        @Override public Perfil perfil() { return Perfil.COMERCIANTE_MAYORISTA; }
    }

    record PerfilTecnico(String nombre, String telefono, Canton canton) implements DatosPerfil {
        public PerfilTecnico {
            validarContacto(nombre, telefono, canton);
        }

        @Override public Perfil perfil() { return Perfil.TECNICO_AGRICOLA; }
    }

    private static void validarContacto(String nombre, String telefono, Canton canton) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 150 || canton == null) {
            throw new IllegalArgumentException("Nombre y cantón válidos requeridos");
        }
        if (telefono == null || !telefono.matches(Expresiones.TELEFONO)) {
            throw new IllegalArgumentException("Teléfono inválido");
        }
    }
}
