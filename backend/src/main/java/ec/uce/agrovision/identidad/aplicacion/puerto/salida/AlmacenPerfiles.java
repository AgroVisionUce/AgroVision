package ec.uce.agrovision.identidad.aplicacion.puerto.salida;

import java.util.Optional;

import ec.uce.agrovision.identidad.dominio.Perfil;

public interface AlmacenPerfiles {
    final class NoDisponible extends RuntimeException {}

    Optional<Perfil> buscar(String usuario);
    void guardar(String usuario, Perfil perfil);
}
