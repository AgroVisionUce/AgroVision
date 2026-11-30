package ec.uce.agrovision.modules.identity.domain.valueobject;

import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.model.TipoAgricultor;

public sealed interface DatosPerfil {
    Perfil perfil();
    NombreCompleto nombre();
    Telefono telefono();
    Canton canton();

    record PerfilAgricultor(NombreCompleto nombre, Telefono telefono, Canton canton, TipoAgricultor tipo)
            implements DatosPerfil {
        public PerfilAgricultor {
            validarContacto(nombre, telefono, canton);
            if (tipo == null) throw new IllegalArgumentException("Tipo de agricultor requerido");
        }
        public PerfilAgricultor(String nombre, String telefono, Canton canton, TipoAgricultor tipo) {
            this(new NombreCompleto(nombre), new Telefono(telefono), canton, tipo);
        }
        @Override public Perfil perfil() { return Perfil.AGRICULTOR; }
    }

    record PerfilComerciante(NombreCompleto nombre, Telefono telefono, Canton canton, Ruc ruc)
            implements DatosPerfil {
        public PerfilComerciante {
            validarContacto(nombre, telefono, canton);
            if (ruc == null) throw new IllegalArgumentException("RUC inválido");
        }
        public PerfilComerciante(String nombre, String telefono, Canton canton, String ruc) {
            this(new NombreCompleto(nombre), new Telefono(telefono), canton, new Ruc(ruc));
        }
        @Override public Perfil perfil() { return Perfil.COMERCIANTE_MAYORISTA; }
    }

    record PerfilTecnico(NombreCompleto nombre, Telefono telefono, Canton canton) implements DatosPerfil {
        public PerfilTecnico { validarContacto(nombre, telefono, canton); }
        public PerfilTecnico(String nombre, String telefono, Canton canton) {
            this(new NombreCompleto(nombre), new Telefono(telefono), canton);
        }
        @Override public Perfil perfil() { return Perfil.TECNICO_AGRICOLA; }
    }

    private static void validarContacto(NombreCompleto nombre, Telefono telefono, Canton canton) {
        if (nombre == null || canton == null) throw new IllegalArgumentException("Nombre y cantón válidos requeridos");
        if (telefono == null) throw new IllegalArgumentException("Teléfono inválido");
    }
}
