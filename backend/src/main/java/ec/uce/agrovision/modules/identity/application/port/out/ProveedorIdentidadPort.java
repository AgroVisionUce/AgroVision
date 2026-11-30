package ec.uce.agrovision.modules.identity.application.port.out;

import java.util.Optional;

import ec.uce.agrovision.modules.identity.domain.model.Perfil;

public interface ProveedorIdentidadPort {
    final class NoDisponible extends RuntimeException {}

    Optional<Perfil> buscar(String usuario);
    void guardar(String usuario, Perfil perfil);
}
