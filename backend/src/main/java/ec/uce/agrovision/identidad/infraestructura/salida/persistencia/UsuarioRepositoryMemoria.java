package ec.uce.agrovision.identidad.infraestructura.salida.persistencia;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

import ec.uce.agrovision.identidad.dominio.Usuario;
import ec.uce.agrovision.identidad.dominio.UsuarioRepository;

public final class UsuarioRepositoryMemoria implements UsuarioRepository {
    private final ConcurrentHashMap<String, Usuario> usuarios = new ConcurrentHashMap<>();

    @Override
    public Optional<Usuario> buscar(String clerkId) {
        return Optional.ofNullable(usuarios.get(clerkId));
    }

    @Override
    public Usuario modificar(String clerkId, UnaryOperator<Usuario> cambio) {
        return usuarios.compute(clerkId, (id, actual) ->
                cambio.apply(actual == null ? Usuario.pendiente(id) : actual));
    }
}
