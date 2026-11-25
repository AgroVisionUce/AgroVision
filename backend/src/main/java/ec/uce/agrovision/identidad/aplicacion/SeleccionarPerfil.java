package ec.uce.agrovision.identidad.aplicacion;

import java.util.Arrays;

import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import ec.uce.agrovision.identidad.dominio.Perfil;

public final class SeleccionarPerfil {
    public enum Resultado {
        GUARDADO, YA_ASIGNADO
    }

    private final AlmacenPerfiles perfiles;
    private final Object[] bloqueos = new Object[64];

    public SeleccionarPerfil(AlmacenPerfiles perfiles) {
        this.perfiles = perfiles;
        Arrays.setAll(bloqueos, indice -> new Object());
    }

    public Resultado ejecutar(String usuario, Perfil perfil) {
        Object bloqueo = bloqueos[Math.floorMod(usuario.hashCode(), bloqueos.length)];
        synchronized (bloqueo) {
            var actual = perfiles.buscar(usuario);
            if (actual.isEmpty()) {
                perfiles.guardar(usuario, perfil);
                return Resultado.GUARDADO;
            }

            return actual.get() == perfil ? Resultado.GUARDADO : Resultado.YA_ASIGNADO;
        }
    }
}
